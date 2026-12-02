package com.cardpay.app.data.repository

import com.cardpay.app.domain.gateway.PaymentGateway
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.model.PaymentRequest
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionCategory
import com.cardpay.app.domain.repository.CardRepository
import com.cardpay.app.domain.repository.PaymentRepository
import com.cardpay.app.domain.repository.SettingsRepository
import com.cardpay.app.domain.repository.TransactionRepository
import com.cardpay.app.services.NotificationHelper
import kotlinx.coroutines.flow.first

/**
 * Репозиторий платежей: расшифровывает PAN на время запроса, вызывает шлюз,
 * сохраняет операцию в историю и отправляет уведомление.
 */
class PaymentRepositoryImpl(
    private val gateway: PaymentGateway,
    private val cardRepository: CardRepository,
    private val transactionRepository: TransactionRepository,
    private val settingsRepository: SettingsRepository,
    private val notificationHelper: NotificationHelper
) : PaymentRepository {

    override suspend fun pay(
        cardId: Long,
        amountMinor: Long,
        currency: String,
        merchantName: String,
        description: String?
    ): Result<Transaction> {
        val card = cardRepository.getCard(cardId)
            ?: return Result.failure(PaymentException(PaymentError.CARD_NOT_FOUND))
        if (card.isBlocked) {
            return Result.failure(PaymentException(PaymentError.BLOCKED_CARD))
        }

        // PAN существует в памяти только внутри этого вызова.
        val pan = cardRepository.decryptPan(cardId)
        val result = gateway.pay(
            PaymentRequest(
                cardId = card.id,
                pan = pan,
                expiryMonth = card.expiryMonth,
                expiryYear = card.expiryYear,
                holderName = card.holderName,
                amountMinor = amountMinor,
                currency = currency,
                merchantName = merchantName,
                description = description
            )
        ).getOrElse { return Result.failure(it) }

        val transaction = Transaction(
            id = result.transactionId,
            cardId = card.id,
            cardLast4 = card.last4,
            cardBrand = card.brand,
            merchantName = merchantName,
            category = TransactionCategory.SHOPPING,
            amountMinor = result.amountMinor,
            currency = result.currency,
            status = result.status,
            timestamp = result.timestamp,
            description = description,
            authCode = result.authCode
        )
        transactionRepository.addTransaction(transaction)

        if (settingsRepository.settings.first().notificationsEnabled) {
            notificationHelper.showPaymentSuccess(transaction)
        }
        return Result.success(transaction)
    }
}
