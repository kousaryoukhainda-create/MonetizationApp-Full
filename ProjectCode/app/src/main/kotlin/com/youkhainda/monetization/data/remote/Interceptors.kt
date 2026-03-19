package com.youkhainda.monetization.data.remote

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber

class AuthInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Skip token addition for login/signup endpoints
        if (originalRequest.url.encodedPath.contains("auth/login") ||
            originalRequest.url.encodedPath.contains("auth/signup")
        ) {
            return chain.proceed(originalRequest)
        }

        // Get token from secure storage
        val token = getTokenFromSecureStorage(context)

        if (token.isNotEmpty()) {
            val authorizedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .header("X-Device-ID", getDeviceId())
                .header("X-App-Version", "1.0.0")
                .build()

            return chain.proceed(authorizedRequest)
        }

        return chain.proceed(originalRequest)
    }

    private fun getTokenFromSecureStorage(context: Context): String {
        return try {
            val encryptedSharedPreferences = androidx.security.crypto.EncryptedSharedPreferences.create(
                "auth_secure",
                androidx.security.crypto.MasterKey.Builder(context)
                    .setKeyScheme(androidx.security.crypto.MasterKey.KeyScheme.AES256_GCM)
                    .build(),
                context,
                androidx.security.crypto.EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                androidx.security.crypto.EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
            encryptedSharedPreferences.getString("auth_token", "") ?: ""
        } catch (e: Exception) {
            Timber.e(e, "Failed to retrieve auth token")
            ""
        }
    }

    private fun getDeviceId(): String {
        return android.provider.Settings.Secure.getString(
            context.contentResolver,
            android.provider.Settings.Secure.ANDROID_ID
        ) ?: "unknown"
    }
}

class NetworkResponseInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val startTime = System.currentTimeMillis()

        return try {
            val response = chain.proceed(request)
            val duration = System.currentTimeMillis() - startTime

            when (response.code) {
                200, 201 -> {
                    Timber.d(
                        "API Request Success [${response.code}] ${request.method} ${request.url} (${duration}ms)"
                    )
                }
                400, 401, 403, 404, 500 -> {
                    Timber.e(
                        "API Request Error [${response.code}] ${request.method} ${request.url} (${duration}ms)"
                    )
                }
            }

            response
        } catch (e: Exception) {
            val duration = System.currentTimeMillis() - startTime
            Timber.e(e, "API Request Failed ${request.method} ${request.url} (${duration}ms)")
            throw e
        }
    }
}

class SecurityHeaderInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        val secureRequest = originalRequest.newBuilder()
            .addHeader("X-Requested-With", "XMLHttpRequest")
            .addHeader("Content-Security-Policy", "default-src 'self'")
            .addHeader("X-Content-Type-Options", "nosniff")
            .addHeader("X-Frame-Options", "DENY")
            .build()

        return chain.proceed(secureRequest)
    }
}
