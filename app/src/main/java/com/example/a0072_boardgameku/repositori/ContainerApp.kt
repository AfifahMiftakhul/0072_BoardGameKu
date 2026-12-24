package com.example.a0072_boardgameku.repositori

import android.app.Application
import com.example.a0072_boardgameku.apiservice.ServiceApiBoardGame
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface ContainerApp {
    val repository: RepositoryBoardGameKu
}

class DefaultContainerApp : ContainerApp {

    private val baseUrl = "http://127.0.0.1:3000/"

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        explicitNulls = false
    }

    // Logging hanya menampilkan method dan URL,
    // tidak menampilkan password atau token.
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
        redactHeader("Authorization")
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(klien)
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()
            )
        )
        .build()

    private val retrofitService: ServiceApiBoardGame by lazy {
        retrofit.create(ServiceApiBoardGame::class.java)
    }

    override val repository: RepositoryBoardGameKu by lazy {
        JaringanRepositoryBoardGameKu(retrofitService)
    }
}

// Application BoardGameKu
class AplikasiBoardGameKu : Application() {

    lateinit var container: ContainerApp
        private set

    override fun onCreate() {
        super.onCreate()

        container = DefaultContainerApp()
    }
}