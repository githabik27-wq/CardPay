package com.cardpay.app.domain.usecase.history

import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

/** Наблюдает за историей операций (от новых к старым). */
class ObserveHistoryUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.observeHistory()
}

/** Возвращает операцию по идентификатору. */
class GetTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(id: String): Transaction? = repository.getTransaction(id)
}
