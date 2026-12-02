package com.cardpay.app.domain.model

/** Пользовательские настройки приложения. */
data class AppSettings(
    val onboardingCompleted: Boolean = false,
    val biometricEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true
)
