package com.cardpay.app.presentation.util

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.ui.graphics.vector.ImageVector
import com.cardpay.app.R
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.model.TransactionCategory
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.domain.validation.ValidationError

/** Сопоставление доменных типов со строковыми ресурсами и иконками UI. */

@StringRes
fun CardBrand.titleRes(): Int = when (this) {
    CardBrand.VISA -> R.string.brand_visa
    CardBrand.MASTERCARD -> R.string.brand_mastercard
    CardBrand.MIR -> R.string.brand_mir
    CardBrand.UNIONPAY -> R.string.brand_unionpay
    CardBrand.MAESTRO -> R.string.brand_maestro
    CardBrand.AMEX -> R.string.brand_amex
    CardBrand.JCB -> R.string.brand_jcb
    CardBrand.UNKNOWN -> R.string.brand_unknown
}

@StringRes
fun TransactionCategory.titleRes(): Int = when (this) {
    TransactionCategory.SHOPPING -> R.string.category_shopping
    TransactionCategory.TRANSPORT -> R.string.category_transport
    TransactionCategory.FOOD -> R.string.category_food
    TransactionCategory.TRANSFER -> R.string.category_transfer
    TransactionCategory.SUBSCRIPTION -> R.string.category_subscription
    TransactionCategory.OTHER -> R.string.category_other
}

fun TransactionCategory.icon(): ImageVector = when (this) {
    TransactionCategory.SHOPPING -> Icons.Filled.ShoppingBag
    TransactionCategory.TRANSPORT -> Icons.Filled.DirectionsCar
    TransactionCategory.FOOD -> Icons.Filled.Restaurant
    TransactionCategory.TRANSFER -> Icons.Filled.SwapHoriz
    TransactionCategory.SUBSCRIPTION -> Icons.Filled.Subscriptions
    TransactionCategory.OTHER -> Icons.Filled.Receipt
}

@StringRes
fun TransactionStatus.titleRes(): Int = when (this) {
    TransactionStatus.SUCCESS -> R.string.transaction_status_success
    TransactionStatus.PENDING -> R.string.transaction_status_pending
    TransactionStatus.FAILED -> R.string.transaction_status_failed
    TransactionStatus.REFUNDED -> R.string.transaction_status_refunded
}

@StringRes
fun PaymentError.messageRes(): Int = when (this) {
    PaymentError.DECLINED -> R.string.payment_error_declined
    PaymentError.LIMIT_EXCEEDED -> R.string.payment_error_limit
    PaymentError.BLOCKED_CARD -> R.string.payment_error_blocked
    PaymentError.CARD_NOT_FOUND -> R.string.payment_error_card_not_found
    PaymentError.INVALID_AMOUNT -> R.string.payment_error_invalid_amount
    PaymentError.UNSUPPORTED_CARD -> R.string.payment_error_unsupported_card
    PaymentError.NETWORK -> R.string.payment_error_network
    PaymentError.UNKNOWN -> R.string.payment_error_unknown
}

@StringRes
fun ValidationError.messageRes(): Int = when (this) {
    ValidationError.NUMBER_EMPTY -> R.string.error_number_empty
    ValidationError.NUMBER_LENGTH -> R.string.error_number_length
    ValidationError.NUMBER_LUHN -> R.string.error_number_luhn
    ValidationError.BRAND_UNSUPPORTED -> R.string.error_brand_unsupported
    ValidationError.EXPIRY_EMPTY -> R.string.error_expiry_empty
    ValidationError.EXPIRY_INVALID -> R.string.error_expiry_invalid
    ValidationError.EXPIRY_EXPIRED -> R.string.error_expiry_expired
    ValidationError.CVV_EMPTY -> R.string.error_cvv_empty
    ValidationError.CVV_LENGTH -> R.string.error_cvv_length
    ValidationError.HOLDER_EMPTY -> R.string.error_holder_empty
    ValidationError.HOLDER_INVALID -> R.string.error_holder_invalid
}

/** Приводит исключение к типизированной ошибке оплаты. */
fun Throwable.toPaymentError(): PaymentError =
    (this as? PaymentException)?.error ?: PaymentError.UNKNOWN
