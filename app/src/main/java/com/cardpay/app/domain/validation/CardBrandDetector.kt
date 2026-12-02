package com.cardpay.app.domain.validation

import com.cardpay.app.domain.model.CardBrand

/**
 * Определяет платёжную систему по префиксу номера карты (BIN).
 */
object CardBrandDetector {

    fun detect(number: String): CardBrand {
        val digits = number.filter { it.isDigit() }
        if (digits.length < 4) return CardBrand.UNKNOWN

        val prefix2 = digits.take(2).toInt()
        val prefix4 = digits.take(4).toInt()

        return when {
            // Mastercard: 51–55 или 2221–2720
            prefix2 in 51..55 || prefix4 in 2221..2720 -> CardBrand.MASTERCARD
            // МИР: 2200–2204
            prefix4 in 2200..2204 -> CardBrand.MIR
            digits.startsWith("4") -> CardBrand.VISA
            digits.startsWith("62") -> CardBrand.UNIONPAY
            // Amex: только 34 и 37 (35 — диапазон JCB, см. ниже)
            prefix2 == 34 || prefix2 == 37 -> CardBrand.AMEX
            prefix4 in 3528..3589 -> CardBrand.JCB
            digits.startsWith("50") || digits.startsWith("5893") || digits.startsWith("6390") ->
                CardBrand.MAESTRO
            else -> CardBrand.UNKNOWN
        }
    }
}
