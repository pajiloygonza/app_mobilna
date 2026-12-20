package com.studenttaskmanager.model.remote

import com.google.gson.Gson
import com.studenttaskmanager.BuildConfig
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit: jeden OkHttpClient i jeden Retrofit na całą aplikację
 * (wspólna pula połączeń). `object` w Kotlinie tworzy się leniwie i bezpiecznie wątkowo.
 *
 * Adres bazowy — BuildConfig.API_BASE_URL: debug `http://10.0.2.2:8080/`
 * (localhost komputera widziany z emulatora, port z docker-compose), release — tylko HTTPS.
 */
object RetrofitClient {

    private const val TIMEOUT_SECONDS = 15L

    val gson: Gson = Gson()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
                },
            )
            .build()
    }

    private val retrofit: Retrofit by lazy { build(BuildConfig.API_BASE_URL.toHttpUrl(), httpClient) }

    val studentApi: StudentApi by lazy { retrofit.create(StudentApi::class.java) }

    val taskApi: TaskApi by lazy { retrofit.create(TaskApi::class.java) }

    /** Ta sama konfiguracja z innym adresem — w testach (MockWebServer). */
    fun build(baseUrl: HttpUrl, client: OkHttpClient = OkHttpClient()): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
}
