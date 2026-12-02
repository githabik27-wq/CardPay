package com.cardpay.app.presentation.biometric

import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Биометрическая аутентификация (отпечаток, Face ID, PIN/графический ключ устройства).
 */

/** Доступна ли биометрия или защита экрана устройства. */
fun isBiometricAvailable(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_WEAK or
            BiometricManager.Authenticators.DEVICE_CREDENTIAL
    ) == BiometricManager.BIOMETRIC_SUCCESS

/** Параметры системного диалога. На API < 30 используется устаревший API. */
fun buildPromptInfo(title: String, subtitle: String): BiometricPrompt.PromptInfo {
    val builder = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setSubtitle(subtitle)
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        builder.setAllowedAuthenticators(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        ).build()
    } else {
        @Suppress("DEPRECATION")
        builder.setDeviceCredentialAllowed(true).build()
    }
}

/**
 * Запоминает [BiometricPrompt] и возвращает функцию для запуска диалога.
 *
 * Колбэки оборачиваются в [rememberUpdatedState], поэтому всегда вызываются
 * актуальные лямбды, даже если composable перерисован.
 */
@Composable
fun rememberBiometricAuthenticator(
    onSuccess: () -> Unit,
    onError: (Int, CharSequence) -> Unit = { _, _ -> },
    onFailed: () -> Unit = {}
): (BiometricPrompt.PromptInfo) -> Unit {
    val activity = LocalContext.current as FragmentActivity
    val executor = remember(activity) { ContextCompat.getMainExecutor(activity) }

    val currentOnSuccess by rememberUpdatedState(onSuccess)
    val currentOnError by rememberUpdatedState(onError)
    val currentOnFailed by rememberUpdatedState(onFailed)

    val prompt = remember(activity) {
        BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    currentOnSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    currentOnError(errorCode, errString)
                }

                override fun onAuthenticationFailed() {
                    currentOnFailed()
                }
            }
        )
    }

    return remember(prompt) {
        { info: BiometricPrompt.PromptInfo -> prompt.authenticate(info) }
    }
}
