package com.cardpay.app.domain.repository

import com.cardpay.app.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

/** Репозиторий истории операций. */
interface TransactionRepository {

    fun observeHistory(): Flow<List<Transaction>>

    suspend fun getTransaction(id: String): Transaction?

    suspend fun addTransaction(transaction: Transaction)
}
