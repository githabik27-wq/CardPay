package com.cardpay.app.domain.repository

import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.NewCard
import kotlinx.coroutines.flow.Flow

/** Репозиторий банковских карт. */
interface CardRepository {

    fun observeCards(): Flow<List<Card>>

    fun observeCard(id: Long): Flow<Card?>

    suspend fun getCard(id: Long): Card?

    /** Проверяет карту через шлюз, шифрует PAN и сохраняет карту. */
    suspend fun addCard(newCard: NewCard): Result<Card>

    suspend fun deleteCard(id: Long): Result<Unit>

    suspend fun setBlocked(id: Long, blocked: Boolean): Result<Unit>

    suspend fun setDefault(id: Long): Result<Unit>

    /**
     * Расшифровывает PAN карты. Вызывается только в момент оплаты,
     * результат не должен сохраняться или кэшироваться.
     */
    suspend fun decryptPan(cardId: Long): String
}
