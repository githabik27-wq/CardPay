package com.cardpay.app.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.usecase.history.GetTransactionUseCase
import com.cardpay.app.domain.usecase.receipt.ExportReceiptUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/** Состояние экрана деталей операции. */
data class TransactionDetailUiState(
    val isLoading: Boolean = true,
    val transaction: Transaction? = null,
    val isExporting: Boolean = false,
    val receiptFile: File? = null,
    val exportFailed: Boolean = false
)

/** ViewModel деталей операции и выгрузки PDF-чека. */
class TransactionDetailViewModel(
    private val transactionId: String,
    private val getTransaction: GetTransactionUseCase,
    private val exportReceipt: ExportReceiptUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionDetailUiState())
    val uiState: StateFlow<TransactionDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val transaction = getTransaction(transactionId)
            _uiState.update { it.copy(isLoading = false, transaction = transaction) }
        }
    }

    /** Формирует PDF-чек. Готовый файл попадает в [TransactionDetailUiState.receiptFile]. */
    fun downloadReceipt() {
        val transaction = _uiState.value.transaction ?: return
        if (_uiState.value.isExporting) return

        _uiState.update { it.copy(isExporting = true, exportFailed = false) }
        viewModelScope.launch {
            exportReceipt(transaction)
                .onSuccess { file ->
                    _uiState.update { it.copy(isExporting = false, receiptFile = file) }
                }
                .onFailure {
                    _uiState.update { it.copy(isExporting = false, exportFailed = true) }
                }
        }
    }

    /** Вызывается после того, как UI обработал готовый файл. */
    fun onReceiptHandled() {
        _uiState.update { it.copy(receiptFile = null) }
    }
}
