package com.cardpay.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

/** Unit-тесты форматирования денежных сумм. */
class MoneyFormatterTest {

    private val locale = Locale("ru", "RU")

    @Test
    fun `whole rubles formatted without kopecks`() {
        val formatted = MoneyFormatter.format(245_000L, "RUB", locale)
        assertTrue(formatted.contains("2"))
        assertTrue(formatted.contains("450"))
        assertTrue(formatted.contains("₽"))
    }

    @Test
    fun `kopecks shown for non-zero fraction`() {
        val formatted = MoneyFormatter.format(245_050L, "RUB", locale)
        assertTrue(formatted.contains("50"))
    }

    @Test
    fun `zero amount is formatted`() {
        val formatted = MoneyFormatter.format(0L, "RUB", locale)
        assertTrue(formatted.contains("0"))
    }

    @Test
    fun `formatInput adds thousand separators`() {
        assertEquals("2,450", MoneyFormatter.formatInput("2450", Locale.US))
    }

    @Test
    fun `parseToMinor converts rubles to kopecks`() {
        assertEquals(245_000L, MoneyFormatter.parseToMinor("2450"))
        assertEquals(0L, MoneyFormatter.parseToMinor(""))
    }
}
