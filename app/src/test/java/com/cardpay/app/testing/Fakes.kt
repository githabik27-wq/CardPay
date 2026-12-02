package com.cardpay.app.testing

import com.cardpay.app.data.crypto.CardCrypto
import com.cardpay.app.data.crypto.EncryptedData
import com.cardpay.app.data.local.dao.CardDao
import com.cardpay.app.data.local.entity.CardEntity
import com.cardpay.app.domain.gateway.PaymentGateway
import com.cardpay.app.domain.model.AppSettings
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.CardVerification
import com.cardpay.app.domain.model.NewCard
import com.cardpay.app.domain.model.PaymentRequest
import com.cardpay.app.domain.model.PaymentResult
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.domain.repository.CardRepository
import com.cardpay.app.domain.repository.SettingsRepository
import com.cardpay.app.domain.repository.TransactionRepository
import com.cardpay.app.domain.validation.CardBrandDetector
import com.cardpay.app.domain.validation.CardValidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Тестовые заглушки (fakes) для unit-тестов.
 * Простые синхронные реализации без Android-зависимостей.
 */

fun testCard(
    id: Long,
    brand: CardBrand = CardBrand.VISA,
    last4: String = "4242",
    isDefault: Boolean = false,
    isBlocked: Boolean = false
): Card = Card(
    id = id,
    brand = brand,
    last4 = last4,
    maskedNumber = "•••• •••• •••• $last4",
    expiryMonth = 12,
    expiryYear = 2029,
    holderName = "IVAN IVANOV",
    bankName = "Visa Classic",
    colorIndex = 0,
    isBlocked = isBlocked,
    isDefault = isDefault,
    createdAt = 0L
)

class FakeCardRepository : CardRepository {

    private val cardsFlow = MutableStateFlow<List<Card>>(emptyList())

    /** Позволяет подменить результат добавления карты (например, ошибкой шлюза). */
    var addCardResult: Result<Card>? = null

    val cards: List<Card> get() = cardsFlow.value

    fun seed(vararg cards: Card) {
        cardsFlow.value = cards.toList()
    }

    override fun observeCards(): Flow<List<Card>> = cardsFlow

    override fun observeCard(id: Long): Flow<Card?> =
        cardsFlow.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getCard(id: Long): Card? = cards.firstOrNull { it.id == id }

    override suspend fun addCard(newCard: NewCard): Result<Card> {
        addCardResult?.let { return it }
        val card = Card(
            id = (cards.size + 1).toLong(),
            brand = CardBrandDetector.detect(newCard.number),
            last4 = newCard.number.takeLast(4),
            maskedNumber = CardValidator.maskNumber(newCard.number),
            expiryMonth = newCard.expiryMonth,
            expiryYear = CardValidator.normalizeYear(newCard.expiryYear),
            holderName = newCard.holderName,
            bankName = null,
            colorIndex = 0,
            isBlocked = false,
            isDefault = cards.isEmpty(),
            createdAt = 0L
        )
        cardsFlow.update { it + card }
        return Result.success(card)
    }

    override suspend fun deleteCard(id: Long): Result<Unit> {
        cardsFlow.update { list -> list.filterNot { it.id == id } }
        return Result.success(Unit)
    }

    override suspend fun setBlocked(id: Long, blocked: Boolean): Result<Unit> {
        cardsFlow.update { list ->
            list.map { if (it.id == id) it.copy(isBlocked = blocked) else it }
        }
        return Result.success(Unit)
    }

    override suspend fun setDefault(id: Long): Result<Unit> {
        cardsFlow.update { list ->
            list.map { it.copy(isDefault = it.id == id) }
        }
        return Result.success(Unit)
    }

    override suspend fun decryptPan(cardId: Long): String = "4242424242424242"
}

class FakePaymentGateway : PaymentGateway {

    var verifyResult: Result<CardVerification> = Result.success(
        CardVerification(brand = CardBrand.VISA, bankName = "Visa Classic", supported = true)
    )
    var payResult: Result<PaymentResult>? = null
    var lastPaymentRequest: PaymentRequest? = null

