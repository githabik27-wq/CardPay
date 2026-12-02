package com.cardpay.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Таблица карт.
 *
 * PAN хранится только в зашифрованном виде ([encryptedPan] + [iv], AES-256-GCM).
 * CVV не сохраняется вообще.
 */
@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val brand: String,
    val last4: String,
    val maskedNumber: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val holderName: String,
    val bankName: String?,
    val colorIndex: Int,
    val isBlocked: Boolean,
    val isDefault: Boolean,
    val encryptedPan: String,
    val iv: String,
    val createdAt: Long
)
