package com.cardpay.app.data.local

import com.cardpay.app.data.local.entity.CardEntity
import com.cardpay.app.data.local.entity.TransactionEntity
import com.cardpay.app.domain.model.Card
import com.cardpay.app.domain.model.CardBrand
import com.cardpay.app.domain.model.Transaction
import com.cardpay.app.domain.model.TransactionCategory
import com.cardpay.app.domain.model.TransactionStatus

/** Преобразование сущностей Room в доменные модели. */

fun CardEntity.toDomain(): Card = Card(
    id = id,
    brand = runCatching { CardBrand.valueOf(brand) }.getOrDefault(CardBrand.UNKNOWN),
    last4 = last4,
    maskedNumber = maskedNumber,
    expiryMonth = expiryMonth,
    expiryYear = expiryYear,
    holderName = holderName,
    bankName = bankName,
    colorIndex = colorIndex,
    isBlocked = isBlocked,
    isDefault = isDefault,
    createdAt = createdAt
)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    cardId = cardId,
    cardLast4 = cardLast4,
    cardBrand = runCatching { CardBrand.valueOf(cardBrand) }.getOrDefault(CardBrand.UNKNOWN),
    merchantName = merchantName,
    category = runCatching { TransactionCategory.valueOf(category) }
        .getOrDefault(TransactionCategory.OTHER),
    amountMinor = amountMinor,
    currency = currency,
    status = runCatching { TransactionStatus.valueOf(status) }
        .getOrDefault(TransactionStatus.PENDING),
    timestamp = timestamp,
    description = description,
    authCode = authCode
)

fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    cardId = cardId,
    cardLast4 = cardLast4,
    cardBrand = cardBrand.name,
    merchantName = merchantName,
    category = category.name,
    amountMinor = amountMinor,
    currency = currency,
    status = status.name,
    timestamp = timestamp,
    description = description,
    authCode = authCode
)
