package com.example.womensaftey.repository

import com.example.womensaftey.network.ApiService

class AuthRepository(private val api: ApiService) {

    suspend fun requestOtp(phone: String) =
        api.requestOtp(mapOf("phone" to phone))

    suspend fun verifyOtp(phone: String, otp: String) =
        api.verifyOtp(mapOf("phone" to phone, "otp" to otp))
}
