package com.cardpay.app.data.repository

import com.cardpay.app.core.util.suspendRunCatching
import com.cardpay.app.data.crypto.CardCrypto
import com.cardpay.app.data.crypto.EncryptedData
import com.cardpay.app.data.local.dao.CardDao
import com.cardpay.app.data.local.entity.CardEntity
import com.cardpay.app.data.local.toDomain
import com.cardpay.app.domain.gateway.PaymentGateway
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.NewCard
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.repository.CardRepository
import com.cardpay.app.domain.validation.CardValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

/**
 * Репозиторий карт: Room для хранения, Android Keystore для шифрования PAN,
 * платёжный шлюз для проверки карты перед добавлением.
 */
class CardRepositoryImpl(
    private val cardDao: CardDao,
    private val crypto: CardCrypto,
    private val gateway: PaymentGateway,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val onCardsChanged: () -> Unit = {}
) : CardRepository {

    override fun observeCards(): Flow<List<Card>> =
        cardDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeCard(id: Long): Flow<Card?> =
        cardDao.observeById(id).map { it?.toDomain() }

    override suspend fun getCard(id: Long): Card? = cardDao.getById(id)?.toDomain()

    override suspend fun addCard(newCard: NewCard): Result<Card> {
        val pan = newCard.number.filter { it.isDigit() }

        // 1. Проверяем карту на стороне шлюза.
        val verification = gateway.verifyCard(
            pan = pan,
            expiryMonth = newCard.expiryMonth,
            expiryYear = CardValidator.normalizeYear(newCard.expiryYear),
            holderName = newCard.holderName
        ).getOrElse { return Result.failure(it) }

        // 2. Шифруем PAN и сохраняем карту. CVV не сохраняется.
        return suspendRunCatching {
            val encrypted = crypto.encrypt(pan)
            val entity = CardEntity(
                brand = verification.brand.name,
                last4 = pan.takeLast(4),
                maskedNumber = CardValidator.maskNumber(pan),
                expiryMonth = newCard.expiryMonth,
                expiryYear = CardValidator.normalizeYear(newCard.expiryYear),
                holderName = newCard.holderName.trim().uppercase(Locale.ROOT),
                bankName = verification.bankName,
                colorIndex = colorIndexFor(verification.brand, pan),
                isBlocked = false,
                isDefault = cardDao.count() == 0,
                encryptedPan = encrypted.cipherText,
                iv = encrypted.iv,
                createdAt = clock()
            )
            val id = cardDao.insert(entity)
            onCardsChanged()
            entity.copy(id = id).toDomain()
        }
    }

    override suspend fun deleteCard(id: Long): Result<Unit> = suspendRunCatching {
        cardDao.deleteById(id)
        onCardsChanged()
    }

    override suspend fun setBlocked(id: Long, blocked: Boolean): Result<Unit> = suspendRunCatching {
        cardDao.setBlocked(id, blocked)
        onCardsChanged()
    }

    override suspend fun setDefault(id: Long): Result<Unit> = suspendRunCatching {
        cardDao.setDefault(id)
        onCardsChanged()
    }

    override suspend fun decryptPan(cardId: Long): String {
        val entity = cardDao.getById(cardId)
            ?: throw PaymentException(PaymentError.CARD_NOT_FOUND)
        return crypto.decrypt(EncryptedData(entity.encryptedPan, entity.iv))
    }

    /** Подбирает цвет карты в зависимости от платёжной системы. */
    private fun colorIndexFor(brand: CardBrand, pan: String): Int = when (brand) {
        CardBrand.VISA -> 0
        CardBrand.MASTERCARD -> 1
        CardBrand.MIR -> 3
        else -> (pan.hashCode() and Int.MAX_VALUE) % CARD_COLOR_COUNT
    }

    private companion object {
        const val CARD_COLOR_COUNT = 5
    }
}
