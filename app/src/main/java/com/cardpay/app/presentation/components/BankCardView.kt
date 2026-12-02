package com.cardpay.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cardpay.app.R
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.presentation.theme.CardBlackEnd
import com.cardpay.app.presentation.theme.CardBlackStart
import com.cardpay.app.presentation.theme.CardGoldEnd
import com.cardpay.app.presentation.theme.CardGoldStart
import com.cardpay.app.presentation.theme.CardGreenEnd
import com.cardpay.app.presentation.theme.CardGreenStart
import com.cardpay.app.presentation.theme.CardPurpleEnd
import com.cardpay.app.presentation.theme.CardPurpleStart
import com.cardpay.app.presentation.theme.CardVisaEnd
import com.cardpay.app.presentation.theme.CardVisaStart
import com.cardpay.app.presentation.theme.MastercardRed
import com.cardpay.app.presentation.theme.MastercardYellow
import com.cardpay.app.presentation.theme.PrimaryBlue
import com.cardpay.app.presentation.util.titleRes

private const val CARD_ASPECT_RATIO = 1.586f
private const val CARD_COLOR_COUNT = 5

/** Градиент карты по индексу цвета. */
fun cardBrush(colorIndex: Int): Brush = when (colorIndex % CARD_COLOR_COUNT) {
    0 -> Brush.linearGradient(listOf(CardVisaStart, CardVisaEnd))
    1 -> Brush.linearGradient(listOf(CardGoldStart, CardGoldEnd))
    2 -> Brush.linearGradient(listOf(CardBlackStart, CardBlackEnd))
    3 -> Brush.linearGradient(listOf(CardGreenStart, CardGreenEnd))
    else -> Brush.linearGradient(listOf(CardPurpleStart, CardPurpleEnd))
}

/** Цвет карты по умолчанию для платёжной системы. */
fun defaultColorIndex(brand: CardBrand): Int = when (brand) {
    CardBrand.VISA -> 0
    CardBrand.MASTERCARD -> 1
    CardBrand.MIR -> 3
    else -> 4
}

/**
 * Полноразмерная карточка банковской карты.
 *
 * [numberText], [holderText] и [expiryText] позволяют показать «живое» превью
 * ещё не сохранённой карты (форма добавления).
 */
@Composable
fun BankCardView(
    card: Card,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    numberText: String = card.maskedNumber,
    holderText: String = card.holderName,
    expiryText: String = card.expiryFormatted
) {
    val shape = RoundedCornerShape(20.dp)
    val borderModifier = if (selected) {
        Modifier.border(2.dp, PrimaryBlue, shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(CARD_ASPECT_RATIO)
            .clip(shape)
            .background(cardBrush(card.colorIndex))
            .then(borderModifier)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.bankName ?: stringResource(card.brand.titleRes()),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    if (card.isBlocked) {
                        Text(
                            text = stringResource(R.string.cards_blocked),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }
                BrandLogo(brand = card.brand)
            }

            Text(
                text = numberText,
                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp),
                color = Color.White,
                maxLines = 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.add_card_holder),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = holderText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        maxLines = 1
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.add_card_expiry),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = expiryText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}

/** Миниатюра карты для списков. */
@Composable
fun CardThumbnail(
    colorIndex: Int,
    modifier: Modifier = Modifier,
    width: androidx.compose.ui.unit.Dp = 56.dp,
    height: androidx.compose.ui.unit.Dp = 36.dp
) {
    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(RoundedCornerShape(8.dp))
            .background(cardBrush(colorIndex))
    )
}

/** Логотип платёжной системы. */
@Composable
private fun BrandLogo(brand: CardBrand) {
    when (brand) {
        CardBrand.MASTERCARD, CardBrand.MAESTRO -> {
            Row {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MastercardRed)
                )
                Box(
                    modifier = Modifier
                        .offset(x = (-8).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MastercardYellow.copy(alpha = 0.85f))
                )
            }
        }

        CardBrand.VISA -> Text(
            text = "VISA",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic
            ),
            color = Color.White
        )

        else -> Text(
            text = stringResource(brand.titleRes()),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}
