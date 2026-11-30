
package com.example.pelayanankasir.data.network

import com.example.pelayanankasir.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isPublicEndpoint =
            path.endsWith("/api/auth/login") ||
                    path.endsWith("/api/auth/register") ||
                    path.endsWith("/api/auth/refresh")

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!isPublicEndpoint) {
            val token = runBlocking {
                tokenManager.getAccessToken()
            }

            if (!token.isNullOrBlank()) {
                requestBuilder.header(
                    "Authorization",
                    "Bearer $token"
                )
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}
