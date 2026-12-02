package com.cardpay.app.presentation.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.domain.model.Card
import com.cardpay.app.presentation.components.AppTopBar
import com.cardpay.app.presentation.components.CardThumbnail
import com.cardpay.app.presentation.components.EmptyState
import com.cardpay.app.presentation.components.LoadingState
import com.cardpay.app.presentation.components.PrimaryButton
import com.cardpay.app.presentation.components.SecondaryButton
import com.cardpay.app.presentation.theme.ErrorRed
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.SurfaceDark
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary
import com.cardpay.app.presentation.util.titleRes

/** Экран выбора карты для оплаты. */
@Composable
fun CardListScreen(
    factory: ViewModelProvider.Factory,
    onAddCard: () -> Unit,
    onPay: (Long) -> Unit,
    onCardDetails: (Long) -> Unit,
    viewModel: CardListViewModel = viewModel(factory = factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(title = stringResource(R.string.cards_title))

        when {
            state.isLoading -> LoadingState()

            state.cards.isEmpty() -> EmptyState(
                icon = Icons.Filled.CreditCard,
                title = stringResource(R.string.cards_empty_title),
                subtitle = stringResource(R.string.cards_empty_subtitle),
                action = {
                    PrimaryButton(
                        text = stringResource(R.string.cards_add),
                        onClick = onAddCard
                    )
                }
            )

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = state.cards, key = { it.id }) { card ->
                        CardRow(
                            card = card,
                            selected = card.id == state.selectedCardId,
                            onClick = { viewModel.selectCard(card.id) },
                            onDetails = { onCardDetails(card.id) }
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PrimaryButton(
                        text = stringResource(R.string.cards_pay),
                        onClick = { state.selectedCardId?.let(onPay) },
                        enabled = state.selectedCard?.isBlocked == false
                    )
                    SecondaryButton(
                        text = stringResource(R.string.cards_add),
                        onClick = onAddCard
                    )
                }
            }
        }
    }
}

@Composable
private fun CardRow(
    card: Card,
    selected: Boolean,
    onClick: () -> Unit,
    onDetails: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceDark)
            .border(1.5.dp, if (selected) PrimaryBlue else Color.Transparent, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CardThumbnail(colorIndex = card.colorIndex)
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = card.bankName ?: stringResource(card.brand.titleRes()),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${stringResource(card.brand.titleRes())} •••• ${card.last4}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            if (card.isBlocked) {
                Text(
                    text = stringResource(R.string.cards_blocked),
                    style = MaterialTheme.typography.labelMedium,
                    color = ErrorRed
                )
            }
        }

        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = PrimaryBlue,
                unselectedColor = TextSecondary
            )
        )
        IconButton(onClick = onDetails) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.common_more),
                tint = TextSecondary
            )
        }
    }
}
