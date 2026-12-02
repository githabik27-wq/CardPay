package com.cardpay.app.data.remote

import com.cardpay.app.domain.gateway.PaymentGateway
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.CardVerification
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.model.PaymentRequest
import com.cardpay.app.domain.model.PaymentResult
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.domain.validation.CardBrandDetector
import kotlinx.coroutines.delay
import java.util.UUID

/**
 * Демонстрационный шлюз: имитирует задержку сети и ответы сервера без реальных платежей.
 *
 * Правила имитации:
 *  - карты неизвестных платёжных систем не поддерживаются;
 *  - сумма больше [MAX_AMOUNT_MINOR] отклоняется по лимиту;
 *  - карты, оканчивающиеся на [DECLINE_LAST4], отклоняются банком.
 */
class DemoPaymentGateway(
    private val latencyMillis: Long = DEFAULT_LATENCY_MILLIS
) : PaymentGateway {

    override suspend fun verifyCard(
        pan: String,
        expiryMonth: Int,
        expiryYear: Int,
        holderName: String
    ): Result<CardVerification> {
        delay(latencyMillis)
        val brand = CardBrandDetector.detect(pan)
        if (brand == CardBrand.UNKNOWN) {
            return Result.failure(PaymentException(PaymentError.UNSUPPORTED_CARD))
        }
        return Result.success(
            CardVerification(
                brand = brand,
                bankName = bankNameFor(brand),
                supported = true
            )
        )
    }

    override suspend fun pay(request: PaymentRequest): Result<PaymentResult> {
        delay(latencyMillis)
        return when {
            request.amountMinor <= 0L ->
                Result.failure(PaymentException(PaymentError.INVALID_AMOUNT))

            request.amountMinor > MAX_AMOUNT_MINOR ->
                Result.failure(PaymentException(PaymentError.LIMIT_EXCEEDED))

            request.pan.takeLast(4) == DECLINE_LAST4 ->
                Result.failure(PaymentException(PaymentError.DECLINED))

            else -> Result.success(
                PaymentResult(
                    transactionId = UUID.randomUUID().toString(),
                    status = TransactionStatus.SUCCESS,
                    authCode = randomAuthCode(),
                    timestamp = System.currentTimeMillis(),
                    amountMinor = request.amountMinor,
                    currency = request.currency
                )
            )
        }
    }

    private fun bankNameFor(brand: CardBrand): String? = when (brand) {
        CardBrand.VISA -> "Visa Classic"
        CardBrand.MASTERCARD -> "Mastercard Gold"
        CardBrand.MIR -> "Мир"
        else -> null
    }

    private fun randomAuthCode(): String = (100000..999999).random().toString()

    companion object {
        const val DEFAULT_LATENCY_MILLIS = 1_800L

        /** Лимит демо-оплаты: 1 000 000 ₽. */
        const val MAX_AMOUNT_MINOR = 100_000_000L
        const val DECLINE_LAST4 = "0000"
    }
}
