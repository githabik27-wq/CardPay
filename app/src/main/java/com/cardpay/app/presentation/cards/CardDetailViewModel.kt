package com.cardpay.app.presentation.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.usecase.card.DeleteCardUseCase
import com.cardpay.app.domain.usecase.card.ObserveCardUseCase
import com.cardpay.app.domain.usecase.card.SetCardBlockedUseCase
import com.cardpay.app.domain.usecase.card.SetDefaultCardUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Состояние экрана деталей карты. */
data class CardDetailUiState(
    val isLoading: Boolean = true,
    val card: Card? = null,
    val isDeleted: Boolean = false
)

/** ViewModel деталей карты: блокировка, выбор основной карты, удаление. */
class CardDetailViewModel(
    private val cardId: Long,
    observeCardUseCase: ObserveCardUseCase,
    private val setBlockedUseCase: SetCardBlockedUseCase,
    private val deleteCardUseCase: DeleteCardUseCase,
    private val setDefaultUseCase: SetDefaultCardUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CardDetailUiState())
    val uiState: StateFlow<CardDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeCardUseCase(cardId).collect { card ->
                _uiState.update { it.copy(isLoading = false, card = card) }
            }
        }
    }

    fun setBlocked(blocked: Boolean) {
        viewModelScope.launch { setBlockedUseCase(cardId, blocked) }
    }

    fun makeDefault() {
        viewModelScope.launch { setDefaultUseCase(cardId) }
    }

    fun delete() {
        viewModelScope.launch {
            deleteCardUseCase(cardId).onSuccess {
                _uiState.update { it.copy(isDeleted = true) }
            }
        }
    }
}
