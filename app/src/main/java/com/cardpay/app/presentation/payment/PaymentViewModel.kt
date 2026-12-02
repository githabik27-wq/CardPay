package com.cardpay.app.presentation.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.core.util.MoneyFormatter
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.repository.SettingsRepository
import com.cardpay.app.domain.usecase.card.ObserveCardsUseCase
import com.cardpay.app.domain.usecase.payment.PayUseCase
import com.cardpay.app.presentation.util.toPaymentError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Этапы оплаты (соответствуют экранам референса). */
enum class PaymentStage {
    FORM,
    PROCESSING,
    SUCCESS,
    ERROR
}

/** Состояние экрана оплаты. */
data class PaymentUiState(
    val isLoading: Boolean = true,
    val card: Card? = null,
    val amountDigits: String = DEFAULT_AMOUNT_DIGITS,
    val stage: PaymentStage = PaymentStage.FORM,
    val transaction: Transaction? = null,
    val error: PaymentError? = null,
    val biometricEnabled: Boolean = false
) {
    /** Сумма в копейках. */
    val amountMinor: Long
        get() = MoneyFormatter.parseToMinor(amountDigits)

    companion object {
        const val DEFAULT_AMOUNT_DIGITS = "2450"
    }
}

/**
 * ViewModel оплаты.
 *
 * Если карта не передана явно, используется основная карта.
 */
class PaymentViewModel(
    private val cardId: Long,
    observeCards: ObserveCardsUseCase,
    private val pay: PayUseCase,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeCards().collect { cards ->
                val card = cards.firstOrNull { it.id == cardId }
                    ?: cards.firstOrNull { it.isDefault }
                    ?: cards.firstOrNull()
                _uiState.update { it.copy(isLoading = false, card = card) }
            }
        }
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { it.copy(biometricEnabled = settings.biometricEnabled) }
            }
        }
    }

    fun onAmountChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(MAX_AMOUNT_DIGITS)
        _uiState.update { it.copy(amountDigits = digits, error = null) }
    }

    /** Запускает оплату. [merchantName] — локализованное название получателя. */
    fun pay(merchantName: String) {
        val state = _uiState.value
        val card = state.card ?: return
        if (state.stage == PaymentStage.PROCESSING) return

        if (state.amountMinor <= 0L) {
            _uiState.update { it.copy(error = PaymentError.INVALID_AMOUNT) }
            return
        }

        _uiState.update { it.copy(stage = PaymentStage.PROCESSING, error = null) }
        viewModelScope.launch {
            pay(cardId = card.id, amountMinor = state.amountMinor, merchantName = merchantName)
                .onSuccess { transaction ->
                    _uiState.update { it.copy(stage = PaymentStage.SUCCESS, transaction = transaction) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(stage = PaymentStage.ERROR, error = throwable.toPaymentError())
                    }
                }
        }
    }

    /** Возврат к форме после ошибки. */
    fun retry() {
        _uiState.update { it.copy(stage = PaymentStage.FORM, error = null) }
    }

    private companion object {
        const val MAX_AMOUNT_DIGITS = 9
    }
}
