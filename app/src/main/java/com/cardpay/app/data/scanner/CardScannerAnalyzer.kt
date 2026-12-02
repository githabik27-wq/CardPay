package com.cardpay.app.data.scanner

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.cardpay.app.domain.validation.CardValidator
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/**
 * Анализатор кадров камеры: распознаёт текст (ML Kit) и ищет номер карты,
 * прошедший проверку Луна. После первого найденного номера анализ прекращается.
 */
class CardScannerAnalyzer(
    private val onCardNumberDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer: TextRecognizer =
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    @Volatile
    private var isProcessing = false

    @Volatile
    private var isDone = false

    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null || isProcessing || isDone) {
            imageProxy.close()
            return
        }
        isProcessing = true

        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        recognizer.process(inputImage)
            .addOnSuccessListener { text ->
                val number = findCardNumber(text.text)
                if (number != null && !isDone) {
                    isDone = true
                    onCardNumberDetected(number)
                }
            }
            .addOnCompleteListener {
                isProcessing = false
                imageProxy.close()
            }
    }

    /** Ищет в распознанном тексте последовательность из 13–19 цифр, прошедшую Луна. */
    private fun findCardNumber(rawText: String): String? {
        val normalized = rawText.replace(NON_DIGIT_OR_SPACE, " ")
        CARD_PATTERNS.forEach { pattern ->
            pattern.findAll(normalized).forEach { match ->
                val digits = match.value.replace(" ", "")
                if (digits.length in 13..19 && CardValidator.isLuhnValid(digits)) {
                    return digits
                }
            }
        }
        return null
    }

    fun close() {
        isDone = true
        recognizer.close()
    }

    private companion object {
        val NON_DIGIT_OR_SPACE = Regex("[^0-9 ]")

        // 16 цифр по 4, 15 цифр (AmEx: 4-6-5) и «слитные» 13–19 цифр.
        val CARD_PATTERNS = listOf(
            Regex("\\d{4} ?\\d{4} ?\\d{4} ?\\d{4}"),
            Regex("\\d{4} ?\\d{6} ?\\d{5}"),
            Regex("\\d{13,19}")
        )
    }
}
