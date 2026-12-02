package com.cardpay.app.services

import android.util.Log
import com.cardpay.app.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Push-уведомления (Firebase Cloud Messaging).
 *
 * Сервис работает, только если проект подключён к Firebase (google-services.json).
 * В демо-режиме уведомления об операциях отправляются локально через [NotificationHelper].
 */
class CardPayMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Токен не логируем: он позволяет отправлять push-уведомления на устройство.
        // TODO: передать токен на бэкенд для подписки на уведомления об операциях.
        Log.d(TAG, "FCM token updated")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body
            ?: message.data["body"]
            ?: return
        NotificationHelper(this).showPush(
            title = title,
            body = body,
            transactionId = message.data["transactionId"]
        )
    }

    private companion object {
        const val TAG = "CardPayFcm"
    }
}
