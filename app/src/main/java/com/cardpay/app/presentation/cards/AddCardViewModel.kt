package com.cardpay.app.presentation.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.NewCard
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.usecase.card.AddCardUseCase
import com.cardpay.app.domain.validation.CardBrandDetector
import com.cardpay.app.domain.validation.CardField
import com.cardpay.app.domain.validation.CardValidator
import com.cardpay.app.domain.validation.ValidationError
import com.cardpay.app.domain.validation.ValidationResult
import com.cardpay.app.presentation.util.toPaymentError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

/** Этапы добавления карты (соответствуют экранам референса). */
enum class AddCardStage {
    FORM,
    VERIFYING,
    SUCCESS
}

/** Состояние формы добавления карты. */
data class AddCardUiState(
    val number: String = "",
    val expiry: String = "",
    val cvv: String = "",
    val holderName: String = "",
    val brand: CardBrand = CardBrand.UNKNOWN,
    val numberError: ValidationError? = null,
    val expiryError: ValidationError? = null,
    val cvvError: ValidationError? = null,
    val holderError: ValidationError? = null,
    val stage: AddCardStage = AddCardStage.FORM,
    val addedCard: Card? = null,
    val submitError: PaymentError? = null
) {
    val isFormValid: Boolean
        get() = numberError == null && expiryError == null &&
            cvvError == null && holderError == null &&
            number.isNotEmpty() && expiry.length == EXPIRY_LENGTH &&
            cvv.isNotEmpty() && holderName.isNotBlank()

    companion object {
        const val EXPIRY_LENGTH = 4
    }
}

/**
 * ViewModel добавления карты: форматирует ввод, валидирует поля
 * и отправляет карту на проверку.
 */
class AddCardViewModel(
    private val addCard: AddCardUseCase,
    private val validator: CardValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCardUiState())
    val uiState: StateFlow<AddCardUiState> = _uiState.asStateFlow()

    fun onNumberChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(MAX_NUMBER_LENGTH)
        _uiState.update { state ->
            state.copy(
                number = digits,
                brand = CardBrandDetector.detect(digits),
                numberError = if (digits.isEmpty()) null else errorOrNull(validator.validateNumber(digits)),
                submitError = null
            )
        }
    }

    fun onExpiryChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(AddCardUiState.EXPIRY_LENGTH)
        val month = digits.take(2).toIntOrNull() ?: 0
        val year = digits.drop(2).toIntOrNull() ?: 0
        _uiState.update { state ->
            state.copy(
                expiry = digits,
                expiryError = when {
                    digits.length < 2 -> null
                    digits.length < AddCardUiState.EXPIRY_LENGTH ->
                        if (month !in 1..12) ValidationError.EXPIRY_INVALID else null

                    else -> errorOrNull(validator.validateExpiry(month, year))
                },
                submitError = null
            )
        }
    }

    fun onCvvChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(MAX_CVV_LENGTH)
        _uiState.update { state ->
            state.copy(
                cvv = digits,
                cvvError = if (digits.isEmpty()) {
                    null
                } else {
                    errorOrNull(validator.validateCvv(digits, state.brand))
                },
                submitError = null
            )
        }
    }

    fun onHolderChange(value: String) {
        val filtered = value
            .uppercase(Locale.ROOT)
            .filter { it.isLetter() || it == ' ' || it == '.' || it == '-' }
            .take(MAX_HOLDER_LENGTH)
        _uiState.update { state ->
            state.copy(
                holderName = filtered,
                holderError = if (filtered.isBlank()) {
                    null
                } else {
                    errorOrNull(validator.validateHolderName(filtered))
                },
                submitError = null
            )
        }
    }

    /** Номер, распознанный камерой. */
    fun onScanResult(number: String) {
        onNumberChange(number)
    }

    fun submit() {
        val state = _uiState.value
        if (state.stage != AddCardStage.FORM) return

        val newCard = NewCard(
            number = state.number,
            expiryMonth = state.expiry.take(2).toIntOrNull() ?: 0,
            expiryYear = state.expiry.drop(2).toIntOrNull() ?: 0,
            cvv = state.cvv,
            holderName = state.holderName.trim()
        )

        val errors = validator.validate(newCard).mapValues { (_, result) -> errorOrNull(result) }
        if (errors.values.any { it != null }) {
            _uiState.update {
                it.copy(
                    numberError = errors[CardField.NUMBER],
                    expiryError = errors[CardField.EXPIRY],
                    cvvError = errors[CardField.CVV],
                    holderError = errors[CardField.HOLDER]
                )
            }
            return
        }

        _uiState.update { it.copy(stage = AddCardStage.VERIFYING, submitError = null) }
        viewModelScope.launch {
            addCard(newCard)
                .onSuccess { card ->
                    _uiState.update { it.copy(stage = AddCardStage.SUCCESS, addedCard = card) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(stage = AddCardStage.FORM, submitError = error.toPaymentError())
                    }
                }
        }
    }

    private fun errorOrNull(result: ValidationResult): ValidationError? =
        (result as? ValidationResult.Invalid)?.error

    private companion object {
        const val MAX_NUMBER_LENGTH = 19
        const val MAX_CVV_LENGTH = 4
        const val MAX_HOLDER_LENGTH = 26
    }
}
