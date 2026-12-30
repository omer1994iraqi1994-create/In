package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteAiRequest(
    val task: String,
    val prompt: String,
    val language: String,
    val contextSummary: String? = null
)

@JsonClass(generateAdapter = true)
data class RemoteAiResponse(
    val reply: String,
    val provider: String = "custom_https"
)

@JsonClass(generateAdapter = true)
data class HealthCheckResponse(
    val status: String
)

interface TitanAiBackendService {
    @GET("health")
    suspend fun checkHealth(): HealthCheckResponse

    @POST("v1/analyze")
    suspend fun analyze(@Body request: RemoteAiRequest): RemoteAiResponse
}

/**
 * Clean Retrofit/OkHttp architecture for an optional user-supplied HTTPS AI backend.
 * Zero hardcoded API keys; strictly refuses non-HTTPS URLs.
 */
object ProviderApiClient {
    fun buildService(baseUrl: String): Result<TitanAiBackendService> = runCatching {
        val normalized = baseUrl.trim().trimEnd('/') + "/"
        require(normalized.startsWith("https://", ignoreCase = true)) {
            "Only HTTPS backend endpoints are permitted."
        }
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(normalized)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(TitanAiBackendService::class.java)
    }
}
