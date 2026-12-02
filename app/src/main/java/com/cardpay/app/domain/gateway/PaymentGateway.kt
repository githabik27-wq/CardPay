package com.cardpay.app.domain.gateway

import com.cardpay.app.domain.model.CardVerification
import com.cardpay.app.domain.model.PaymentRequest
import com.cardpay.app.domain.model.PaymentResult

/**
 * Платёжный шлюз.
 *
 * Реализации:
 *  - `RetrofitPaymentGateway` — боевой (REST API: /api/pay, /api/pay/verify);
 *  - `DemoPaymentGateway` — локальная имитация для демо-режима.
 */
interface PaymentGateway {

    suspend fun verifyCard(
        pan: String,
        expiryMonth: Int,
        expiryYear: Int,
        holderName: String
    ): Result<CardVerification>

    suspend fun pay(request: PaymentRequest): Result<PaymentResult>
}
