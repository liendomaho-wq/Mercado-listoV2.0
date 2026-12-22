package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

/**
 * Modelo de respuesta de la API pública de tasa oficial BCV (ve.dolarapi.com).
 * No requiere API key y se respalda en caché local SQLite/Room para operación 100% offline.
 */
@JsonClass(generateAdapter = true)
data class BcvDolarResponse(
    @Json(name = "fuente") val fuente: String? = null,
    @Json(name = "nombre") val nombre: String? = null,
    @Json(name = "promedio") val promedio: Double? = null,
    @Json(name = "fechaActualizacion") val fechaActualizacion: String? = null
)

interface BcvApiService {
    @GET("v1/dolares/oficial")
    suspend fun getTasaOficialBcv(): BcvDolarResponse

    companion object {
        private const val BASE_URL = "https://ve.dolarapi.com/"

        fun create(): BcvApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(BcvApiService::class.java)
        }
    }
}
