package com.cardpay.app.core.util

import kotlinx.coroutines.CancellationException

/**
 * Аналог [runCatching], который не подавляет [CancellationException]:
 * отмена корутины не должна превращаться в «ошибку бизнес-логики».
 */
suspend inline fun <T> suspendRunCatching(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (throwable: Throwable) {
    Result.failure(throwable)
}
