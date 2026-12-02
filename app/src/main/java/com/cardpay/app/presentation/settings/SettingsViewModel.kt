package com.cardpay.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Состояние экрана настроек. */
data class SettingsUiState(
    val biometricEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true
)

/** ViewModel настроек: биометрия, уведомления, выход. */
class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update {
                    it.copy(
                        biometricEnabled = settings.biometricEnabled,
                        notificationsEnabled = settings.notificationsEnabled
                    )
                }
            }
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setBiometricEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setNotificationsEnabled(enabled) }
    }

    /** Сбрасывает флаг прохождения онбординга — приложение вернётся к экрану приветствия. */
    fun logout() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted(false) }
    }
}
