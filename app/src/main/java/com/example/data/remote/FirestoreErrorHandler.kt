package com.example.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }
    val currentUser = auth?.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun userFriendlyFirestoreMessage(exception: Throwable): String {
    val causes = generateSequence(exception) { it.cause }
    val duplicateError = causes.firstOrNull { it is DuplicateDateRecordException }
    if (duplicateError != null) {
        return duplicateError.message ?: "Rekod untuk tarikh ini sudah wujud."
    }
    val firestoreException = causes.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
    val rootError = firestoreException
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception
    val raw = rootError.message ?: ""
    return when {
        firestoreException?.code == FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED ||
            raw.contains("Quota exceeded", ignoreCase = true) ->
            "Had penggunaan harian Firestore telah dicapai. Kuota akan ditetapkan semula esok."
        firestoreException?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            raw.contains("PERMISSION_DENIED", ignoreCase = true) ->
            "Akses ditolak. Pastikan akaun Google anda sah dan peraturan Firestore telah dikemas kini."
        firestoreException?.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
            firestoreException?.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ||
            firestoreException?.code == FirebaseFirestoreException.Code.ABORTED ||
            raw.contains("UNAVAILABLE", ignoreCase = true) ||
            raw.contains("offline", ignoreCase = true) ->
            "Sambungan ke pelayan Firebase terputus. Operasi belum disahkan oleh pelayan dan data sedia ada tidak diubah; sila semak internet anda dan cuba lagi."
        else -> rootError.localizedMessage ?: "Operasi gagal disahkan oleh pelayan Firebase."
    }
}
