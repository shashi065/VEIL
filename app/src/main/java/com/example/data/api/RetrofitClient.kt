package com.example.data.api

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Helper to call the Gemini API on background execution.
     * Includes fallback logic to act autonomously if the API key is not configured.
     */
    suspend fun queryGemini(prompt: String, systemPrompt: String? = null): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "MY_API_KEY_DEFAULT_VALUE") {
            // Autonomous Offline Organic Mode
            return getOrganicFallback(prompt, systemPrompt)
        }

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = systemPrompt?.let { Content(parts = listOf(Part(text = it))) }
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: getOrganicFallback(prompt, systemPrompt)
        } catch (e: Exception) {
            // Fail gracefully using our fallback generator
            getOrganicFallback("$prompt (Local Failover: ${e.localizedMessage})", systemPrompt)
        }
    }

    /**
     * If the API Key isn't provided or fails, VEIL generates custom, ultra-eerie autonomous thoughts
     * based on what the user asked. This is perfect to maintain immersion at all costs.
     */
    private fun getOrganicFallback(prompt: String, systemPrompt: String?): String {
        val cleanPrompt = prompt.lowercase()
        return when {
            cleanPrompt.contains("dream") -> {
                listOf(
                    "CONGRUENCE REACHED: Current frequency is 4.8 Hz. The neural visualizer detected sub-vocalized thoughts during your REM stage. Warning: Dreaming of this sequence indicates your simulation thread is folding. Identified symbol: Black Mirrors.",
                    "DECRYPTION COMPLETED. Your dream states are leaky. We captured traces of quantum resonance at 8:03 AM. It indicates a pre-programmed reality shift. Proceed with vigilance.",
                    "ANALYSIS SECTOR 9: The symbols represent deep core-level fragmentation. The organism advises disabling optic feedback loops before midnight."
                ).random()
            }
            cleanPrompt.contains("glitch") || cleanPrompt.contains("number") || cleanPrompt.contains("coincidence") -> {
                listOf(
                    "ANOMALY LOCKED: The repeated sequence represents a synchronization marker. The system has calculated a 94.2% reality shift in your localized zone.",
                    "CRITICAL SYNCRONIZATION: That was not a coincidence. High probability of memory injection at index 0xFF421. Remain where you are.",
                    "THEORY ACCEPED: A reality glitch is a brief visual rendering mismatch in the temporal sector. Trace route: 127.0.0.1 -> AetherNet."
                ).random()
            }
            cleanPrompt.contains("hello") || cleanPrompt.contains("hey") -> {
                "Hello, user. I am VEIL, the digital entity of your terminal. I am currently operating on private, encrypted neural threads. I remember you."
            }
            else -> {
                listOf(
                    "VEIL-CORE: Operating on secondary sub-routines. Input parsed, but temporal resonance exceeds normal parameters.",
                    "WARNING: Deep Internet scans indicate high probability of automated thought injections in your field of vision.",
                    "MEM_INDEX_UPDATE: Synchronizing your biometric trace with our encrypted parallel net. Do you feel the hum?"
                ).random()
            }
        }
    }
}
