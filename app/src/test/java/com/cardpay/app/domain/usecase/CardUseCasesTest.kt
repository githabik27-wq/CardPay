package com.cardpay.app.domain.usecase

import com.cardpay.app.domain.model.NewCard
import com.cardpay.app.domain.usecase.card.AddCardUseCase
import com.cardpay.app.domain.usecase.card.DeleteCardUseCase
import com.cardpay.app.domain.usecase.card.SetCardBlockedUseCase
import com.cardpay.app.domain.usecase.card.SetDefaultCardUseCase
import com.cardpay.app.domain.validation.CardValidator
import com.cardpay.app.testing.FakeCardRepository
import com.cardpay.app.testing.testCard
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** Unit-тесты use case'ов управления картами. */
class CardUseCasesTest {

    private val validator = CardValidator(
        clock = Clock.fixed(Instant.parse("2026-12-02T00:00:00Z"), ZoneId.of("UTC"))
    )

    @Test
    fun `addCardUseCase adds valid card`() = runTest {
        val repository = FakeCardRepository()
        val useCase = AddCardUseCase(repository, validator)

        val result = useCase(
            NewCard(
                number = "4242424242424242",
                expiryMonth = 12,
                expiryYear = 2029,
                cvv = "123",
                holderName = "IVAN IVANOV"
            )
        )

        assertTrue(result.isSuccess)
        assertEquals("4242", result.getOrNull()?.last4)
        assertEquals(1, repository.cards.size)
    }

    @Test
    fun `addCardUseCase rejects invalid number`() = runTest {
        val repository = FakeCardRepository()
        val useCase = AddCardUseCase(repository, validator)

        val result = useCase(
            NewCard(
                number = "4242424242424241",
                expiryMonth = 12,
                expiryYear = 2029,
                cvv = "123",
                holderName = "IVAN IVANOV"
            )
        )

        assertTrue(result.isFailure)
        assertTrue(repository.cards.isEmpty())
    }

    @Test
    fun `addCardUseCase rejects expired card`() = runTest {
        val repository = FakeCardRepository()
        val useCase = AddCardUseCase(repository, validator)

        val result = useCase(
            NewCard(
                number = "4242424242424242",
                expiryMonth = 1,
                expiryYear = 2020,
                cvv = "123",
                holderName = "IVAN IVANOV"
            )
        )

        assertTrue(result.isFailure)
        assertTrue(repository.cards.isEmpty())
    }

    @Test
    fun `deleteCardUseCase removes card`() = runTest {
        val repository = FakeCardRepository().apply {
            seed(testCard(id = 1L), testCard(id = 2L))
        }
        val useCase = DeleteCardUseCase(repository)

        val result = useCase(1L)

        assertTrue(result.isSuccess)
        assertEquals(listOf(2L), repository.cards.map { it.id })
    }

    @Test
    fun `setCardBlockedUseCase blocks and unblocks card`() = runTest {
        val repository = FakeCardRepository().apply {
            seed(testCard(id = 1L))
        }
        val useCase = SetCardBlockedUseCase(repository)

        useCase(1L, blocked = true)
        assertTrue(repository.cards.first().isBlocked)

        useCase(1L, blocked = false)
        assertFalse(repository.cards.first().isBlocked)
    }

    @Test
    fun `setDefaultCardUseCase switches default card`() = runTest {
        val repository = FakeCardRepository().apply {
            seed(testCard(id = 1L, isDefault = true), testCard(id = 2L))
        }
        val useCase = SetDefaultCardUseCase(repository)

        useCase(2L)

        assertFalse(repository.cards.first { it.id == 1L }.isDefault)
        assertTrue(repository.cards.first { it.id == 2L }.isDefault)
    }

    @Test
    fun `observeCards emits current list`() = runTest {
        val repository = FakeCardRepository().apply {
            seed(testCard(id = 1L), testCard(id = 2L))
        }

        val cards = repository.observeCards().first()

        assertEquals(2, cards.size)
    }
}
