package com.cardpay.app.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Форматирование дат с учётом локали устройства. */
object DateFormatter {

    private fun formatter(style: FormatStyle) =
        DateTimeFormatter.ofLocalizedDate(style).withLocale(Locale.getDefault())

    private fun zoned(timestamp: Long): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()

    /** Дата и время операции: «24 апр. 2024 г., 14:32». */
    fun formatDateTime(timestamp: Long): String =
        DateTimeFormatter
            .ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(Locale.getDefault())
            .format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()))

    /** Дата операции: «24 апр. 2024 г.». */
    fun formatDate(timestamp: Long): String =
        formatter(FormatStyle.MEDIUM).format(zoned(timestamp))

    /** Время операции: «14:32». */
    fun formatTime(timestamp: Long): String =
        DateTimeFormatter
            .ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(Locale.getDefault())
            .format(Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()))

    /** Ключ для группировки по дням. */
    fun dayKey(timestamp: Long): LocalDate = zoned(timestamp)
}
