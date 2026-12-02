package com.cardpay.app.data.remote

import com.cardpay.app.data.remote.dto.PayRequestDto
import com.cardpay.app.data.remote.dto.PayResponseDto
import com.cardpay.app.data.remote.dto.VerifyCardRequestDto
import com.cardpay.app.data.remote.dto.VerifyCardResponseDto
import com.cardpay.app.domain.gateway.PaymentGateway
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.CardVerification
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.model.PaymentRequest
import com.cardpay.app.domain.model.PaymentResult
import com.cardpay.app.domain.model.TransactionStatus
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Боевой шлюз: общается с REST API и преобразует ошибки сети в [PaymentError]. */
class RetrofitPaymentGateway(private val api: PaymentApi) : PaymentGateway {

    override suspend fun verifyCard(
        pan: String,
        expiryMonth: Int,
        expiryYear: Int,
        holderName: String
    ): Result<CardVerification> = apiCall {
        val response = api.verifyCard(
            VerifyCardRequestDto(
                cardNumber = pan,
                expiryMonth = expiryMonth,
                expiryYear = expiryYear,
                holderName = holderName
            )
        )
        response.toDomain()
    }

    override suspend fun pay(request: PaymentRequest): Result<PaymentResult> = apiCall {
        val response = api.pay(request.toDto())
        response.toDomain()
    }

    private suspend inline fun <T> apiCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        Result.failure(PaymentException(mapError(throwable), throwable))
    }

    private fun mapError(throwable: Throwable): PaymentError = when (throwable) {
        is PaymentException -> throwable.error
        is IOException -> PaymentError.NETWORK
        is HttpException -> when (throwable.code()) {
            402, 403 -> PaymentError.DECLINED
            404 -> PaymentError.CARD_NOT_FOUND
            422 -> PaymentError.UNSUPPORTED_CARD
            429 -> PaymentError.LIMIT_EXCEEDED
            else -> PaymentError.UNKNOWN
        }
        else -> PaymentError.UNKNOWN
    }

    private fun VerifyCardResponseDto.toDomain() = CardVerification(
        brand = runCatching { CardBrand.valueOf(brand.uppercase()) }
            .getOrDefault(CardBrand.UNKNOWN),
        bankName = bankName,
        supported = supported
    )

    private fun PaymentRequest.toDto() = PayRequestDto(
        cardNumber = pan,
        expiryMonth = expiryMonth,
        expiryYear = expiryYear,
        holderName = holderName,
        amountMinor = amountMinor,
        currency = currency,
        merchant = merchantName,
        description = description
    )

    private fun PayResponseDto.toDomain() = PaymentResult(
        transactionId = transactionId,
        status = runCatching { TransactionStatus.valueOf(status.uppercase()) }
            .getOrDefault(TransactionStatus.PENDING),
        authCode = authCode,
        timestamp = timestamp,
        amountMinor = amountMinor,
        currency = currency
    )
}
