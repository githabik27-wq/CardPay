package com.cardpay.app.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.fragment.app.FragmentActivity
import com.cardpay.app.CardPayApp
import com.cardpay.app.presentation.navigation.Routes
import com.cardpay.app.presentation.theme.CardPayTheme

/**
 * Единственная Activity приложения.
 *
 * FragmentActivity нужен для `BiometricPrompt` из androidx.biometric.
 */
class MainActivity : FragmentActivity() {

    /** Маршрут, на который нужно перейти после запуска (виджет, уведомление, deep link). */
    private val pendingDestination: MutableState<String?> = mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingDestination.value = destinationFromIntent(intent)

        val container = (application as CardPayApp).container
        setContent {
            CardPayTheme {
                CardPayAppRoot(
                    container = container,
                    pendingDestination = pendingDestination
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingDestination.value = destinationFromIntent(intent)
    }

    private fun destinationFromIntent(intent: Intent?): String? = when {
        intent == null -> null
        intent.action == ACTION_QUICK_PAY -> Routes.payment()
        intent.hasExtra(EXTRA_TRANSACTION_ID) ->
            intent.getStringExtra(EXTRA_TRANSACTION_ID)?.let(Routes::transactionDetail)

        // Deep link cardpay://pay
        intent.data?.host == DEEP_LINK_HOST -> Routes.payment()
        else -> null
    }

    companion object {
        const val ACTION_QUICK_PAY = "com.cardpay.app.action.QUICK_PAY"
        const val EXTRA_TRANSACTION_ID = "transaction_id"
        private const val DEEP_LINK_HOST = "pay"
    }
}
