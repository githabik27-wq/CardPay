package com.cardpay.app

import android.app.Application
import com.cardpay.app.di.AppContainer
import com.cardpay.app.services.NotificationHelper

/** Точка входа приложения: создаёт контейнер зависимостей и канал уведомлений. */
class CardPayApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
        container.launchDemoSeed()
    }
}
