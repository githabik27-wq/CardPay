package com.cardpay.app.presentation.payment

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.core.util.MoneyFormatter
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.PaymentError
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.presentation.biometric.buildPromptInfo
import com.cardpay.app.presentation.biometric.rememberBiometricAuthenticator
import com.cardpay.app.presentation.components.AppTextField
import com.cardpay.app.presentation.components.AppTopBar
import com.cardpay.app.presentation.components.BankCardView
import com.cardpay.app.presentation.components.CardChip
import com.cardpay.app.presentation.components.EmptyState
import com.cardpay.app.presentation.components.LoadingState
import com.cardpay.app.presentation.components.PrimaryButton
import com.cardpay.app.presentation.components.SuccessBadge
import com.cardpay.app.presentation.theme.ErrorRed
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.SuccessGreen
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary
import com.cardpay.app.presentation.util.messageRes

/**
 * Экран оплаты: форма → обработка → успех / ошибка.
 */
@Composable
fun PaymentScreen(
    factory: ViewModelProvider.Factory,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onViewReceipt: (String) -> Unit,
    onAddCard: () -> Unit,
    viewModel: PaymentViewModel = viewModel(factory = factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val merchantName = stringResource(R.string.payment_in_store)
    val amountText = MoneyFormatter.format(state.amountMinor)
    val promptTitle = stringResource(R.string.payment_biometric_title)
    val promptSubtitle = stringResource(R.string.payment_biometric_subtitle, amountText)

    val authenticate = rememberBiometricAuthenticator(
        onSuccess = { viewModel.pay(merchantName) }
    )

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(R.string.payment_title),
            onBack = onBack
        )

        val card = state.card
        when {
            state.isLoading -> LoadingState()

            card == null -> EmptyState(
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

            else -> Crossfade(targetState = state.stage, label = "payment_stage") { stage ->
                when (stage) {
                    PaymentStage.FORM -> PaymentForm(
                        card = card,
                        state = state,
                        amountText = amountText,
                        onAmountChange = viewModel::onAmountChange,
                        onPayClick = {
                            if (state.biometricEnabled) {
                                authenticate(buildPromptInfo(promptTitle, promptSubtitle))
                            } else {
                                viewModel.pay(merchantName)
                            }
                        },
                        onSelectOtherCard = onBack
                    )

                    PaymentStage.PROCESSING -> PaymentProcessing()

                    PaymentStage.SUCCESS -> PaymentSuccess(
                        card = card,
                        transaction = state.transaction,
                        amountText = amountText,
                        onDone = onDone,
                        onViewReceipt = { state.transaction?.id?.let(onViewReceipt) }
                    )

                    PaymentStage.ERROR -> PaymentErrorContent(
                        error = state.error,
                        onRetry = viewModel::retry,
                        onBack = onBack
                    )
                }
            }
        }
    }
}

@Composable
private fun PaymentForm(
    card: Card,
    state: PaymentUiState,
    amountText: String,
    onAmountChange: (String) -> Unit,
    onPayClick: () -> Unit,
    onSelectOtherCard: () -> Unit
) {
    var isEditingAmount by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BankCardView(card = card)
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.payment_in_store),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (isEditingAmount) {
            AppTextField(
                value = MoneyFormatter.formatInput(state.amountDigits),
                onValueChange = onAmountChange,
                label = stringResource(R.string.payment_amount),
                placeholder = stringResource(R.string.payment_amount_placeholder),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Text(
                text = amountText,
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
        }

        TextButton(onClick = { isEditingAmount = !isEditingAmount }) {
            Text(
                text = stringResource(
                    if (isEditingAmount) R.string.common_ok else R.string.payment_change_amount
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryBlue
            )
        }

        state.error?.let { error ->
            Text(
                text = stringResource(error.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorRed
            )
        }
        if (card.isBlocked) {
            Text(
                text = stringResource(R.string.payment_error_blocked),
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorRed
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        PrimaryButton(
            text = stringResource(R.string.payment_submit),
            onClick = onPayClick,
            enabled = !card.isBlocked && state.amountMinor > 0L
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onSelectOtherCard) {
            Text(
                text = stringResource(R.string.payment_select_card),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PaymentProcessing() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(120.dp),
                color = PrimaryBlue,
                strokeWidth = 6.dp
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.payment_processing),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.payment_processing_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun PaymentSuccess(
    card: Card,
    transaction: Transaction?,
    amountText: String,
    onDone: () -> Unit,
    onViewReceipt: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SuccessBadge()
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.payment_success_title),
            style = MaterialTheme.typography.titleLarge,
            color = SuccessGreen
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = amountText,
            style = MaterialTheme.typography.displayLarge,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.payment_success_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))
        CardChip(brand = card.brand, last4 = card.last4)
        Spacer(modifier = Modifier.height(40.dp))
        PrimaryButton(
            text = stringResource(R.string.payment_done),
            onClick = onDone
        )
        if (transaction != null) {
            TextButton(onClick = onViewReceipt) {
                Text(
                    text = stringResource(R.string.payment_view_receipt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryBlue
                )
            }
        }
    }
}

@Composable
private fun PaymentErrorContent(
    error: PaymentError?,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(ErrorRed.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = null,
                tint = ErrorRed,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.payment_error_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(error?.messageRes() ?: R.string.payment_error_unknown),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(40.dp))
        PrimaryButton(
            text = stringResource(R.string.payment_retry),
            onClick = onRetry
        )
        TextButton(onClick = onBack) {
            Text(
                text = stringResource(R.string.payment_select_card),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
