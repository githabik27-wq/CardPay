package com.cardpay.app.presentation.history

import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionCategory
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.domain.usecase.history.ObserveHistoryUseCase
import com.cardpay.app.testing.FakeTransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

/** Unit-тесты группировки истории по дням. */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun transaction(id: String, dateTime: LocalDateTime) = Transaction(
        id = id,
        cardId = 1L,
        cardLast4 = "4242",
        cardBrand = CardBrand.VISA,
        merchantName = "Магазин $id",
        category = TransactionCategory.SHOPPING,
        amountMinor = 100_000L,
        currency = "RUB",
        status = TransactionStatus.SUCCESS,
        timestamp = dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
        description = null,
        authCode = null
    )

    @Test
    fun `transactions grouped by days with headers`() = runTest {
        val repository = FakeTransactionRepository()
        repository.addTransaction(transaction("tx-1", LocalDateTime.of(2026, 12, 2, 10, 0)))
        repository.addTransaction(transaction("tx-2", LocalDateTime.of(2026, 12, 2, 12, 0)))
        repository.addTransaction(transaction("tx-3", LocalDateTime.of(2026, 12, 1, 9, 0)))

        val viewModel = HistoryViewModel(ObserveHistoryUseCase(repository))
        val state = viewModel.uiState.first { !it.isLoading }

        val headers = state.items.filterIsInstance<HistoryItem.Header>()
        val items = state.items.filterIsInstance<HistoryItem.Item>()

        assertEquals(2, headers.size)
        assertEquals(3, items.size)
        assertFalse(state.isLoading)
    }

    @Test
    fun `empty history gives empty list`() = runTest {
        val repository = FakeTransactionRepository()
        val viewModel = HistoryViewModel(ObserveHistoryUseCase(repository))

        val state = viewModel.uiState.first { !it.isLoading }

        assertTrue(state.items.isEmpty())
    }
}
