package com.cardpay.app.domain.validation

import com.cardpay.app.domain.model.CardBrand
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit-тесты определения платёжной системы по номеру карты. */
class CardBrandDetectorTest {

    @Test
    fun `visa detected by 4 prefix`() {
        assertEquals(CardBrand.VISA, CardBrandDetector.detect("4242424242424242"))
    }

    @Test
    fun `mastercard detected by 51-55 range`() {
        assertEquals(CardBrand.MASTERCARD, CardBrandDetector.detect("5486111100077764"))
    }

    @Test
    fun `mastercard detected by 2221-2720 range`() {
        assertEquals(CardBrand.MASTERCARD, CardBrandDetector.detect("2221000000000009"))
    }

    @Test
    fun `mir detected by 2200-2204 prefix`() {
        assertEquals(CardBrand.MIR, CardBrandDetector.detect("2200700000082023"))
    }

    @Test
    fun `amex detected by 34 and 37 prefixes`() {
        assertEquals(CardBrand.AMEX, CardBrandDetector.detect("378282246310005"))
        assertEquals(CardBrand.AMEX, CardBrandDetector.detect("371449635398431"))
    }

    @Test
    fun `unionpay detected by 62 prefix`() {
        assertEquals(CardBrand.UNIONPAY, CardBrandDetector.detect("6200000000000005"))
    }

    @Test
    fun `jcb detected by 35 prefix`() {
        assertEquals(CardBrand.JCB, CardBrandDetector.detect("3530111333300000"))
    }

    @Test
    fun `unknown prefix gives UNKNOWN`() {
        assertEquals(CardBrand.UNKNOWN, CardBrandDetector.detect("9999999999999995"))
    }

    @Test
    fun `empty number gives UNKNOWN`() {
        assertEquals(CardBrand.UNKNOWN, CardBrandDetector.detect(""))
    }
}
