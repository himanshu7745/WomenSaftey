package com.example.womensaftey.network

import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val dataStore: DataStoreManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {

        // URLs that MUST NOT include Authorization header
        val publicEndpoints = listOf(
            "auth/request-otp",
            "auth/verify-otp",
            "auth/register"
        )

        val originalRequest = chain.request()
        val url = originalRequest.url.toString()

        // Check if current URL is a public endpoint
        val isPublicEndpoint = publicEndpoints.any { url.contains(it, ignoreCase = true) }

        if (isPublicEndpoint) {
            // Don't attach token
            return chain.proceed(originalRequest)
        }

        // Otherwise: attach token (if available)
        val token = runBlocking { dataStore.accessToken.first() }

        val authenticatedRequest = if (!token.isNullOrEmpty()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(authenticatedRequest)
    }
}

