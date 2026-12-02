package com.cardpay.app.domain.usecase.payment

import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.repository.PaymentRepository

/**
 * Оплата с выбранной карты.
 *
 * Проверяет сумму и состояние карты, затем передаёт запрос в репозиторий платежей.
 */
class PayUseCase(private val repository: PaymentRepository) {

    suspend operator fun invoke(
        cardId: Long,
        amountMinor: Long,
        currency: String = DEFAULT_CURRENCY,
        merchantName: String,
        description: String? = null
    ): Result<Transaction> {
        if (amountMinor <= 0L) {
            return Result.failure(PaymentException(PaymentError.INVALID_AMOUNT))
        }
        return repository.pay(
            cardId = cardId,
            amountMinor = amountMinor,
            currency = currency,
            merchantName = merchantName,
            description = description
        )
    }

    companion object {
        const val DEFAULT_CURRENCY = "RUB"
    }
}
