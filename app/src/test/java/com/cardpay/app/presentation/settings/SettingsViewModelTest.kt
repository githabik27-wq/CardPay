package com.cardpay.app.presentation.settings

import com.cardpay.app.testing.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Unit-тесты ViewModel настроек. */
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `biometric and notification toggles are saved`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)

        viewModel.setBiometricEnabled(true)
        viewModel.setNotificationsEnabled(false)

        val state = viewModel.uiState.first {
            it.biometricEnabled && !it.notificationsEnabled
        }

        assertTrue(state.biometricEnabled)
        assertFalse(state.notificationsEnabled)
    }

    @Test
    fun `logout resets onboarding`() = runTest {
        val repository = FakeSettingsRepository()
        repository.setOnboardingCompleted(true)
        val viewModel = SettingsViewModel(repository)

        viewModel.logout()
        advanceUntilIdle()

        val settings = repository.settings.first()
        assertFalse(settings.onboardingCompleted)
    }
}
