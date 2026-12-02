package com.cardpay.app.domain.repository

import com.cardpay.app.domain.model.Transaction

/** Репозиторий платежей. */
interface PaymentRepository {

    /**
     * Выполняет оплату с указанной карты и сохраняет операцию в историю.
     * При успехе отправляет локальное уведомление.
     */
    suspend fun pay(
        cardId: Long,
        amountMinor: Long,
        currency: String,
        merchantName: String,
        description: String? = null
    ): Result<Transaction>
}
