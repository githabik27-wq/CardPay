package com.cardpay.app.presentation.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cardpay.app.R
import com.cardpay.app.presentation.components.PrimaryButton
import com.cardpay.app.presentation.components.cardBrush
import com.cardpay.app.presentation.theme.Midnight
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.theme.SuccessGreen
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.theme.TextSecondary
import kotlinx.coroutines.launch

private data class OnboardingPage(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val illustration: Int
)

/** Экран приветствия: три страницы с иллюстрациями и описанием преимуществ. */
@Composable
fun OnboardingScreen(
    factory: ViewModelProvider.Factory,
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = factory)
) {
    val pages = remember {
        listOf(
            OnboardingPage(R.string.onboarding_title_1, R.string.onboarding_subtitle_1, 0),
            OnboardingPage(R.string.onboarding_title_2, R.string.onboarding_subtitle_2, 1),
            OnboardingPage(R.string.onboarding_title_3, R.string.onboarding_subtitle_3, 2)
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == pages.lastIndex

    val isCompleted by viewModel.isCompleted.collectAsStateWithLifecycle()
    LaunchedEffect(isCompleted) {
        if (isCompleted) onFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            if (!isLastPage) {
                TextButton(onClick = viewModel::completeOnboarding) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            OnboardingPageContent(page = pages[page])
        }

        PagerIndicator(
            pageCount = pages.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(24.dp))

        PrimaryButton(
            text = stringResource(
                if (isLastPage) R.string.onboarding_start else R.string.onboarding_next
            ),
            onClick = {
                if (isLastPage) {
                    viewModel.completeOnboarding()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OnboardingIllustration(index = page.illustration)
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = stringResource(page.titleRes),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(page.subtitleRes),
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(pageCount) { index ->
            val isSelected = index == currentPage
            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(if (isSelected) 24.dp else 8.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) PrimaryBlue else TextSecondary.copy(alpha = 0.35f))
            )
        }
    }
}

/** Иллюстрации из простых фигур: карты, значок оплаты и замок. */
@Composable
private fun OnboardingIllustration(index: Int) {
    Box(
        modifier = Modifier.size(width = 280.dp, height = 220.dp),
        contentAlignment = Alignment.Center
    ) {
        when (index) {
            0 -> {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue.copy(alpha = 0.12f))
                )
                MiniCard(brush = cardBrush(0), modifier = Modifier.rotate(-10f))
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-44).dp, y = (-28).dp)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            1 -> {
                MiniCard(
                    brush = cardBrush(3),
                    modifier = Modifier
                        .offset(x = 34.dp, y = 16.dp)
                        .rotate(14f)
                )
                MiniCard(
                    brush = cardBrush(2),
                    modifier = Modifier
                        .offset(x = (-34).dp, y = 16.dp)
                        .rotate(-14f)
                )
                MiniCard(brush = cardBrush(1))
            }

            else -> {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen.copy(alpha = 0.10f))
                )
                MiniCard(brush = cardBrush(4), modifier = Modifier.rotate(-6f))
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-44).dp, y = (-28).dp)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniCard(
    brush: Brush,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .size(width = 220.dp, height = 138.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(brush),
        content = content
    )
}
