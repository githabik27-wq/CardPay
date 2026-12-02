package com.cardpay.app.domain.usecase.receipt

import com.cardpay.app.data.pdf.ReceiptExporter
import com.cardpay.app.domain.model.Transaction
import java.io.File

/** Формирует PDF-чек по операции. */
class ExportReceiptUseCase(private val receiptExporter: ReceiptExporter) {
    suspend operator fun invoke(transaction: Transaction): Result<File> =
        runCatching { receiptExporter.export(transaction) }
}
