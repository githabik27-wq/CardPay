package com.cardpay.app.domain.validation

import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.NewCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** Unit-тесты валидации данных карты. */
class CardValidatorTest {

    // Фиксированные «сегодня» для детерминированных тестов срока действия.
    private val validator = CardValidator(
        clock = Clock.fixed(Instant.parse("2026-12-02T00:00:00Z"), ZoneId.of("UTC"))
    )

    @Test
    fun `valid visa number passes validation`() {
        assertTrue(validator.validateNumber("4242 4242 4242 4242").isValid)
    }

    @Test
    fun `number with luhn error is rejected`() {
        val result = validator.validateNumber("4242 4242 4242 4241")
        assertEquals(ValidationResult.Invalid(ValidationError.NUMBER_LUHN), result)
    }

    @Test
    fun `empty number is rejected`() {
        assertEquals(
            ValidationResult.Invalid(ValidationError.NUMBER_EMPTY),
            validator.validateNumber("")
        )
    }

    @Test
    fun `short number is rejected`() {
        assertEquals(
            ValidationResult.Invalid(ValidationError.NUMBER_LENGTH),
            validator.validateNumber("4242 4242")
        )
    }

    @Test
    fun `unknown payment system is rejected`() {
        // Номер проходит Лун, но не принадлежит ни одной известной системе.
        val result = validator.validateNumber("9999 9999 9999 9995")
        assertEquals(ValidationResult.Invalid(ValidationError.BRAND_UNSUPPORTED), result)
    }

    @Test
    fun `future expiry is valid`() {
        assertTrue(validator.validateExpiry(12, 2029).isValid)
    }

    @Test
    fun `two digit year is normalized`() {
        assertTrue(validator.validateExpiry(6, 29).isValid)
    }

    @Test
    fun `expired card is rejected`() {
        assertEquals(
            ValidationResult.Invalid(ValidationError.EXPIRY_EXPIRED),
            validator.validateExpiry(1, 2020)
        )
    }

    @Test
    fun `invalid month is rejected`() {
        assertEquals(
            ValidationResult.Invalid(ValidationError.EXPIRY_INVALID),
            validator.validateExpiry(13, 2029)
        )
    }

    @Test
    fun `three digit cvv valid for visa`() {
        assertTrue(validator.validateCvv("123", CardBrand.VISA).isValid)
    }

    @Test
    fun `four digit cvv valid for amex`() {
        assertTrue(validator.validateCvv("1234", CardBrand.AMEX).isValid)
    }

    @Test
    fun `short cvv is rejected`() {
        assertEquals(
            ValidationResult.Invalid(ValidationError.CVV_LENGTH),
            validator.validateCvv("12", CardBrand.VISA)
        )
    }

    @Test
    fun `latin holder name is valid`() {
        assertTrue(validator.validateHolderName("IVAN IVANOV").isValid)
    }

    @Test
    fun `name with digits is rejected`() {
        assertEquals(
            ValidationResult.Invalid(ValidationError.HOLDER_INVALID),
            validator.validateHolderName("IVAN 123")
        )
    }

    @Test
    fun `full validation of new card`() {
        val newCard = NewCard(
            number = "4242424242424242",
            expiryMonth = 12,
            expiryYear = 2029,
            cvv = "123",
            holderName = "IVAN IVANOV"
        )
        val results = validator.validate(newCard)
        assertTrue(results.values.all { it.isValid })
    }

    @Test
    fun `masking hides the middle`() {
        assertEquals("•••• •••• •••• 4242", CardValidator.maskNumber("4242424242424242"))
    }

    @Test
    fun `number formatting adds spaces`() {
        assertEquals("4242 4242 4242 4242", CardValidator.formatNumber("4242424242424242"))
    }

    @Test
    fun `isLuhnValid distinguishes valid and invalid numbers`() {
        assertTrue(CardValidator.isLuhnValid("4242424242424242"))
        assertFalse(CardValidator.isLuhnValid("4242424242424241"))
    }
}
