package com.cardpay.app.data.remote

import com.cardpay.app.BuildConfig
import com.cardpay.app.domain.gateway.PaymentGateway
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.CertificatePinner
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Создаёт HTTP-клиент и Retrofit.
 *
 * Безопасность:
 *  - SSL Pinning — соединение устанавливается только с сертификатом, чей SHA-256
 *    совпадает с [BuildConfig.CERT_PIN_SHA256];
 *  - открытый текст запрещён (см. `network_security_config.xml`);
 *  - тело запросов не логируется даже в debug-сборке, чтобы PAN/CVV не попадали в Logcat.
 */
class NetworkModule {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val okHttpClient: OkHttpClient by lazy {
        val host = BuildConfig.API_BASE_URL.toHttpUrl().host
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .certificatePinner(
                CertificatePinner.Builder()
                    .add(host, BuildConfig.CERT_PIN_SHA256)
                    .build()
            )
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        }
                    )
                }
            }
            .build()
    }

    val paymentApi: PaymentApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(CONTENT_TYPE_JSON.toMediaType()))
            .build()
            .create(PaymentApi::class.java)
    }

    val paymentGateway: PaymentGateway by lazy { RetrofitPaymentGateway(paymentApi) }

    private companion object {
        const val CONNECT_TIMEOUT_SECONDS = 15L
        const val READ_TIMEOUT_SECONDS = 30L
        const val CONTENT_TYPE_JSON = "application/json"
    }
}
