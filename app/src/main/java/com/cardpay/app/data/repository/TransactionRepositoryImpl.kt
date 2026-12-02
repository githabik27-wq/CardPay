package com.cardpay.app.data.repository

import com.cardpay.app.data.local.dao.TransactionDao
import com.cardpay.app.data.local.toDomain
import com.cardpay.app.data.local.toEntity
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Репозиторий истории операций поверх Room. */
class TransactionRepositoryImpl(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override fun observeHistory(): Flow<List<Transaction>> =
        transactionDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTransaction(id: String): Transaction? =
        transactionDao.getById(id)?.toDomain()

    override suspend fun addTransaction(transaction: Transaction) {
        transactionDao.insert(transaction.toEntity())
    }
}
