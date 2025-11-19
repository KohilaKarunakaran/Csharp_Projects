package com.example.web.data

// ---- Imports you need ----
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface FinnaApi {
    @GET("search")
    suspend fun search(
        @Query("lookfor") lookfor: String,
        @Query("limit") limit: Int = 20,
        @Query("filter[]") filters: List<String>? = null
    ): FinnaResponse

    companion object {
        private val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

        fun create(): FinnaApi {
            val client = OkHttpClient.Builder()
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("https://api.finna.fi/v1/")
                .addConverterFactory(
                    json.asConverterFactory("application/json".toMediaType())
                )
                .client(client)
                .build()

            return retrofit.create(FinnaApi::class.java)
        }
    }
}
