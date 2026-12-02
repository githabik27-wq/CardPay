package com.cardpay.app.data.crypto

/** Зашифрованные данные: шифротекст и вектор инициализации в Base64. */
data class EncryptedData(
    val cipherText: String,
    val iv: String
)

/**
 * Шифрование чувствительных данных карты.
 *
 * Боевая реализация — [KeystoreCardCrypto] (AES-256-GCM, ключ в Android Keystore).
 */
interface CardCrypto {
    fun encrypt(plainText: String): EncryptedData
    fun decrypt(data: EncryptedData): String
}
