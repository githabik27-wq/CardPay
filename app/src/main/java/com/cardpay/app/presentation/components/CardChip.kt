package com.cardpay.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.presentation.theme.SurfaceElevated
import com.cardpay.app.presentation.theme.TextPrimary
import com.cardpay.app.presentation.util.titleRes

/** Компактная «плашка» карты: платёжная система и последние 4 цифры. */
@Composable
fun CardChip(
    brand: CardBrand,
    last4: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CardThumbnail(
            colorIndex = defaultColorIndex(brand),
            width = 28.dp,
            height = 18.dp
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "${stringResource(brand.titleRes())} •••• $last4",
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary
        )
    }
}
