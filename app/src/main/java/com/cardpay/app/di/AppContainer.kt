package com.cardpay.app.di

import android.content.Context
import com.cardpay.app.BuildConfig
import com.cardpay.app.data.crypto.CardCrypto
import com.cardpay.app.data.crypto.KeystoreCardCrypto
import com.cardpay.app.data.demo.DemoSeeder
import com.cardpay.app.data.local.AppDatabase
import com.cardpay.app.data.pdf.ReceiptExporter
import com.cardpay.app.data.remote.DemoPaymentGateway
import com.cardpay.app.data.remote.NetworkModule
import com.cardpay.app.data.repository.CardRepositoryImpl
import com.cardpay.app.data.repository.PaymentRepositoryImpl
import com.cardpay.app.data.repository.SettingsRepositoryImpl
import com.cardpay.app.data.repository.TransactionRepositoryImpl
import com.cardpay.app.domain.gateway.PaymentGateway
import com.cardpay.app.domain.repository.CardRepository
import com.cardpay.app.domain.repository.PaymentRepository
import com.cardpay.app.domain.repository.SettingsRepository
import com.cardpay.app.domain.repository.TransactionRepository
import com.cardpay.app.domain.validation.CardValidator
import com.cardpay.app.services.NotificationHelper
import com.cardpay.app.widget.QuickPayWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Контейнер зависимостей (ручной DI).
 *
 * Все зависимости создаются лениво и живут в течение всего процесса приложения.
 */
class AppContainer(private val context: Context) {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(context) }

    val cardCrypto: CardCrypto by lazy { KeystoreCardCrypto() }

    val cardValidator: CardValidator by lazy { CardValidator() }

    private val networkModule by lazy { NetworkModule() }

    /** В демо-режиме платежи имитируются локально, иначе используется REST API. */
    val paymentGateway: PaymentGateway by lazy {
        if (BuildConfig.DEMO_MODE) DemoPaymentGateway() else networkModule.paymentGateway
    }

    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl(context) }

    val notificationHelper: NotificationHelper by lazy { NotificationHelper(context) }

    val cardRepository: CardRepository by lazy {
        CardRepositoryImpl(
            cardDao = database.cardDao(),
            crypto = cardCrypto,
            gateway = paymentGateway,
            onCardsChanged = { QuickPayWidget.requestUpdate(context) }
        )
    }

    val transactionRepository: TransactionRepository by lazy {
        TransactionRepositoryImpl(database.transactionDao())
    }

    val paymentRepository: PaymentRepository by lazy {
        PaymentRepositoryImpl(
            gateway = paymentGateway,
            cardRepository = cardRepository,
            transactionRepository = transactionRepository,
            settingsRepository = settingsRepository,
            notificationHelper = notificationHelper
        )
    }

    val receiptExporter: ReceiptExporter by lazy { ReceiptExporter(context) }

    private val demoSeeder: DemoSeeder by lazy {
        DemoSeeder(
            cardDao = database.cardDao(),
            transactionDao = database.transactionDao(),
            crypto = cardCrypto,
            settingsRepository = settingsRepository
        )
    }

    /** Заполняет базу демо-данными при первом запуске. */
    fun launchDemoSeed() {
        applicationScope.launch { demoSeeder.seedIfNeeded() }
    }
}
