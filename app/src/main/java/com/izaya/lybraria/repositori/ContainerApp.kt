package com.izaya.lybraria.repositori

import android.content.Context
import com.izaya.lybraria.BuildConfig
import com.izaya.lybraria.apiservice.ServiceApiLybraria
import com.izaya.lybraria.modeldata.RefreshRequest
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

interface ContainerApp {
    val sessionManager: SessionManager
    val localArchiveManager: LocalArchiveManager
    val repositoryLybraria: RepositoryLybraria
    val json: Json
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val json: Json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
        coerceInputValues = true
        encodeDefaults = true
    }

    override val sessionManager: SessionManager by lazy {
        SessionManager(context, json)
    }

    override val localArchiveManager: LocalArchiveManager by lazy {
        LocalArchiveManager(context)
    }

    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(DynamicBaseUrlInterceptor(sessionManager))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val refreshApi: ServiceApiLybraria by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.DEFAULT_BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(refreshClient)
            .build()
            .create(ServiceApiLybraria::class.java)
    }

    private val klien: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .addInterceptor(DynamicBaseUrlInterceptor(sessionManager))
            .addInterceptor(AuthHeaderInterceptor(sessionManager))
            .authenticator(TokenRefreshAuthenticator(sessionManager, refreshApi))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
            }
            builder.addInterceptor(logging)
        }
        builder.build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.DEFAULT_BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(klien)
            .build()
    }

    private val retrofitService: ServiceApiLybraria by lazy {
        retrofit.create(ServiceApiLybraria::class.java)
    }

    override val repositoryLybraria: RepositoryLybraria by lazy {
        JaringanRepositoryLybraria(retrofitService, sessionManager, json)
    }

    private class DynamicBaseUrlInterceptor(
        private val sessionManager: SessionManager
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val original = chain.request()
            val dynamicBase = sessionManager.getBaseUrl().toHttpUrlOrNull()
            if (dynamicBase != null) {
                val newUrl = original.url.newBuilder()
                    .scheme(dynamicBase.scheme)
                    .host(dynamicBase.host)
                    .port(dynamicBase.port)
                    .build()
                return chain.proceed(original.newBuilder().url(newUrl).build())
            }
            return chain.proceed(original)
        }
    }

    private class AuthHeaderInterceptor(
        private val sessionManager: SessionManager
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val path = request.url.encodedPath
            if (path.endsWith("/api/auth/login") || path.endsWith("/api/auth/refresh")) {
                return chain.proceed(request)
            }
            val token = sessionManager.getAccessToken()
            if (token.isNullOrBlank()) {
                return chain.proceed(request)
            }
            return chain.proceed(
                request.newBuilder().header("Authorization", "Bearer $token").build()
            )
        }
    }

    private class TokenRefreshAuthenticator(
        private val sessionManager: SessionManager,
        private val refreshApi: ServiceApiLybraria
    ) : Authenticator {
        private val lock = Any()

        override fun authenticate(route: Route?, response: Response): Request? {
            val path = response.request.url.encodedPath
            if (path.endsWith("/api/auth/login") ||
                path.endsWith("/api/auth/refresh") ||
                path.endsWith("/api/auth/logout")
            ) {
                return null
            }

            if (responseCount(response) >= 2) {
                sessionManager.clearSession()
                return null
            }

            synchronized(lock) {
                val currentAccess = sessionManager.getAccessToken()
                val failedHeader = response.request.header("Authorization")
                if (!currentAccess.isNullOrBlank() && failedHeader != "Bearer $currentAccess") {
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $currentAccess")
                        .build()
                }

                val refreshToken = sessionManager.getRefreshToken()
                if (refreshToken.isNullOrBlank()) {
                    sessionManager.clearSession()
                    return null
                }

                return try {
                    val refreshRes = refreshApi.refreshSync(RefreshRequest(refreshToken)).execute()
                    val authData = refreshRes.body()?.data
                    if (refreshRes.isSuccessful && authData != null && authData.accessToken.isNotBlank()) {
                        sessionManager.saveSession(
                            accessToken = authData.accessToken,
                            refreshToken = authData.refreshToken,
                            user = authData.user
                        )
                        response.request.newBuilder()
                            .header("Authorization", "Bearer ${authData.accessToken}")
                            .build()
                    } else {
                        sessionManager.clearSession()
                        null
                    }
                } catch (_: Exception) {
                    sessionManager.clearSession()
                    null
                }
            }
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
}
