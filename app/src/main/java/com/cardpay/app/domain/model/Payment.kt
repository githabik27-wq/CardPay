package com.cardpay.app.domain.model

/** Результат проверки карты на стороне платёжного шлюза. */
data class CardVerification(
    val brand: CardBrand,
    val bankName: String?,
    val supported: Boolean
)

/** Запрос на оплату. PAN передаётся только в памяти и не сохраняется. */
data class PaymentRequest(
    val cardId: Long,
    val pan: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val holderName: String,
    val amountMinor: Long,
    val currency: String,
    val merchantName: String,
    val description: String?
)

/** Ответ платёжного шлюза. */
data class PaymentResult(
    val transactionId: String,
    val status: TransactionStatus,
    val authCode: String?,
    val timestamp: Long,
    val amountMinor: Long,
    val currency: String
)
