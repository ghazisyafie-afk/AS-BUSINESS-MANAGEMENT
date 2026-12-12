package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AmountParseResult
import com.example.data.model.AppScreen
import com.example.data.model.BackupSerializer
import com.example.data.model.BusinessSnapshot
import com.example.data.model.DashboardSummary
import com.example.data.model.FormatUtils
import com.example.data.model.ReportPeriod
import com.example.data.model.ReportSummary
import com.example.data.model.SimplePurchase
import com.example.data.model.SimpleSale
import com.example.data.remote.FirestoreBusinessRepository
import com.example.data.remote.userFriendlyFirestoreMessage
import com.example.data.repository.BusinessRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class EditTarget {
    data class SaleEdit(val sale: SimpleSale) : EditTarget()
    data class BuyEdit(val purchase: SimplePurchase) : EditTarget()
}

sealed interface BusinessUiState {
    data object Loading : BusinessUiState
    data class Success(val snapshot: BusinessSnapshot) : BusinessUiState
    data class Error(val message: String) : BusinessUiState
}

class BusinessViewModel(
    private val repository: FirestoreBusinessRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _reportPeriod = MutableStateFlow(ReportPeriod.DAILY)
    val reportPeriod: StateFlow<ReportPeriod> = _reportPeriod.asStateFlow()

    private val _reportReferenceDate = MutableStateFlow(FormatUtils.todayIso())
    val reportReferenceDate: StateFlow<String> = _reportReferenceDate.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _editingTarget = MutableStateFlow<EditTarget?>(null)
    val editingTarget: StateFlow<EditTarget?> = _editingTarget.asStateFlow()

    private val _operationError = MutableStateFlow<String?>(null)
    val operationError: StateFlow<String?> = _operationError.asStateFlow()

    private val _uiMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiMessages = _uiMessages.asSharedFlow()

    val uiState: StateFlow<BusinessUiState> = repository.observeSnapshot(currentUserId)
        .map<BusinessSnapshot, BusinessUiState> { BusinessUiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            emit(BusinessUiState.Error(userFriendlyFirestoreMessage(rootError)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = BusinessUiState.Loading
        )

    val snapshot: StateFlow<BusinessSnapshot> = uiState
        .map { state -> (state as? BusinessUiState.Success)?.snapshot ?: BusinessSnapshot() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = BusinessSnapshot()
        )

    val dashboard: StateFlow<DashboardSummary> = snapshot
        .map { BusinessRepository.computeDashboard(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = DashboardSummary()
        )

    val report: StateFlow<ReportSummary> = combine(
        snapshot,
        _reportPeriod,
        _reportReferenceDate
    ) { snap, period, refDate ->
        BusinessRepository.computeReport(snap, period, refDate)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = BusinessRepository.computeReport(BusinessSnapshot(), ReportPeriod.DAILY)
    )

    val sortedSales: StateFlow<List<SimpleSale>> = snapshot
        .map { BusinessRepository.sortedSales(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val sortedPurchases: StateFlow<List<SimplePurchase>> = snapshot
        .map { BusinessRepository.sortedPurchases(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    fun navigateTo(screen: AppScreen) {
        _operationError.value = null
        _currentScreen.value = screen
    }

    fun clearOperationError() {
        _operationError.value = null
    }

    fun setReportPeriod(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    fun setReportReferenceDate(date: String) {
        if (FormatUtils.isValidCalendarDate(date)) {
            _reportReferenceDate.value = date
        } else {
            emitMessage("Tarikh rujukan tidak sah.")
        }
    }

    fun saveSale(date: String, amountInput: String, onSuccess: () -> Unit) {
        if (_isSaving.value) return
        _operationError.value = null
        if (!FormatUtils.isValidCalendarDate(date)) {
            failOperation("Pilih tarikh kalendar yang sah (yyyy-MM-dd).")
            return
        }
        val parsedAmount = when (val res = FormatUtils.parseAndValidateAmount(amountInput, "jualan")) {
            is AmountParseResult.Valid -> res.amount
            is AmountParseResult.Invalid -> {
                failOperation(res.message)
                return
            }
        }
        if (BusinessRepository.findSaleByDate(snapshot.value, date) != null) {
            failOperation("Rekod jualan untuk tarikh $date sudah wujud. Sila sunting rekod sedia ada.")
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.createSale(date = date, amount = parsedAmount)
                    .onSuccess {
                        _operationError.value = null
                        emitMessage("Jualan tarikh $date berjaya disimpan dan disahkan Firebase.")
                        onSuccess()
                    }
                    .onFailure {
                        failOperation(userFriendlyFirestoreMessage(it))
                    }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun savePurchase(date: String, amountInput: String, onSuccess: () -> Unit) {
        if (_isSaving.value) return
        _operationError.value = null
        if (!FormatUtils.isValidCalendarDate(date)) {
            failOperation("Pilih tarikh kalendar yang sah (yyyy-MM-dd).")
            return
        }
        val parsedAmount = when (val res = FormatUtils.parseAndValidateAmount(amountInput, "belian")) {
            is AmountParseResult.Valid -> res.amount
            is AmountParseResult.Invalid -> {
                failOperation(res.message)
                return
            }
        }
        if (BusinessRepository.findPurchaseByDate(snapshot.value, date) != null) {
            failOperation("Rekod belian untuk tarikh $date sudah wujud. Sila sunting rekod sedia ada.")
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.createPurchase(date = date, amount = parsedAmount)
                    .onSuccess {
                        _operationError.value = null
                        emitMessage("Belian tarikh $date berjaya disimpan dan disahkan Firebase.")
                        onSuccess()
                    }
                    .onFailure {
                        failOperation(userFriendlyFirestoreMessage(it))
                    }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun startEditSale(sale: SimpleSale) {
        _operationError.value = null
        _editingTarget.value = EditTarget.SaleEdit(sale)
    }

    fun startEditPurchase(purchase: SimplePurchase) {
        _operationError.value = null
        _editingTarget.value = EditTarget.BuyEdit(purchase)
    }

    fun dismissEdit() {
        _operationError.value = null
        _editingTarget.value = null
    }

    fun commitSaleEdit(original: SimpleSale, newDate: String, newAmountInput: String) {
        if (_isSaving.value) return
        _operationError.value = null
        if (!FormatUtils.isValidCalendarDate(newDate)) {
            failOperation("Pilih tarikh kalendar yang sah (yyyy-MM-dd).")
            return
        }
        val parsedAmount = when (val res = FormatUtils.parseAndValidateAmount(newAmountInput, "jualan")) {
            is AmountParseResult.Valid -> res.amount
            is AmountParseResult.Invalid -> {
                failOperation(res.message)
                return
            }
        }
        if (newDate != original.date && BusinessRepository.findSaleByDate(snapshot.value, newDate) != null) {
            failOperation("Rekod jualan untuk tarikh $newDate sudah wujud. Sila sunting rekod tarikh tersebut.")
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updateSale(original = original, newDate = newDate, newAmount = parsedAmount)
                    .onSuccess {
                        _operationError.value = null
                        _editingTarget.value = null
                        emitMessage("Rekod jualan berjaya dikemas kini dan disahkan Firebase.")
                    }
                    .onFailure {
                        failOperation(userFriendlyFirestoreMessage(it))
                    }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun commitPurchaseEdit(original: SimplePurchase, newDate: String, newAmountInput: String) {
        if (_isSaving.value) return
        _operationError.value = null
        if (!FormatUtils.isValidCalendarDate(newDate)) {
            failOperation("Pilih tarikh kalendar yang sah (yyyy-MM-dd).")
            return
        }
        val parsedAmount = when (val res = FormatUtils.parseAndValidateAmount(newAmountInput, "belian")) {
            is AmountParseResult.Valid -> res.amount
            is AmountParseResult.Invalid -> {
                failOperation(res.message)
                return
            }
        }
        if (newDate != original.date && BusinessRepository.findPurchaseByDate(snapshot.value, newDate) != null) {
            failOperation("Rekod belian untuk tarikh $newDate sudah wujud. Sila sunting rekod tarikh tersebut.")
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.updatePurchase(original = original, newDate = newDate, newAmount = parsedAmount)
                    .onSuccess {
                        _operationError.value = null
                        _editingTarget.value = null
                        emitMessage("Rekod belian berjaya dikemas kini dan disahkan Firebase.")
                    }
                    .onFailure {
                        failOperation(userFriendlyFirestoreMessage(it))
                    }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteSale(sale: SimpleSale) {
        if (_isSaving.value) return
        _operationError.value = null
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deleteSale(sale.date)
                    .onSuccess {
                        _operationError.value = null
                        emitMessage("Rekod jualan tarikh ${sale.date} berjaya dipadam dan disahkan Firebase.")
                    }
                    .onFailure {
                        failOperation(userFriendlyFirestoreMessage(it))
                    }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deletePurchase(purchase: SimplePurchase) {
        if (_isSaving.value) return
        _operationError.value = null
        viewModelScope.launch {
            _isSaving.value = true
            try {
                repository.deletePurchase(purchase.date)
                    .onSuccess {
                        _operationError.value = null
                        emitMessage("Rekod belian tarikh ${purchase.date} berjaya dipadam dan disahkan Firebase.")
                    }
                    .onFailure {
                        failOperation(userFriendlyFirestoreMessage(it))
                    }
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun buildCsvContent(): String = BackupSerializer.exportCsv(snapshot.value)

    private fun failOperation(message: String) {
        _operationError.value = message
        emitMessage(message)
    }

    fun emitMessage(message: String) {
        _uiMessages.tryEmit(message)
    }
}
