package com.cardpay.app.domain.model

/** Типы ошибок оплаты. В UI сопоставляются с локализованными сообщениями. */
enum class PaymentError {
    DECLINED,
    LIMIT_EXCEEDED,
    BLOCKED_CARD,
    CARD_NOT_FOUND,
    INVALID_AMOUNT,
    UNSUPPORTED_CARD,
    NETWORK,
    UNKNOWN
}

/** Исключение, несущее типизированный код ошибки оплаты. */
class PaymentException(
    val error: PaymentError,
    cause: Throwable? = null
) : Exception(error.name, cause)
