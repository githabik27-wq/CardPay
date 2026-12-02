package com.cardpay.app.presentation.navigation

import android.net.Uri

/**
 * Маршруты навигации.
 */
object Routes {

    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val ADD_CARD = "add_card"

    const val PAYMENT = "payment?cardId={cardId}"
    const val CARD_DETAIL = "card/{cardId}"
    const val TRANSACTION_DETAIL = "transaction/{transactionId}"

    const val ARG_CARD_ID = "cardId"
    const val ARG_TRANSACTION_ID = "transactionId"

    /** Карта не выбрана: будет использована основная. */
    const val NO_CARD_ID = -1L

    val bottomBarRoutes = listOf(HOME, HISTORY, SETTINGS)

    fun payment(cardId: Long = NO_CARD_ID): String = "payment?$ARG_CARD_ID=$cardId"

    fun cardDetail(cardId: Long): String = "card/$cardId"

    fun transactionDetail(transactionId: String): String =
        "transaction/${Uri.encode(transactionId)}"
}
