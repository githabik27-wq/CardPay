package com.cardpay.app.domain.repository

import com.cardpay.app.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

/** Репозиторий пользовательских настроек. */
interface SettingsRepository {

    val settings: Flow<AppSettings>

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun setBiometricEnabled(enabled: Boolean)

    suspend fun setNotificationsEnabled(enabled: Boolean)

    /** Демо-данные создаются один раз при первом запуске. */
    suspend fun isDemoSeeded(): Boolean

    suspend fun setDemoSeeded(seeded: Boolean)
}
