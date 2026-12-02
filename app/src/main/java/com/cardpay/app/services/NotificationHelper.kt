package com.cardpay.app.services

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.cardpay.app.R
import com.cardpay.app.core.util.MoneyFormatter
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.presentation.MainActivity

/** Локальные уведомления об операциях. */
class NotificationHelper(private val context: Context) {

    /** Уведомление об успешной оплате. */
    fun showPaymentSuccess(transaction: Transaction) {
        show(
            id = transaction.id.hashCode(),
            title = context.getString(R.string.notification_payment_success),
            text = context.getString(
                R.string.notification_payment_text,
                transaction.merchantName,
                MoneyFormatter.format(transaction.amountMinor, transaction.currency)
            ),
            transactionId = transaction.id
        )
    }

    /** Уведомление из push-сообщения. */
    fun showPush(title: String, body: String, transactionId: String?) {
        show(
            id = (transactionId ?: body).hashCode(),
            title = title,
            text = body,
            transactionId = transactionId
        )
    }

    private fun show(id: Int, title: String, text: String, transactionId: String?) {
        if (!canPostNotifications()) return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            transactionId?.let { putExtra(MainActivity.EXTRA_TRANSACTION_ID, it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
    }

    private fun canPostNotifications(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

    companion object {
        const val CHANNEL_ID = "cardpay_transactions"

        /** Канал уведомлений создаётся при запуске приложения. */
        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_transactions),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
                context.getSystemService(NotificationManager::class.java)
                    .createNotificationChannel(channel)
            }
        }
    }
}
