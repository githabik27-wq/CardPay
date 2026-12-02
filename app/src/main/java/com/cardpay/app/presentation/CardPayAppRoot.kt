package com.cardpay.app.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.di.AppContainer
import com.cardpay.app.presentation.biometric.BiometricLockScreen
import com.cardpay.app.presentation.components.SplashScreen
import com.cardpay.app.presentation.navigation.CardPayNavHost
import com.cardpay.app.presentation.navigation.Routes

/**
 * Корневой composable: показывает заставку, экран блокировки или навигацию.
 */
@Composable
fun CardPayAppRoot(
    container: AppContainer,
    pendingDestination: MutableState<String?>
) {
    val factory = remember(container) { CardPayViewModelFactory(container) }
    val mainViewModel: MainViewModel = viewModel(factory = factory)
    val state by mainViewModel.uiState.collectAsStateWithLifecycle()

    // Стартовый экран выбирается один раз, после загрузки настроек.
    val startDestination = remember(state.isLoading) {
        if (state.onboardingCompleted) Routes.HOME else Routes.ONBOARDING
    }

    when {
        state.isLoading -> SplashScreen()

        state.biometricEnabled && !state.isUnlocked ->
            BiometricLockScreen(onUnlocked = mainViewModel::onUnlocked)

        else -> CardPayNavHost(
            container = container,
            pendingDestination = pendingDestination,
            startDestination = startDestination
        )
    }
}