    override suspend fun verifyCard(
        pan: String,
        expiryMonth: Int,
        expiryYear: Int,
        holderName: String
    ): Result<CardVerification> = verifyResult

    override suspend fun pay(request: PaymentRequest): Result<PaymentResult> {
        lastPaymentRequest = request
        return payResult ?: Result.success(
            PaymentResult(
                transactionId = "tx-test-1",
                status = TransactionStatus.SUCCESS,
                authCode = "123456",
                timestamp = 1_700_000_000_000L,
                amountMinor = request.amountMinor,
                currency = request.currency
            )
        )
    }
}

class FakeTransactionRepository : TransactionRepository {

    private val transactionsFlow = MutableStateFlow<List<Transaction>>(emptyList())

    val transactions: List<Transaction> get() = transactionsFlow.value

    override fun observeHistory(): Flow<List<Transaction>> = transactionsFlow

    override suspend fun getTransaction(id: String): Transaction? =
        transactions.firstOrNull { it.id == id }

    override suspend fun addTransaction(transaction: Transaction) {
        transactionsFlow.update { listOf(transaction) + it }
    }
}

class FakeSettingsRepository : SettingsRepository {

    private val state = MutableStateFlow(AppSettings())

    override val settings: Flow<AppSettings> = state

    var demoSeeded: Boolean = false

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        state.update { it.copy(onboardingCompleted = completed) }
    }

    override suspend fun setBiometricEnabled(enabled: Boolean) {
        state.update { it.copy(biometricEnabled = enabled) }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        state.update { it.copy(notificationsEnabled = enabled) }
    }

    override suspend fun isDemoSeeded(): Boolean = demoSeeded

    override suspend fun setDemoSeeded(seeded: Boolean) {
        demoSeeded = seeded
    }
}

/** Заглушка шифрования: обратимое «шифрование» без Android Keystore. */
class FakeCardCrypto : CardCrypto {

    override fun encrypt(plainText: String): EncryptedData =
        EncryptedData(cipherText = "enc:$plainText", iv = "iv")

    override fun decrypt(data: EncryptedData): String =
        data.cipherText.removePrefix("enc:")
}

/** Заглушка DAO карт поверх списка в памяти. */
class FakeCardDao : CardDao {

    private val entitiesFlow = MutableStateFlow<List<CardEntity>>(emptyList())
    private var nextId = 1L

    val entities: List<CardEntity> get() = entitiesFlow.value

    fun seed(vararg entities: CardEntity) {
        entitiesFlow.value = entities.toList()
        nextId = (entities.maxOfOrNull { it.id } ?: 0L) + 1L
    }

    override fun observeAll(): Flow<List<CardEntity>> = entitiesFlow

    override fun observeById(id: Long): Flow<CardEntity?> =
        entitiesFlow.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): CardEntity? = entities.firstOrNull { it.id == id }

    override suspend fun getDefault(): CardEntity? = entities.firstOrNull { it.isDefault }

    override suspend fun insert(card: CardEntity): Long {
        val id = if (card.id == 0L) nextId++ else card.id
        entitiesFlow.update { it + card.copy(id = id) }
        return id
    }

    override suspend fun deleteById(id: Long) {
        entitiesFlow.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun setBlocked(id: Long, blocked: Boolean) {
        entitiesFlow.update { list ->
            list.map { if (it.id == id) it.copy(isBlocked = blocked) else it }
        }
    }

    override suspend fun clearDefault() {
        entitiesFlow.update { list -> list.map { it.copy(isDefault = false) } }
    }

    override suspend fun markDefault(id: Long) {
        entitiesFlow.update { list ->
            list.map { if (it.id == id) it.copy(isDefault = true) else it }
        }
    }

    override suspend fun setDefault(id: Long) {
        clearDefault()
        markDefault(id)
    }

    override suspend fun count(): Int = entities.size
}
