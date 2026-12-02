package com.cardpay.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cardpay.app.di.AppContainer
import com.cardpay.app.domain.usecase.card.AddCardUseCase
import com.cardpay.app.domain.usecase.card.DeleteCardUseCase
import com.cardpay.app.domain.usecase.card.ObserveCardUseCase
import com.cardpay.app.domain.usecase.card.ObserveCardsUseCase
import com.cardpay.app.domain.usecase.card.SetCardBlockedUseCase
import com.cardpay.app.domain.usecase.card.SetDefaultCardUseCase
import com.cardpay.app.domain.usecase.history.GetTransactionUseCase
import com.cardpay.app.domain.usecase.history.ObserveHistoryUseCase
import com.cardpay.app.domain.usecase.payment.PayUseCase
import com.cardpay.app.domain.usecase.receipt.ExportReceiptUseCase
import com.cardpay.app.presentation.cards.AddCardViewModel
import com.cardpay.app.presentation.cards.CardDetailViewModel
import com.cardpay.app.presentation.cards.CardListViewModel
import com.cardpay.app.presentation.history.HistoryViewModel
import com.cardpay.app.presentation.history.TransactionDetailViewModel
import com.cardpay.app.presentation.onboarding.OnboardingViewModel
import com.cardpay.app.presentation.payment.PaymentViewModel
import com.cardpay.app.presentation.settings.SettingsViewModel

/**
 * Фабрика ViewModel: собирает их из зависимостей [AppContainer].
 *
 * Аргументы экрана ([cardId], [transactionId]) передаются явно, без SavedStateHandle.
 */
class CardPayViewModelFactory(
    private val container: AppContainer,
    private val cardId: Long = -1L,
    private val transactionId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(MainViewModel::class.java) ->
                MainViewModel(container.settingsRepository)

            modelClass.isAssignableFrom(OnboardingViewModel::class.java) ->
                OnboardingViewModel(container.settingsRepository)

            modelClass.isAssignableFrom(CardListViewModel::class.java) ->
                CardListViewModel(observeCards = ObserveCardsUseCase(container.cardRepository))

            modelClass.isAssignableFrom(AddCardViewModel::class.java) ->
                AddCardViewModel(
                    addCard = AddCardUseCase(container.cardRepository, container.cardValidator),
                    validator = container.cardValidator
                )

            modelClass.isAssignableFrom(CardDetailViewModel::class.java) ->
                CardDetailViewModel(
                    cardId = cardId,
                    observeCardUseCase = ObserveCardUseCase(container.cardRepository),
                    setBlockedUseCase = SetCardBlockedUseCase(container.cardRepository),
                    deleteCardUseCase = DeleteCardUseCase(container.cardRepository),
                    setDefaultUseCase = SetDefaultCardUseCase(container.cardRepository)
                )

            modelClass.isAssignableFrom(PaymentViewModel::class.java) ->
                PaymentViewModel(
                    cardId = cardId,
                    observeCards = ObserveCardsUseCase(container.cardRepository),
                    pay = PayUseCase(container.paymentRepository),
                    settingsRepository = container.settingsRepository
                )

            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(ObserveHistoryUseCase(container.transactionRepository))

            modelClass.isAssignableFrom(TransactionDetailViewModel::class.java) ->
                TransactionDetailViewModel(
                    transactionId = transactionId.orEmpty(),
                    getTransaction = GetTransactionUseCase(container.transactionRepository),
                    exportReceipt = ExportReceiptUseCase(container.receiptExporter)
                )

            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(container.settingsRepository)

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        return viewModel as T
    }
}
