package com.cardpay.app.domain.model

import java.util.Locale

/**
 * Платёжная система карты.
 *
 * [cvvLength] и [numberLength] используются при валидации формы добавления карты.
 */
enum class CardBrand(val cvvLength: Int, val numberLength: Int) {
    VISA(3, 16),
    MASTERCARD(3, 16),
    MIR(3, 16),
    UNIONPAY(3, 16),
    MAESTRO(3, 16),
    AMEX(4, 15),
    JCB(3, 16),
    UNKNOWN(3, 16)
}

/**
 * Сохранённая карта.
 *
 * Полный номер карты (PAN) в этой модели отсутствует: он хранится только в
 * зашифрованном виде (AES-256-GCM) и расшифровывается исключительно на время оплаты.
 */
data class Card(
    val id: Long,
    val brand: CardBrand,
    val last4: String,
    val maskedNumber: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val holderName: String,
    val bankName: String?,
    val colorIndex: Int,
    val isBlocked: Boolean,
    val isDefault: Boolean,
    val createdAt: Long
) {
    /** Срок действия в формате ММ/ГГ. */
    val expiryFormatted: String
        get() = String.format(Locale.US, "%02d/%02d", expiryMonth, expiryYear % 100)
}

/**
 * Данные новой карты из формы добавления.
 *
 * [cvv] никогда не сохраняется и не попадает в базу данных.
 */
data class NewCard(
    val number: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val cvv: String,
    val holderName: String
)
