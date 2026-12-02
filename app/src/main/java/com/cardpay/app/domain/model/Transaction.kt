package com.cardpay.app.domain.model

/** Статус операции. */
enum class TransactionStatus {
    SUCCESS,
    PENDING,
    FAILED,
    REFUNDED
}

/** Категория расхода (используется для иконки и группировки в истории). */
enum class TransactionCategory {
    SHOPPING,
    TRANSPORT,
    FOOD,
    TRANSFER,
    SUBSCRIPTION,
    OTHER
}

/**
 * Операция по карте.
 *
 * [amountMinor] — сумма в минорных единицах валюты (копейках), чтобы избежать
 * ошибок округления с плавающей точкой.
 */
data class Transaction(
    val id: String,
    val cardId: Long,
    val cardLast4: String,
    val cardBrand: CardBrand,
    val merchantName: String,
    val category: TransactionCategory,
    val amountMinor: Long,
    val currency: String,
    val status: TransactionStatus,
    val timestamp: Long,
    val description: String?,
    val authCode: String?
)
