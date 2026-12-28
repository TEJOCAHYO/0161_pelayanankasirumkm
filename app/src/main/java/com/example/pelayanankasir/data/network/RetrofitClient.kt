package com.example.pelayanankasir.data.network

import android.content.Context
import com.example.pelayanankasir.data.local.TokenManager
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonToken
import com.google.gson.stream.JsonWriter
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "http://127.0.0.1:3000/api/"

    @Volatile
    private var apiServiceInstance: ApiService? = null

    private val flexibleBooleanAdapter = object : TypeAdapter<Boolean>() {
        override fun write(out: JsonWriter, value: Boolean?) {
            if (value == null) out.nullValue() else out.value(value)
        }

        override fun read(input: JsonReader): Boolean {
            return when (input.peek()) {
                JsonToken.BOOLEAN -> input.nextBoolean()
                JsonToken.NUMBER -> input.nextInt() != 0
                JsonToken.STRING -> {
                    val str = input.nextString().trim().lowercase()
                    str == "true" || str == "1" || str == "ya"
                }
                JsonToken.NULL -> {
                    input.nextNull()
                    false
                }
                else -> {
                    input.skipValue()
                    false
                }
            }
        }
    }

    private val gson = GsonBuilder()
        .registerTypeAdapter(Boolean::class.java, flexibleBooleanAdapter)
        .registerTypeAdapter(Boolean::class.javaPrimitiveType, flexibleBooleanAdapter)
        .create()

    fun getApiService(tokenManager: TokenManager): ApiService {
        return apiServiceInstance ?: synchronized(this) {
            apiServiceInstance ?: buildRetrofit(tokenManager)
                .create(ApiService::class.java)
                .also { apiServiceInstance = it }
        }
    }

    fun getApiService(context: Context): ApiService {
        return getApiService(TokenManager(context.applicationContext))
    }

    private fun buildRetrofit(tokenManager: TokenManager): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
}
