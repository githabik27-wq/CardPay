package com.cardpay.app.domain.validation

import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.NewCard
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

/** Поле формы добавления карты. */
enum class CardField {
    NUMBER,
    EXPIRY,
    CVV,
    HOLDER
}

/** Код ошибки валидации. */
enum class ValidationError {
    NUMBER_EMPTY,
    NUMBER_LENGTH,
    NUMBER_LUHN,
    BRAND_UNSUPPORTED,
    EXPIRY_EMPTY,
    EXPIRY_INVALID,
    EXPIRY_EXPIRED,
    CVV_EMPTY,
    CVV_LENGTH,
    HOLDER_EMPTY,
    HOLDER_INVALID
}

/** Результат проверки одного поля. */
sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val error: ValidationError) : ValidationResult

    val isValid: Boolean
        get() = this is Valid
}

/**
 * Валидация данных карты.
 *
 * Проверяет номер по алгоритму Луна, срок действия, CVV и имя владельца.
 * [clock] можно подменить в тестах.
 */
class CardValidator(private val clock: Clock = Clock.systemDefaultZone()) {

    fun validateNumber(number: String): ValidationResult {
        val digits = number.filter { it.isDigit() }
        if (digits.isEmpty()) return ValidationResult.Invalid(ValidationError.NUMBER_EMPTY)

        val brand = CardBrandDetector.detect(digits)
        if (digits.length != brand.numberLength) {
            return ValidationResult.Invalid(ValidationError.NUMBER_LENGTH)
        }
        if (!isLuhnValid(digits)) {
            return ValidationResult.Invalid(ValidationError.NUMBER_LUHN)
        }
        if (brand == CardBrand.UNKNOWN) {
            return ValidationResult.Invalid(ValidationError.BRAND_UNSUPPORTED)
        }
        return ValidationResult.Valid
    }

    fun validateExpiry(month: Int, year: Int): ValidationResult {
        if (month == 0 && year == 0) {
            return ValidationResult.Invalid(ValidationError.EXPIRY_EMPTY)
        }
        if (month !in 1..12) {
            return ValidationResult.Invalid(ValidationError.EXPIRY_INVALID)
        }
        val fullYear = normalizeYear(year)
        if (fullYear !in 2000..2099) {
            return ValidationResult.Invalid(ValidationError.EXPIRY_INVALID)
        }
        val currentMonth = YearMonth.from(LocalDate.now(clock))
        if (YearMonth.of(fullYear, month).isBefore(currentMonth)) {
            return ValidationResult.Invalid(ValidationError.EXPIRY_EXPIRED)
        }
        return ValidationResult.Valid
    }

    fun validateCvv(cvv: String, brand: CardBrand): ValidationResult {
        val digits = cvv.filter { it.isDigit() }
        if (digits.isEmpty()) return ValidationResult.Invalid(ValidationError.CVV_EMPTY)
        if (digits.length != brand.cvvLength) {
            return ValidationResult.Invalid(ValidationError.CVV_LENGTH)
        }
        return ValidationResult.Valid
    }

    fun validateHolderName(name: String): ValidationResult {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return ValidationResult.Invalid(ValidationError.HOLDER_EMPTY)
        if (!HOLDER_REGEX.matches(trimmed)) {
            return ValidationResult.Invalid(ValidationError.HOLDER_INVALID)
        }
        return ValidationResult.Valid
    }

    /** Проверяет все поля формы. */
    fun validate(newCard: NewCard): Map<CardField, ValidationResult> {
        val brand = CardBrandDetector.detect(newCard.number)
        return mapOf(
            CardField.NUMBER to validateNumber(newCard.number),
            CardField.EXPIRY to validateExpiry(newCard.expiryMonth, newCard.expiryYear),
            CardField.CVV to validateCvv(newCard.cvv, brand),
            CardField.HOLDER to validateHolderName(newCard.holderName)
        )
    }

    companion object {
        private val HOLDER_REGEX = Regex("^[A-Za-z][A-Za-z .'\\-]{1,25}$")

        /** Приводит двухзначный год (ГГ) к четырёхзначному. */
        fun normalizeYear(year: Int): Int = if (year in 0..99) 2000 + year else year

        /** Проверка номера карты по алгоритму Луна. */
        fun isLuhnValid(number: String): Boolean {
            if (number.isEmpty() || number.any { !it.isDigit() }) return false
            var sum = 0
            var double = false
            for (i in number.length - 1 downTo 0) {
                var digit = number[i].digitToInt()
                if (double) {
                    digit *= 2
                    if (digit > 9) digit -= 9
                }
                sum += digit
                double = !double
            }
            return sum % 10 == 0
        }

        /** Форматирует номер карты по группам из четырёх цифр: 4242 4242 4242 4242. */
        fun formatNumber(number: String): String =
            number.filter { it.isDigit() }
                .take(19)
                .chunked(4)
                .joinToString(" ")

        /** Маскирует номер карты: •••• •••• •••• 7764. */
        fun maskNumber(number: String): String {
            val digits = number.filter { it.isDigit() }
            val last4 = digits.takeLast(4)
            return "•••• •••• •••• $last4"
        }
    }
}
