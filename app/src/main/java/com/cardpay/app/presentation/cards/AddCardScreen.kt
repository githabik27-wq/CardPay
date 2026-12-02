package com.cardpay.app.presentation.cards

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.validation.CardValidator
import com.cardpay.app.presentation.components.AppTextField
import com.cardpay.app.presentation.components.AppTopBar
import com.cardpay.app.presentation.components.BankCardView
import com.cardpay.app.presentation.components.PrimaryButton
import com.cardpay.app.presentation.components.SuccessBadge
import com.cardpay.app.presentation.components.defaultColorIndex
import com.cardpay.app.presentation.theme.ErrorRed
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.SurfaceElevated
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary
import com.cardpay.app.presentation.util.messageRes

/**
 * Экран добавления карты: форма → проверка → успех.
 */
@Composable
fun AddCardScreen(
    factory: ViewModelProvider.Factory,
    onBack: () -> Unit,
    onCardAdded: () -> Unit,
    viewModel: AddCardViewModel = viewModel(factory = factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showScanner by rememberSaveable { mutableStateOf(false) }

    if (showScanner) {
        CardScannerScreen(
            onBack = { showScanner = false },
            onCardNumber = { number ->
                viewModel.onScanResult(number)
                showScanner = false
            }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(
                when (state.stage) {
                    AddCardStage.FORM -> R.string.add_card_title
                    AddCardStage.VERIFYING -> R.string.add_card_verifying
                    AddCardStage.SUCCESS -> R.string.add_card_success_title
                }
            ),
            onBack = onBack
        )

        Crossfade(targetState = state.stage, label = "add_card_stage") { stage ->
            when (stage) {
                AddCardStage.FORM -> AddCardForm(
                    state = state,
                    viewModel = viewModel,
                    onScanClick = { showScanner = true }
                )

                AddCardStage.VERIFYING -> VerifyingContent(state = state)

                AddCardStage.SUCCESS -> CardAddedContent(onDone = onCardAdded)
            }
        }
    }
}

@Composable
private fun AddCardForm(
    state: AddCardUiState,
    viewModel: AddCardViewModel,
    onScanClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CardPreview(state = state)

        AppTextField(
            value = CardValidator.formatNumber(state.number),
            onValueChange = viewModel::onNumberChange,
            label = stringResource(R.string.add_card_number),
            placeholder = "0000 0000 0000 0000",
            error = state.numberError?.let { stringResource(it.messageRes()) },
            keyboardType = KeyboardType.Number,
            trailingIcon = {
                IconButton(onClick = onScanClick) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = stringResource(R.string.add_card_scan),
                        tint = PrimaryBlue
                    )
                }
            }
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppTextField(
                value = formatExpiry(state.expiry),
                onValueChange = viewModel::onExpiryChange,
                label = stringResource(R.string.add_card_expiry),
                placeholder = stringResource(R.string.add_card_expiry_hint),
                error = state.expiryError?.let { stringResource(it.messageRes()) },
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            AppTextField(
                value = state.cvv,
                onValueChange = viewModel::onCvvChange,
                label = stringResource(R.string.add_card_cvv),
                placeholder = "•••",
                error = state.cvvError?.let { stringResource(it.messageRes()) },
                keyboardType = KeyboardType.NumberPassword,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.weight(1f)
            )
        }

        AppTextField(
            value = state.holderName,
            onValueChange = viewModel::onHolderChange,
            label = stringResource(R.string.add_card_holder),
            placeholder = "IVAN IVANOV",
            error = state.holderError?.let { stringResource(it.messageRes()) }
        )

        Text(
            text = stringResource(R.string.add_card_cvv_hint),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )

        state.submitError?.let { error ->
            Text(
                text = stringResource(error.messageRes()),
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorRed
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        PrimaryButton(
            text = stringResource(R.string.add_card_submit),
            onClick = viewModel::submit,
            enabled = state.isFormValid
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun VerifyingContent(state: AddCardUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CardPreview(state = state)
        Spacer(modifier = Modifier.height(32.dp))
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = PrimaryBlue,
            trackColor = SurfaceElevated
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.add_card_verifying),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.add_card_verifying_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun CardAddedContent(onDone: () -> Unit) {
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
            text = stringResource(R.string.add_card_success_title),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.add_card_success_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(40.dp))
        PrimaryButton(
            text = stringResource(R.string.add_card_done),
            onClick = onDone
        )
    }
}

/** Живое превью карты по мере ввода данных. */
@Composable
private fun CardPreview(state: AddCardUiState) {
    val placeholderNumber = PLACEHOLDER_NUMBER
    val previewCard = Card(
        id = 0L,
        brand = state.brand,
        last4 = state.number.takeLast(4),
        maskedNumber = placeholderNumber,
        expiryMonth = 0,
        expiryYear = 0,
        holderName = state.holderName.ifBlank { "CARDHOLDER" },
        bankName = null,
        colorIndex = defaultColorIndex(state.brand),
        isBlocked = false,
        isDefault = false,
        createdAt = 0L
    )
    BankCardView(
        card = previewCard,
        numberText = if (state.number.isEmpty()) placeholderNumber else CardValidator.formatNumber(state.number),
        holderText = state.holderName.ifBlank { "CARDHOLDER" },
        expiryText = if (state.expiry.length == AddCardUiState.EXPIRY_LENGTH) {
            formatExpiry(state.expiry)
        } else {
            stringResource(R.string.add_card_expiry_hint)
        }
    )
}

private fun formatExpiry(digits: String): String =
    if (digits.length <= 2) digits else "${digits.take(2)}/${digits.drop(2)}"

private const val PLACEHOLDER_NUMBER = "•••• •••• •••• ••••"
