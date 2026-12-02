package com.cardpay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Таблица истории операций. */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey
    val id: String,
    val cardId: Long,
    val cardLast4: String,
    val cardBrand: String,
    val merchantName: String,
    val category: String,
    val amountMinor: Long,
    val currency: String,
    val status: String,
    val timestamp: Long,
    val description: String?,
    val authCode: String?
)
