package com.cardpay.app.presentation.biometric

import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cardpay.app.R
import com.cardpay.app.presentation.components.PrimaryButton
import com.cardpay.app.presentation.theme.ErrorRed
import com.cardpay.app.presentation.theme.Midnight
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary

/** Экран блокировки: запрашивает биометрию при входе в приложение. */
@Composable
fun BiometricLockScreen(onUnlocked: () -> Unit) {
    val title = stringResource(R.string.biometric_lock_title)
    val subtitle = stringResource(R.string.biometric_lock_subtitle)
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val authenticate = rememberBiometricAuthenticator(
        onSuccess = onUnlocked,
        onError = { code, message ->
            val isCancellation = code == BiometricPrompt.ERROR_USER_CANCELED ||
                code == BiometricPrompt.ERROR_NEGATIVE_BUTTON ||
                code == BiometricPrompt.ERROR_CANCELED
            if (!isCancellation) {
                errorMessage = message.toString()
            }
        }
    )

    LaunchedEffect(Unit) {
        authenticate(buildPromptInfo(title, subtitle))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Fingerprint,
            contentDescription = null,
            tint = PrimaryBlue,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        errorMessage?.let { message ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ErrorRed,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        PrimaryButton(
            text = stringResource(R.string.biometric_unlock),
            onClick = {
                errorMessage = null
                authenticate(buildPromptInfo(title, subtitle))
            }
        )
    }
}
