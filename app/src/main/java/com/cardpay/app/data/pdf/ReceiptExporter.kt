package com.cardpay.app.data.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.cardpay.app.R
import com.cardpay.app.core.util.DateFormatter
import com.cardpay.app.core.util.MoneyFormatter
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Формирует PDF-чек по операции (стандартный `android.graphics.pdf.PdfDocument`,
 * без сторонних библиотек). Файл сохраняется в `cache/receipts` и раздаётся
 * через FileProvider.
 */
class ReceiptExporter(private val context: Context) {

    suspend fun export(transaction: Transaction): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, RECEIPTS_DIR).apply { mkdirs() }
        val file = File(directory, "receipt_${transaction.id}.pdf")

        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawReceipt(page.canvas, transaction)
            document.finishPage(page)
            FileOutputStream(file).use { output -> document.writeTo(output) }
        } finally {
            document.close()
        }
        file
    }

    private fun drawReceipt(canvas: Canvas, transaction: Transaction) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 14f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 14f
            textAlign = Paint.Align.RIGHT
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }

        val centerX = PAGE_WIDTH / 2f
        val left = MARGIN
        val right = PAGE_WIDTH - MARGIN
        var y = 100f

        canvas.drawText(context.getString(R.string.receipt_title), centerX, y, titlePaint)
        y += 18f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 44f

        fun row(label: String, value: String) {
            canvas.drawText(label, left, y, labelPaint)
            canvas.drawText(value, right, y, valuePaint)
            y += 34f
        }

        row(context.getString(R.string.receipt_merchant), transaction.merchantName)
        row(
            context.getString(R.string.receipt_amount),
            MoneyFormatter.format(transaction.amountMinor, transaction.currency)
        )
        row(context.getString(R.string.receipt_status), statusText(transaction.status))
        row(context.getString(R.string.receipt_date), DateFormatter.formatDateTime(transaction.timestamp))
        row(
            context.getString(R.string.receipt_card),
            "${transaction.cardBrand.name} •••• ${transaction.cardLast4}"
        )
        row(context.getString(R.string.receipt_id), transaction.id)
        transaction.authCode?.let { code ->
            row(context.getString(R.string.receipt_auth_code), code)
        }

        canvas.drawLine(left, y, right, y, linePaint)
        canvas.drawText(
            context.getString(R.string.receipt_footer),
            centerX,
            PAGE_HEIGHT - MARGIN,
            footerPaint
        )
    }

    private fun statusText(status: TransactionStatus): String = context.getString(
        when (status) {
            TransactionStatus.SUCCESS -> R.string.transaction_status_success
            TransactionStatus.PENDING -> R.string.transaction_status_pending
            TransactionStatus.FAILED -> R.string.transaction_status_failed
            TransactionStatus.REFUNDED -> R.string.transaction_status_refunded
        }
    )

    private companion object {
        const val RECEIPTS_DIR = "receipts"
        const val PAGE_WIDTH = 595 // A4, 72 dpi
        const val PAGE_HEIGHT = 842
        const val MARGIN = 60f
    }
}
