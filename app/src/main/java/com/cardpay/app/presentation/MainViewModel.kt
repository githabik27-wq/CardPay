package com.cardpay.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Состояние корневого экрана: онбординг, блокировка биометрией. */
data class MainUiState(
    val isLoading: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val biometricEnabled: Boolean = false,
    val isUnlocked: Boolean = false
)

/**
 * ViewModel приложения: читает настройки и управляет блокировкой.
 *
 * Состояние блокировки хранится в ViewModel, поэтому переживает поворот экрана,
 * но сбрасывается после перезапуска процесса — приложение снова попросит биометрию.
 */
class MainViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        onboardingCompleted = settings.onboardingCompleted,
                        biometricEnabled = settings.biometricEnabled,
                        isUnlocked = if (settings.biometricEnabled) state.isUnlocked else true
                    )
                }
            }
        }
    }

    fun onUnlocked() {
        _uiState.update { it.copy(isUnlocked = true) }
    }
}
