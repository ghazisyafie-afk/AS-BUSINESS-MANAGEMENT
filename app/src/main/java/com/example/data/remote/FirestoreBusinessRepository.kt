package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.BusinessSnapshot
import com.example.data.model.FormatUtils
import com.example.data.model.SimplePurchase
import com.example.data.model.SimpleSale
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class DuplicateDateRecordException(message: String) : IllegalStateException(message)

class FirestoreBusinessRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Pengguna mesti log masuk dengan Google sebelum mengakses Firestore.")
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeSnapshot(userId: String): Flow<BusinessSnapshot> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank" }
        val base = userDoc(userId)

        val salesFlow = base.collection(COL_SALES)
            .snapshots(MetadataChanges.INCLUDE)
            .map { qs ->
                Triple(
                    qs.toObjects(BmSaleDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .filter { FormatUtils.isValidCalendarDate(it.date) },
                    qs.metadata.isFromCache,
                    qs.metadata.hasPendingWrites()
                )
            }
            .catchLogAndRethrow(userId, "users/$userId/$COL_SALES")

        val purchasesFlow = base.collection(COL_PURCHASES)
            .snapshots(MetadataChanges.INCLUDE)
            .map { qs ->
                Triple(
                    qs.toObjects(BmPurchaseDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .filter { FormatUtils.isValidCalendarDate(it.date) },
                    qs.metadata.isFromCache,
                    qs.metadata.hasPendingWrites()
                )
            }
            .catchLogAndRethrow(userId, "users/$userId/$COL_PURCHASES")

        emitAll(
            combine(salesFlow, purchasesFlow) { salesTriple, purchasesTriple ->
                BusinessSnapshot(
                    sales = salesTriple.first,
                    purchases = purchasesTriple.first,
                    isFromCache = salesTriple.second || purchasesTriple.second,
                    hasPendingWrites = salesTriple.third || purchasesTriple.third
                )
            }
        )
    }

    private fun <T> Flow<T>.catchLogAndRethrow(userId: String, path: String): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
    }

    suspend fun createSale(date: String, amount: Double): Result<Unit> =
        createDailyRecord(collection = COL_SALES, label = "jualan", date = date, amount = amount)

    suspend fun createPurchase(date: String, amount: Double): Result<Unit> =
        createDailyRecord(collection = COL_PURCHASES, label = "belian", date = date, amount = amount)

    suspend fun updateSale(original: SimpleSale, newDate: String, newAmount: Double): Result<Unit> =
        updateDailyRecord(
            collection = COL_SALES,
            label = "jualan",
            originalDate = original.date,
            originalCreatedAt = original.createdAt,
            newDate = newDate,
            newAmount = newAmount
        )

    suspend fun updatePurchase(original: SimplePurchase, newDate: String, newAmount: Double): Result<Unit> =
        updateDailyRecord(
            collection = COL_PURCHASES,
            label = "belian",
            originalDate = original.date,
            originalCreatedAt = original.createdAt,
            newDate = newDate,
            newAmount = newAmount
        )

    suspend fun deleteSale(date: String): Result<Unit> =
        deleteDailyRecord(collection = COL_SALES, date = date)

    suspend fun deletePurchase(date: String): Result<Unit> =
        deleteDailyRecord(collection = COL_PURCHASES, date = date)

    private suspend fun createDailyRecord(
        collection: String,
        label: String,
        date: String,
        amount: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$date"
        return try {
            require(FormatUtils.isValidCalendarDate(date)) {
                "Tarikh tidak sah. Sila pilih tarikh kalendar yang betul (yyyy-MM-dd)."
            }
            require(amount.isFinite() && amount > 0.0 && amount <= MAX_AMOUNT) {
                "Jumlah $label mestilah melebihi RM 0.00."
            }
            val uid = requireUserId()
            val ref = userDoc(uid).collection(collection).document(date)
            docPath = ref.path

            // Enforce server confirmation and guarantee existing date records are never overwritten
            withTimeout(SERVER_CONFIRM_TIMEOUT_MS) {
                db.runTransaction { tx ->
                    val existingSnap = tx.get(ref)
                    if (existingSnap.exists()) {
                        throw DuplicateDateRecordException(
                            "Rekod $label untuk tarikh $date sudah wujud. Sila sunting rekod sedia ada."
                        )
                    }
                    tx.set(ref, createRecordMap(uid = uid, date = date, amount = amount))
                    null
                }.await()
            }
            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            val timeoutErr = IllegalStateException(
                "Firebase belum mengesahkan simpanan. Sila semak sambungan internet anda dan cuba lagi.",
                e
            )
            handleFirestoreError(timeoutErr, OperationType.CREATE, docPath)
            Result.failure(timeoutErr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun updateDailyRecord(
        collection: String,
        label: String,
        originalDate: String,
        originalCreatedAt: com.google.firebase.Timestamp?,
        newDate: String,
        newAmount: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$originalDate"
        return try {
            require(FormatUtils.isValidCalendarDate(originalDate) && FormatUtils.isValidCalendarDate(newDate)) {
                "Tarikh tidak sah. Sila pilih tarikh kalendar yang betul (yyyy-MM-dd)."
            }
            require(newAmount.isFinite() && newAmount > 0.0 && newAmount <= MAX_AMOUNT) {
                "Jumlah $label mestilah melebihi RM 0.00."
            }
            val uid = requireUserId()
            val colRef = userDoc(uid).collection(collection)

            if (newDate == originalDate) {
                val ref = colRef.document(originalDate)
                docPath = ref.path
                // runTransaction requires server reachability and never mutates local cache while offline
                withTimeout(SERVER_CONFIRM_TIMEOUT_MS) {
                    db.runTransaction { tx ->
                        val existingSnap = tx.get(ref)
                        if (!existingSnap.exists()) {
                            throw IllegalStateException("Rekod asal untuk tarikh $originalDate tidak ditemui.")
                        }
                        tx.update(
                            ref,
                            mapOf(
                                "amount" to newAmount,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        null
                    }.await()
                }
            } else {
                val oldRef = colRef.document(originalDate)
                val newRef = colRef.document(newDate)
                docPath = newRef.path
                withTimeout(SERVER_CONFIRM_TIMEOUT_MS) {
                    db.runTransaction { tx ->
                        val targetSnap = tx.get(newRef)
                        if (targetSnap.exists()) {
                            throw DuplicateDateRecordException(
                                "Rekod $label untuk tarikh $newDate sudah wujud. Sila sunting rekod tarikh tersebut."
                            )
                        }
                        val oldSnap = tx.get(oldRef)
                        if (!oldSnap.exists()) {
                            throw IllegalStateException("Rekod asal untuk tarikh $originalDate tidak ditemui.")
                        }
                        val preservedCreatedAt: Any = oldSnap.getTimestamp("createdAt")
                            ?: originalCreatedAt
                            ?: FieldValue.serverTimestamp()
                        tx.set(
                            newRef,
                            mapOf(
                                "userId" to uid,
                                "date" to newDate,
                                "amount" to newAmount,
                                "createdAt" to preservedCreatedAt,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        tx.delete(oldRef)
                        null
                    }.await()
                }
            }
            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            val timeoutErr = IllegalStateException(
                "Firebase belum mengesahkan kemas kini. Rekod tidak diubah; sila semak sambungan internet anda dan cuba lagi.",
                e
            )
            handleFirestoreError(timeoutErr, OperationType.UPDATE, docPath)
            Result.failure(timeoutErr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun deleteDailyRecord(collection: String, date: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$collection/$date"
        return try {
            require(FormatUtils.isValidCalendarDate(date)) { "Tarikh rekod tidak sah." }
            val uid = requireUserId()
            val ref = userDoc(uid).collection(collection).document(date)
            docPath = ref.path
            // runTransaction guarantees server confirmation so offline deletes do not optimistically remove UI rows
            withTimeout(SERVER_CONFIRM_TIMEOUT_MS) {
                db.runTransaction { tx ->
                    val existingSnap = tx.get(ref)
                    if (!existingSnap.exists()) {
                        throw IllegalStateException("Rekod untuk tarikh $date tidak ditemui atau sudah dipadam.")
                    }
                    tx.delete(ref)
                    null
                }.await()
            }
            Result.success(Unit)
        } catch (e: TimeoutCancellationException) {
            val timeoutErr = IllegalStateException(
                "Firebase belum mengesahkan pemadaman. Rekod dikekalkan; sila semak sambungan internet anda dan cuba lagi.",
                e
            )
            handleFirestoreError(timeoutErr, OperationType.DELETE, docPath)
            Result.failure(timeoutErr)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun createRecordMap(uid: String, date: String, amount: Double): Map<String, Any> = mapOf(
        "userId" to uid,
        "date" to date,
        "amount" to amount,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    companion object {
        const val COL_SALES = "bm_sales"
        const val COL_PURCHASES = "bm_purchases"
        private const val MAX_AMOUNT = 1_000_000_000.0
        private const val SERVER_CONFIRM_TIMEOUT_MS = 15_000L
    }
}
