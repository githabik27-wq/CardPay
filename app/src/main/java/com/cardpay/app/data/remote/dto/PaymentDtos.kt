package com.cardpay.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** DTO для REST API платёжного сервиса. */

@Serializable
data class PayRequestDto(
    @SerialName("card_number") val cardNumber: String,
    @SerialName("expiry_month") val expiryMonth: Int,
    @SerialName("expiry_year") val expiryYear: Int,
    @SerialName("holder_name") val holderName: String,
    @SerialName("amount") val amountMinor: Long,
    @SerialName("currency") val currency: String,
    @SerialName("merchant") val merchant: String,
    @SerialName("description") val description: String? = null
)

@Serializable
data class PayResponseDto(
    @SerialName("transaction_id") val transactionId: String,
    @SerialName("status") val status: String,
    @SerialName("auth_code") val authCode: String? = null,
    @SerialName("timestamp") val timestamp: Long,
    @SerialName("amount") val amountMinor: Long,
    @SerialName("currency") val currency: String
)

@Serializable
data class VerifyCardRequestDto(
    @SerialName("card_number") val cardNumber: String,
    @SerialName("expiry_month") val expiryMonth: Int,
    @SerialName("expiry_year") val expiryYear: Int,
    @SerialName("holder_name") val holderName: String
)

@Serializable
data class VerifyCardResponseDto(
    @SerialName("brand") val brand: String,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("supported") val supported: Boolean = true
)

@Serializable
data class AddCardRequestDto(
    @SerialName("card_number") val cardNumber: String,
    @SerialName("expiry_month") val expiryMonth: Int,
    @SerialName("expiry_year") val expiryYear: Int,
    @SerialName("holder_name") val holderName: String
)

@Serializable
data class CardDto(
    @SerialName("id") val id: String,
    @SerialName("brand") val brand: String,
    @SerialName("last4") val last4: String,
    @SerialName("expiry_month") val expiryMonth: Int,
    @SerialName("expiry_year") val expiryYear: Int,
    @SerialName("holder_name") val holderName: String,
    @SerialName("bank_name") val bankName: String? = null,
    @SerialName("blocked") val blocked: Boolean = false
)

@Serializable
data class TransactionDto(
    @SerialName("id") val id: String,
    @SerialName("card_id") val cardId: String,
    @SerialName("card_last4") val cardLast4: String,
    @SerialName("card_brand") val cardBrand: String,
    @SerialName("merchant") val merchant: String,
    @SerialName("category") val category: String = "OTHER",
    @SerialName("amount") val amountMinor: Long,
    @SerialName("currency") val currency: String,
    @SerialName("status") val status: String,
    @SerialName("timestamp") val timestamp: Long,
    @SerialName("description") val description: String? = null,
    @SerialName("auth_code") val authCode: String? = null
)
