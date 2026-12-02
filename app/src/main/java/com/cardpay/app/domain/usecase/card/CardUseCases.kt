package com.cardpay.app.domain.usecase.card

import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.NewCard
import com.cardpay.app.domain.repository.CardRepository
import com.cardpay.app.domain.validation.CardField
import com.cardpay.app.domain.validation.CardValidator
import com.cardpay.app.domain.validation.ValidationResult
import kotlinx.coroutines.flow.Flow

/** Наблюдает за списком карт. */
class ObserveCardsUseCase(private val repository: CardRepository) {
    operator fun invoke(): Flow<List<Card>> = repository.observeCards()
}

/** Наблюдает за одной картой. */
class ObserveCardUseCase(private val repository: CardRepository) {
    operator fun invoke(id: Long): Flow<Card?> = repository.observeCard(id)
}

/** Возвращает карту по идентификатору. */
class GetCardUseCase(private val repository: CardRepository) {
    suspend operator fun invoke(id: Long): Card? = repository.getCard(id)
}

/**
 * Добавляет карту: валидирует данные, проверяет карту через шлюз,
 * шифрует PAN и сохраняет карту.
 */
class AddCardUseCase(
    private val repository: CardRepository,
    private val validator: CardValidator
) {
    suspend operator fun invoke(newCard: NewCard): Result<Card> {
        val validation = validator.validate(newCard)
        val firstError = validation.values.firstOrNull { !it.isValid }
        if (firstError != null) {
            return Result.failure(IllegalArgumentException("Validation failed: $firstError"))
        }
        return repository.addCard(newCard)
    }
}

/** Удаляет карту. */
class DeleteCardUseCase(private val repository: CardRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.deleteCard(id)
}

/** Блокирует или разблокирует карту. */
class SetCardBlockedUseCase(private val repository: CardRepository) {
    suspend operator fun invoke(id: Long, blocked: Boolean): Result<Unit> =
        repository.setBlocked(id, blocked)
}

/** Делает карту основной (используется по умолчанию для оплаты и виджета). */
class SetDefaultCardUseCase(private val repository: CardRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.setDefault(id)
}

/** Проверяет корректность введённых данных карты (без сохранения). */
class ValidateCardUseCase(private val validator: CardValidator) {
    operator fun invoke(newCard: NewCard): Map<CardField, ValidationResult> =
        validator.validate(newCard)
}
