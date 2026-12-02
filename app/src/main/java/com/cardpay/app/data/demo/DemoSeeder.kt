package com.cardpay.app.data.demo

import com.cardpay.app.data.crypto.CardCrypto
import com.cardpay.app.data.local.dao.CardDao
import com.cardpay.app.data.local.dao.TransactionDao
import com.cardpay.app.data.local.entity.CardEntity
import com.cardpay.app.data.local.entity.TransactionEntity
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.TransactionCategory
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.domain.repository.SettingsRepository
import com.cardpay.app.domain.validation.CardValidator
import java.util.concurrent.TimeUnit

/**
 * Заполняет базу демонстрационными картами и операциями при первом запуске,
 * чтобы приложение сразу выглядело как на референсе.
 *
 * Номера карт — тестовые (проходят проверку Луна) и хранятся в зашифрованном виде.
 */
class DemoSeeder(
    private val cardDao: CardDao,
    private val transactionDao: TransactionDao,
    private val crypto: CardCrypto,
    private val settingsRepository: SettingsRepository
) {

    suspend fun seedIfNeeded() {
        if (settingsRepository.isDemoSeeded()) return

        if (cardDao.count() == 0) {
            val now = System.currentTimeMillis()
            val ids = DEMO_CARDS.mapIndexed { index, demo ->
                val encrypted = crypto.encrypt(demo.pan)
                cardDao.insert(
                    CardEntity(
                        brand = demo.brand.name,
                        last4 = demo.pan.takeLast(4),
                        maskedNumber = CardValidator.maskNumber(demo.pan),
                        expiryMonth = demo.expiryMonth,
                        expiryYear = demo.expiryYear,
                        holderName = demo.holderName,
                        bankName = demo.bankName,
                        colorIndex = demo.colorIndex,
                        isBlocked = false,
                        isDefault = index == 0,
                        encryptedPan = encrypted.cipherText,
                        iv = encrypted.iv,
                        createdAt = now - index * TimeUnit.HOURS.toMillis(1)
                    )
                )
            }

            if (transactionDao.count() == 0) {
                val cardIds = ids
                DEMO_TRANSACTIONS.forEachIndexed { index, demo ->
                    val cardId = cardIds.getOrElse(demo.cardIndex) { cardIds.first() }
                    transactionDao.insert(
                        TransactionEntity(
                            id = "demo-$index",
                            cardId = cardId,
                            cardLast4 = DEMO_CARDS[demo.cardIndex].pan.takeLast(4),
                            cardBrand = DEMO_CARDS[demo.cardIndex].brand.name,
                            merchantName = demo.merchant,
                            category = demo.category.name,
                            amountMinor = demo.amountMinor,
                            currency = "RUB",
                            status = TransactionStatus.SUCCESS.name,
                            timestamp = now - demo.hoursAgo * TimeUnit.HOURS.toMillis(1),
                            description = demo.description,
                            authCode = (100000 + index * 137).toString()
                        )
                    )
                }
            }
        }
        settingsRepository.setDemoSeeded(true)
    }

    private data class DemoCard(
        val pan: String,
        val brand: CardBrand,
        val bankName: String,
        val holderName: String,
        val expiryMonth: Int,
        val expiryYear: Int,
        val colorIndex: Int
    )

    private data class DemoTransaction(
        val merchant: String,
        val category: TransactionCategory,
        val amountMinor: Long,
        val hoursAgo: Long,
        val cardIndex: Int,
        val description: String? = null
    )

    private companion object {
        val DEMO_CARDS = listOf(
            DemoCard("4242424242424242", CardBrand.VISA, "Visa Classic", "IVAN IVANOV", 12, 2029, 0),
            DemoCard("5486111100077764", CardBrand.MASTERCARD, "Mastercard Gold", "IVAN IVANOV", 8, 2028, 1),
            DemoCard("2200700000082023", CardBrand.MIR, "Tinkoff Black", "IVAN IVANOV", 5, 2030, 2),
            DemoCard("2202200000059012", CardBrand.MIR, "СберКард", "IVAN IVANOV", 3, 2031, 3)
        )

        val DEMO_TRANSACTIONS = listOf(
            DemoTransaction("Оплата в магазине", TransactionCategory.SHOPPING, 245_000L, 1, 0, "Покупка по карте"),
            DemoTransaction("Uber", TransactionCategory.TRANSPORT, 56_000L, 3, 0),
            DemoTransaction("Перевод другу", TransactionCategory.TRANSFER, 100_000L, 26, 1),
            DemoTransaction("Spotify", TransactionCategory.SUBSCRIPTION, 16_900L, 27, 1),
            DemoTransaction("Кафе «Вкусно»", TransactionCategory.FOOD, 85_000L, 50, 3),
            DemoTransaction("Авито", TransactionCategory.SHOPPING, 212_000L, 74, 2)
        )
    }
}
