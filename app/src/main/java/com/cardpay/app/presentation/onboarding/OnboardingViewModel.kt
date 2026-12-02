package com.cardpay.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cardpay.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel онбординга: сохраняет факт прохождения и сигнализирует о завершении. */
class OnboardingViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {

    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    fun completeOnboarding() {
        if (_isCompleted.value) return
        viewModelScope.launch {
            settingsRepository.setOnboardingCompleted(true)
            _isCompleted.value = true
        }
    }
}
