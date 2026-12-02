package com.cardpay.app.presentation.history

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.core.util.DateFormatter
import com.cardpay.app.core.util.MoneyFormatter
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.presentation.components.AppTopBar
import com.cardpay.app.presentation.components.EmptyState
import com.cardpay.app.presentation.components.LoadingState
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.SurfaceDark
import com.cardpay.app.presentation.theme.SurfaceElevated
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary
import com.cardpay.app.presentation.util.icon
import com.cardpay.app.presentation.util.titleRes
import java.time.LocalDate

/** Экран истории операций, сгруппированных по дням. */
@Composable
fun HistoryScreen(
    factory: ViewModelProvider.Factory,
    onTransactionClick: (String) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }
    val yesterday = remember { today.minusDays(1) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(R.string.history_title))

        when {
            state.isLoading -> LoadingState()

            state.items.isEmpty() -> EmptyState(
                icon = Icons.Filled.History,
                title = stringResource(R.string.history_empty_title),
                subtitle = stringResource(R.string.history_empty_subtitle)
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = state.items,
                    key = { item ->
                        when (item) {
                            is HistoryItem.Header -> "header-${item.dayKey}"
                            is HistoryItem.Item -> item.transaction.id
                        }
                    }
                ) { item ->
                    when (item) {
                        is HistoryItem.Header -> HistoryHeader(
                            title = when (item.dayKey) {
                                today -> stringResource(R.string.history_today)
                                yesterday -> stringResource(R.string.history_yesterday)
                                else -> DateFormatter.formatDate(item.timestamp)
                            }
                        )

                        is HistoryItem.Item -> TransactionRow(
                            transaction = item.transaction,
                            onClick = { onTransactionClick(item.transaction.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = transaction.category.icon(),
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.merchantName,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${stringResource(transaction.category.titleRes())} · " +
                    DateFormatter.formatTime(transaction.timestamp),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        Text(
            text = "-${MoneyFormatter.format(transaction.amountMinor, transaction.currency)}",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
    }
}
