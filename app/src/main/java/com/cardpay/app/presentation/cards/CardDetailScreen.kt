package com.cardpay.app.presentation.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.domain.model.Card
import com.cardpay.app.presentation.components.AppTopBar
import com.cardpay.app.presentation.components.BankCardView
import com.cardpay.app.presentation.components.DangerButton
import com.cardpay.app.presentation.components.EmptyState
import com.cardpay.app.presentation.components.LoadingState
import com.cardpay.app.presentation.components.SecondaryButton
import com.cardpay.app.presentation.theme.ErrorRed
import com.cardpay.app.presentation.theme.SuccessGreen
import com.cardpay.app.presentation.theme.SurfaceDark
import com.cardpay.app.presentation.theme.SurfaceElevated
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary

/** Экран деталей карты: блокировка, основная карта, удаление. */
@Composable
fun CardDetailScreen(
    factory: ViewModelProvider.Factory,
    onBack: () -> Unit,
    viewModel: CardDetailViewModel = viewModel(factory = factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onBack()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.card_details_title),
            onBack = onBack
        )

        val card = state.card
        when {
            state.isLoading -> LoadingState()

            card == null -> EmptyState(
                icon = Icons.Filled.CreditCard,
                title = stringResource(R.string.card_details_not_found)
            )

            else -> CardDetailContent(
                card = card,
                onToggleBlocked = viewModel::setBlocked,
                onMakeDefault = viewModel::makeDefault,
                onDeleteClick = { showDeleteDialog = true }
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = stringResource(R.string.card_details_delete_confirm_title)) },
            text = { Text(text = stringResource(R.string.card_details_delete_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    }
                ) {
                    Text(text = stringResource(R.string.card_details_delete), color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = stringResource(R.string.common_cancel))
                }
            },
            containerColor = SurfaceDark
        )
    }
}

@Composable
private fun CardDetailContent(
    card: Card,
    onToggleBlocked: (Boolean) -> Unit,
    onMakeDefault: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var blockRequested by rememberSaveable(card.isBlocked) { mutableStateOf(card.isBlocked) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BankCardView(card = card, selected = card.isDefault)

        if (card.isBlocked) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ErrorRed.copy(alpha = 0.12f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = ErrorRed
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.card_details_blocked_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ErrorRed
                )
            }
        }

        if (card.isDefault) {
            Text(
                text = stringResource(R.string.card_details_default),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
            SecondaryButton(
                text = stringResource(R.string.card_details_make_default),
                onClick = onMakeDefault
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.card_details_block_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = blockRequested,
                    onCheckedChange = { blockRequested = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ErrorRed,
                        uncheckedThumbColor = TextSecondary,
                        uncheckedTrackColor = SurfaceElevated,
                        uncheckedBorderColor = SurfaceElevated
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.card_details_block_description),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        DangerButton(
            text = stringResource(
                if (blockRequested) R.string.card_details_block_button
                else R.string.card_details_unblock_button
            ),
            onClick = { onToggleBlocked(blockRequested) },
            enabled = blockRequested != card.isBlocked,
            containerColor = if (blockRequested) ErrorRed else SuccessGreen
        )

        TextButton(
            onClick = onDeleteClick,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = stringResource(R.string.card_details_delete),
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorRed
            )
        }
    }
}
