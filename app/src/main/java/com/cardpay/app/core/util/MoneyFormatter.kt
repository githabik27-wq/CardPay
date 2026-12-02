package com.cardpay.app.core.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Форматирование денежных сумм.
 *
 * Суммы хранятся в минорных единицах (копейках), поэтому все расчёты ведутся
 * в целых числах, а здесь превращаются в строку вида «2 450 ₽».
 */
object MoneyFormatter {

    const val DEFAULT_CURRENCY = "RUB"

    fun format(
        amountMinor: Long,
        currency: String = DEFAULT_CURRENCY,
        locale: Locale = Locale.getDefault()
    ): String {
        val fractionDigits = runCatching { Currency.getInstance(currency).defaultFractionDigits }
            .getOrDefault(2)
            .coerceAtLeast(0)

        var divisor = 1L
        repeat(fractionDigits) { divisor *= 10L }

        val hasFraction = amountMinor % divisor != 0L
        val value = amountMinor.toDouble() / divisor

        val numberFormat = NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = if (hasFraction) fractionDigits else 0
            maximumFractionDigits = fractionDigits
        }
        val symbol = runCatching { Currency.getInstance(currency).getSymbol(locale) }
            .getOrDefault(currency)

        return "${numberFormat.format(value)}\u00A0$symbol"
    }

    /** Форматирует ввод суммы: «2450» → «2 450». */
    fun formatInput(digits: String, locale: Locale = Locale.getDefault()): String {
        if (digits.isEmpty()) return ""
        val value = digits.toLongOrNull() ?: return digits
        return NumberFormat.getNumberInstance(locale).format(value)
    }

    /** Переводит введённые рубли в копейки: «2450» → 245000. */
    fun parseToMinor(digits: String): Long = digits.filter { it.isDigit() }.toLongOrNull()?.times(100L) ?: 0L
}
