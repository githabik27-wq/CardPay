package com.cardpay.app.data.repository

import com.cardpay.app.domain.model.NewCard
import com.cardpay.app.testing.FakeCardCrypto
import com.cardpay.app.testing.FakeCardDao
import com.cardpay.app.testing.FakePaymentGateway
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit-тесты репозитория карт: шифрование PAN, первая карта по умолчанию,
 * отсутствие CVV в хранилище.
 */
class CardRepositoryImplTest {

    private val dao = FakeCardDao()
    private val crypto = FakeCardCrypto()
    private val gateway = FakePaymentGateway()
    private val repository = CardRepositoryImpl(
        cardDao = dao,
        crypto = crypto,
        gateway = gateway,
        clock = { 1_700_000_000_000L }
    )

    private fun newCard(number: String = "4242424242424242") = NewCard(
        number = number,
        expiryMonth = 12,
        expiryYear = 2029,
        cvv = "123",
        holderName = "IVAN IVANOV"
    )

    @Test
    fun `adding card stores only encrypted pan`() = runTest {
        val result = repository.addCard(newCard())

        assertTrue(result.isSuccess)
        val entity = dao.entities.single()
        assertEquals("enc:4242424242424242", entity.encryptedPan)
        assertEquals("4242", entity.last4)
        assertEquals("•••• •••• •••• 4242", entity.maskedNumber)
    }

    @Test
    fun `cvv is never stored`() = runTest {
        repository.addCard(newCard())

        val entity = dao.entities.single()
        val stored = listOf(
            entity.encryptedPan, entity.iv, entity.last4, entity.maskedNumber
        ).joinToString()
        assertFalse(stored.contains("123"))
    }

    @Test
    fun `first card becomes default`() = runTest {
        repository.addCard(newCard())
        repository.addCard(newCard("5486111100077764"))

        assertTrue(dao.entities.first { it.last4 == "4242" }.isDefault)
        assertFalse(dao.entities.first { it.last4 == "7764" }.isDefault)
    }

    @Test
    fun `pan decryption returns original number`() = runTest {
        val card = repository.addCard(newCard()).getOrThrow()

        assertEquals("4242424242424242", repository.decryptPan(card.id))
    }

    @Test
    fun `blocking card updates entity`() = runTest {
        val card = repository.addCard(newCard()).getOrThrow()

        repository.setBlocked(card.id, blocked = true)

        assertTrue(dao.entities.single().isBlocked)
    }

    @Test
    fun `deleting card removes entity`() = runTest {
        val card = repository.addCard(newCard()).getOrThrow()

        repository.deleteCard(card.id)

        assertTrue(dao.entities.isEmpty())
    }

    @Test
    fun `gateway error does not save card`() = runTest {
        gateway.verifyResult = Result.failure(IllegalStateException("network"))

        val result = repository.addCard(newCard())

        assertTrue(result.isFailure)
        assertTrue(dao.entities.isEmpty())
    }
}
