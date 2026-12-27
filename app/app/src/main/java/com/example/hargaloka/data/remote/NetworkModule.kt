package com.example.hargaloka.data.remote

import com.example.hargaloka.AppConfig
import com.example.hargaloka.data.local.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Menyiapkan Retrofit + OkHttp.
// - AuthInterceptor menempelkan access token pada setiap request (REQ-AUT-03)
// - TokenAuthenticator memperbarui token otomatis saat server membalas 401 (REQ-AUT-05..07)
class NetworkModule(
    private val tokenStore: TokenStore,
    private val onSessionExpired: () -> Unit
) {
    private val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }

    private fun baseClient(): OkHttpClient.Builder = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)   // batas waktu request (SRS 4.4)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(logging)

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(AppConfig.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Klien tanpa autentikasi, khusus untuk memanggil /auth/refresh
    private val plainApi: ApiService = retrofit(baseClient().build()).create(ApiService::class.java)

    private val authInterceptor = Interceptor { chain ->
        val token = tokenStore.accessTokenBlocking()
        val request = if (token != null) {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            chain.request()
        }
        chain.proceed(request)
    }

    private val authenticator = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            val path = response.request.url.encodedPath
            // 401 pada login/register/refresh bukan karena token kedaluwarsa
            if (path.endsWith("/auth/login") || path.endsWith("/auth/register") || path.endsWith("/auth/refresh")) return null
            if (responseCount(response) >= 2) return null
            // Hanya satu request yang boleh memperbarui token pada satu waktu
            return synchronized(this) { retryWithNewToken(response) }
        }

        private fun retryWithNewToken(response: Response): Request? {
            val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            val currentToken = tokenStore.accessTokenBlocking()
            // Request lain sudah memperbarui token: pakai token baru tanpa refresh lagi
            if (currentToken != null && currentToken != sentToken) {
                return response.request.newBuilder().header("Authorization", "Bearer $currentToken").build()
            }

            val refreshToken = runBlocking { tokenStore.getRefreshToken() }
            if (refreshToken == null) {
                expire()
                return null
            }
            return try {
                val tokens = runBlocking { plainApi.refresh(RefreshRequest(refreshToken)) }
                runBlocking { tokenStore.saveTokens(tokens.accessToken, tokens.refreshToken) }
                response.request.newBuilder()
                    .header("Authorization", "Bearer ${tokens.accessToken}")
                    .build()
            } catch (e: HttpException) {
                expire()   // refresh token ditolak: sesi berakhir
                null
            } catch (e: Exception) {
                null       // masalah jaringan: biarkan request gagal, sesi tetap
            }
        }

        private fun expire() {
            runBlocking { tokenStore.clear() }
            onSessionExpired()
        }

        private fun responseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }

    val api: ApiService by lazy {
        val client = baseClient()
            .addInterceptor(authInterceptor)
            .authenticator(authenticator)
            .build()
        retrofit(client).create(ApiService::class.java)
    }
}
