package com.cardpay.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.cardpay.app.CardPayApp
import com.cardpay.app.R
import com.cardpay.app.data.local.entity.CardEntity
import com.cardpay.app.presentation.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Виджет быстрой оплаты: показывает основную карту и открывает экран оплаты.
 */
class QuickPayWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                val defaultCard = runCatching {
                    (context.applicationContext as CardPayApp)
                        .container.database.cardDao()
                        .getDefault()
                }.getOrNull()
                appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id, defaultCard) }
            } finally {
                pendingResult.finish()
                scope.cancel()
            }
        }
    }

    companion object {

        /** Запрашивает обновление всех экземпляров виджета (после изменения списка карт). */
        fun requestUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, QuickPayWidget::class.java))
            if (ids.isEmpty()) return

            val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                component = ComponentName(context, QuickPayWidget::class.java)
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            }
            context.sendBroadcast(intent)
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            card: CardEntity?
        ) {
            val intent = Intent(context, MainActivity::class.java).apply {
                action = MainActivity.ACTION_QUICK_PAY
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_quick_pay).apply {
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                setTextViewText(
                    R.id.widget_card,
                    card?.let { "${it.bankName ?: it.brand} •••• ${it.last4}" }
                        ?: context.getString(R.string.widget_no_card)
                )
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
