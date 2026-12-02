package com.cardpay.app.presentation.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.usecase.card.ObserveCardsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Состояние экрана выбора карты. */
data class CardListUiState(
    val isLoading: Boolean = true,
    val cards: List<Card> = emptyList(),
    val selectedCardId: Long? = null
) {
    val selectedCard: Card?
        get() = cards.firstOrNull { it.id == selectedCardId }
}

/**
 * ViewModel списка карт.
 *
 * Выбранная карта хранится локально; если её удалили, выбирается основная.
 */
class CardListViewModel(observeCards: ObserveCardsUseCase) : ViewModel() {

    private val selectedId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<CardListUiState> = combine(observeCards(), selectedId) { cards, selected ->
        val effectiveSelection = when {
            cards.isEmpty() -> null
            selected != null && cards.any { it.id == selected } -> selected
            else -> cards.firstOrNull { it.isDefault }?.id ?: cards.first().id
        }
        CardListUiState(
            isLoading = false,
            cards = cards,
            selectedCardId = effectiveSelection
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CardListUiState()
    )

    fun selectCard(id: Long) {
        selectedId.value = id
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
