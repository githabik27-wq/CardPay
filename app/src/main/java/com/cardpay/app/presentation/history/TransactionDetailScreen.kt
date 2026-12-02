package com.cardpay.app.presentation.history

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.core.util.DateFormatter
import com.cardpay.app.core.util.MoneyFormatter
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionStatus
import com.cardpay.app.presentation.components.AppTopBar
import com.cardpay.app.presentation.components.EmptyState
import com.cardpay.app.presentation.components.LoadingState
import com.cardpay.app.presentation.components.PrimaryButton
import com.cardpay.app.presentation.theme.ErrorRed
import com.cardpay.app.presentation.theme.SuccessGreen
import com.cardpay.app.presentation.theme.SurfaceDark
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary
import com.cardpay.app.presentation.util.titleRes
import java.io.File

/** Экран деталей операции с выгрузкой чека в PDF. */
@Composable
fun TransactionDetailScreen(
    factory: ViewModelProvider.Factory,
    onBack: () -> Unit,
    viewModel: TransactionDetailViewModel = viewModel(factory = factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val receiptReadyText = stringResource(R.string.transaction_receipt_ready)
    val receiptFailedText = stringResource(R.string.transaction_receipt_failed)

    LaunchedEffect(state.receiptFile) {
        val file = state.receiptFile ?: return@LaunchedEffect
        shareReceipt(context, file)
        snackbarHostState.showSnackbar(receiptReadyText)
        viewModel.onReceiptHandled()
    }

    LaunchedEffect(state.exportFailed) {
        if (state.exportFailed) {
            snackbarHostState.showSnackbar(receiptFailedText)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            AppTopBar(
                title = stringResource(R.string.transaction_title),
                onBack = onBack
            )

            val transaction = state.transaction
            when {
                state.isLoading -> LoadingState()

                transaction == null -> EmptyState(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = stringResource(R.string.transaction_not_found)
                )

                else -> TransactionDetailContent(
                    transaction = transaction,
                    isExporting = state.isExporting,
                    onDownloadReceipt = viewModel::downloadReceipt
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

@Composable
private fun TransactionDetailContent(
    transaction: Transaction,
    isExporting: Boolean,
    onDownloadReceipt: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "-${MoneyFormatter.format(transaction.amountMinor, transaction.currency)}",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(transaction.status.titleRes()),
                style = MaterialTheme.typography.titleMedium,
                color = statusColor(transaction.status)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailRow(
                label = stringResource(R.string.transaction_merchant),
                value = transaction.merchantName
            )
            DetailRow(
                label = stringResource(R.string.transaction_card),
                value = "${stringResource(transaction.cardBrand.titleRes())} •••• ${transaction.cardLast4}"
            )
            DetailRow(
                label = stringResource(R.string.transaction_date),
                value = DateFormatter.formatDateTime(transaction.timestamp)
            )
            DetailRow(
                label = stringResource(R.string.transaction_id),
                value = transaction.id
            )
            transaction.authCode?.let { code ->
                DetailRow(
                    label = stringResource(R.string.transaction_auth_code),
                    value = code
                )
            }
            transaction.description?.let { description ->
                DetailRow(
                    label = stringResource(R.string.transaction_description),
                    value = description
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        PrimaryButton(
            text = stringResource(R.string.transaction_download_receipt),
            onClick = onDownloadReceipt,
            loading = isExporting
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1.4f)
        )
    }
}

private fun statusColor(status: TransactionStatus): Color = when (status) {
    TransactionStatus.SUCCESS -> SuccessGreen
    TransactionStatus.FAILED -> ErrorRed
    TransactionStatus.PENDING, TransactionStatus.REFUNDED -> TextSecondary
}

/** Открывает системное меню «Поделиться» с PDF-чеком. */
private fun shareReceipt(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = PDF_MIME_TYPE
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.transaction_share_receipt))
    )
}

private const val PDF_MIME_TYPE = "application/pdf"
