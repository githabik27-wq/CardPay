package com.cardpay.app.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.core.util.DateFormatter
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.usecase.history.ObserveHistoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

/** Элемент списка истории: заголовок дня или операция. */
sealed interface HistoryItem {
    data class Header(val dayKey: LocalDate, val timestamp: Long) : HistoryItem
    data class Item(val transaction: Transaction) : HistoryItem
}

/** Состояние экрана истории. */
data class HistoryUiState(
    val isLoading: Boolean = true,
    val items: List<HistoryItem> = emptyList()
)

/** ViewModel истории: группирует операции по дням. */
class HistoryViewModel(observeHistory: ObserveHistoryUseCase) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = observeHistory()
        .map { transactions ->
            val items = buildList {
                var currentDay: LocalDate? = null
                transactions.forEach { transaction ->
                    val day = DateFormatter.dayKey(transaction.timestamp)
                    if (day != currentDay) {
                        currentDay = day
                        add(HistoryItem.Header(day, transaction.timestamp))
                    }
                    add(HistoryItem.Item(transaction))
                }
            }
            HistoryUiState(isLoading = false, items = items)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HistoryUiState()
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
