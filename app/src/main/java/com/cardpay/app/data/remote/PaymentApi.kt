package com.cardpay.app.data.remote

import com.cardpay.app.data.remote.dto.AddCardRequestDto
import com.cardpay.app.data.remote.dto.CardDto
import com.cardpay.app.data.remote.dto.PayRequestDto
import com.cardpay.app.data.remote.dto.PayResponseDto
import com.cardpay.app.data.remote.dto.TransactionDto
import com.cardpay.app.data.remote.dto.VerifyCardRequestDto
import com.cardpay.app.data.remote.dto.VerifyCardResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * REST API платёжного сервиса.
 *
 * Базовый URL задаётся в `BuildConfig.API_BASE_URL`.
 */
interface PaymentApi {

    /** Оплата с карты. */
    @POST("api/pay")
    suspend fun pay(@Body request: PayRequestDto): PayResponseDto

    /** Подтверждение оплаты (3-D Secure / push-подтверждение). */
    @POST("api/pay/verify")
    suspend fun verifyPayment(@Body request: PayRequestDto): PayResponseDto

    /** Проверка карты перед добавлением. */
    @POST("api/cards/verify")
    suspend fun verifyCard(@Body request: VerifyCardRequestDto): VerifyCardResponseDto

    @GET("api/cards")
    suspend fun getCards(): List<CardDto>

    @POST("api/cards")
    suspend fun addCard(@Body request: AddCardRequestDto): CardDto

    @DELETE("api/cards/{id}")
    suspend fun deleteCard(@Path("id") id: String)

    @GET("api/history")
    suspend fun getHistory(): List<TransactionDto>
}
