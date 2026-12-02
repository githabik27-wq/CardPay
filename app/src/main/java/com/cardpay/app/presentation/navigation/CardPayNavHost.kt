package com.cardpay.app.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cardpay.app.R
import com.cardpay.app.di.AppContainer
import com.cardpay.app.presentation.CardPayViewModelFactory
import com.cardpay.app.presentation.cards.AddCardScreen
import com.cardpay.app.presentation.cards.CardDetailScreen
import com.cardpay.app.presentation.cards.CardListScreen
import com.cardpay.app.presentation.history.HistoryScreen
import com.cardpay.app.presentation.history.TransactionDetailScreen
import com.cardpay.app.presentation.onboarding.OnboardingScreen
import com.cardpay.app.presentation.payment.PaymentScreen
import com.cardpay.app.presentation.settings.SettingsScreen
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.SurfaceDark
import com.cardpay.app.presentation.theme.SurfaceElevated
import com.cardpay.app.presentation.theme.TextSecondary

/**
 * Навигационный граф приложения и нижняя панель.
 */
@Composable
fun CardPayNavHost(
    container: AppContainer,
    pendingDestination: MutableState<String?>,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in Routes.bottomBarRoutes

    // Переход по внешнему запросу: виджет, уведомление или deep link.
    LaunchedEffect(pendingDestination.value) {
        val destination = pendingDestination.value ?: return@LaunchedEffect
        pendingDestination.value = null
        navController.navigate(destination) { launchSingleTop = true }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                CardPayBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = navController::navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(DURATION_ENTER)) },
            exitTransition = { fadeOut(animationSpec = tween(DURATION_EXIT)) }
        ) {
            composable(route = Routes.ONBOARDING) {
                OnboardingScreen(
                    factory = remember { CardPayViewModelFactory(container) },
                    onFinished = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = Routes.HOME) {
                CardListScreen(
                    factory = remember { CardPayViewModelFactory(container) },
                    onAddCard = { navController.navigate(Routes.ADD_CARD) },
                    onPay = { cardId -> navController.navigate(Routes.payment(cardId)) },
                    onCardDetails = { cardId -> navController.navigate(Routes.cardDetail(cardId)) }
                )
            }

            composable(route = Routes.HISTORY) {
                HistoryScreen(
                    factory = remember { CardPayViewModelFactory(container) },
                    onTransactionClick = { id -> navController.navigate(Routes.transactionDetail(id)) }
                )
            }

            composable(route = Routes.SETTINGS) {
                SettingsScreen(
                    factory = remember { CardPayViewModelFactory(container) },
                    onCardsClick = { navController.navigateToTab(Routes.HOME) },
                    onLoggedOut = {
                        navController.navigate(Routes.ONBOARDING) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }

            composable(route = Routes.ADD_CARD) {
                AddCardScreen(
                    factory = remember { CardPayViewModelFactory(container) },
                    onBack = { navController.popBackStack() },
                    onCardAdded = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.PAYMENT,
                arguments = listOf(
                    navArgument(Routes.ARG_CARD_ID) {
                        type = NavType.LongType
                        defaultValue = Routes.NO_CARD_ID
                    }
                )
            ) { entry ->
                val cardId = entry.arguments?.getLong(Routes.ARG_CARD_ID) ?: Routes.NO_CARD_ID
                PaymentScreen(
                    factory = remember(cardId) { CardPayViewModelFactory(container, cardId = cardId) },
                    onBack = { navController.popBackStack() },
                    onDone = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onViewReceipt = { id -> navController.navigate(Routes.transactionDetail(id)) },
                    onAddCard = { navController.navigate(Routes.ADD_CARD) }
                )
            }

            composable(
                route = Routes.CARD_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_CARD_ID) { type = NavType.LongType }
                )
            ) { entry ->
                val cardId = entry.arguments?.getLong(Routes.ARG_CARD_ID) ?: Routes.NO_CARD_ID
                CardDetailScreen(
                    factory = remember(cardId) { CardPayViewModelFactory(container, cardId = cardId) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.TRANSACTION_DETAIL,
                arguments = listOf(
                    navArgument(Routes.ARG_TRANSACTION_ID) { type = NavType.StringType }
                )
            ) { entry ->
                val transactionId = entry.arguments?.getString(Routes.ARG_TRANSACTION_ID).orEmpty()
                TransactionDetailScreen(
                    factory = remember(transactionId) {
                        CardPayViewModelFactory(container, transactionId = transactionId)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private data class BottomBarItem(
    val route: String,
    val titleRes: Int,
    val icon: ImageVector
)

@Composable
private fun CardPayBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = remember {
        listOf(
            BottomBarItem(Routes.HOME, R.string.nav_cards, Icons.Filled.CreditCard),
            BottomBarItem(Routes.HISTORY, R.string.history_title, Icons.Filled.History),
            BottomBarItem(Routes.SETTINGS, R.string.settings_title, Icons.Filled.Settings)
        )
    }

    NavigationBar(
        containerColor = SurfaceDark,
        tonalElevation = 0.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { Icon(imageVector = item.icon, contentDescription = null) },
                label = { Text(text = stringResource(item.titleRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryBlue,
                    selectedTextColor = PrimaryBlue,
                    indicatorColor = SurfaceElevated,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

private const val DURATION_ENTER = 220
private const val DURATION_EXIT = 180
