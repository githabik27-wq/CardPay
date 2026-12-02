package com.cardpay.app.domain.usecase

import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.PaymentException
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionCategory
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.domain.repository.PaymentRepository
import com.cardpay.app.domain.usecase.payment.PayUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit-тесты use case'а оплаты. */
class PayUseCaseTest {

    private class FakePaymentRepository : PaymentRepository {
        var payCalls = 0
        var result: Result<Transaction> = Result.success(
            Transaction(
                id = "tx-1",
                cardId = 1L,
                cardLast4 = "4242",
                cardBrand = com.cardpay.app.domain.model.CardBrand.VISA,
                merchantName = "Магазин",
                category = TransactionCategory.SHOPPING,
                amountMinor = 245_000L,
                currency = "RUB",
                status = TransactionStatus.SUCCESS,
                timestamp = 1_700_000_000_000L,
                description = null,
                authCode = "123456"
            )
        )

        override suspend fun pay(
            cardId: Long,
            amountMinor: Long,
            currency: String,
            merchantName: String,
            description: String?
        ): Result<Transaction> {
            payCalls++
            return result
        }
    }

    @Test
    fun `zero amount rejected without repository call`() = runTest {
        val repository = FakePaymentRepository()
        val useCase = PayUseCase(repository)

        val result = useCase(cardId = 1L, amountMinor = 0L, merchantName = "Магазин")

        assertTrue(result.isFailure)
        assertEquals(PaymentError.INVALID_AMOUNT, (result.exceptionOrNull() as? PaymentException)?.error)
        assertEquals(0, repository.payCalls)
    }

    @Test
    fun `negative amount is rejected`() = runTest {
        val repository = FakePaymentRepository()
        val useCase = PayUseCase(repository)

        val result = useCase(cardId = 1L, amountMinor = -100L, merchantName = "Магазин")

        assertTrue(result.isFailure)
        assertEquals(0, repository.payCalls)
    }

    @Test
    fun `positive amount passed to repository`() = runTest {
        val repository = FakePaymentRepository()
        val useCase = PayUseCase(repository)

        val result = useCase(cardId = 1L, amountMinor = 245_000L, merchantName = "Магазин")

        assertTrue(result.isSuccess)
        assertEquals(1, repository.payCalls)
        assertEquals("tx-1", result.getOrNull()?.id)
    }
}
