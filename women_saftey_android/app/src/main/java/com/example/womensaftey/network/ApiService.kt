package com.example.womensaftey.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

// Responses
data class ApiResponse(val success: Boolean)
data class VerifyOtpResponse(val access: String, val refresh: String, val new_user: Boolean)
data class UserProfileResponse(val phone: String, val name: String?, val gender: String?)

// API interface
interface ApiService {

    @POST("auth/request-otp/")
    suspend fun requestOtp(@Body body: Map<String, String>): ApiResponse
    @POST("auth/set-password/")
    suspend fun setPassword(@Body body: Map<String, String>): ApiResponse
    @POST("auth/verify-otp/")
    suspend fun verifyOtp(@Body body: Map<String, String>): VerifyOtpResponse

    @POST("auth/register/")
    suspend fun register(@Body body: Map<String, String>): ApiResponse

    @GET("user/me/")
    suspend fun getProfile(): UserProfileResponse

    @POST("friends/add/")
    suspend fun addFriend(@Body body: Map<String, String>): ApiResponse

    @GET("friends/")
    suspend fun getFriends(): List<Map<String, Any>>

    @POST("sos/trigger/")
    suspend fun triggerSOS(@Body body: Map<String, Any>): ApiResponse
    // recordings
    // recordings
    @GET("recordings/") suspend fun getRecordings(): List<Map<String,Any>>
    @GET("recordings/{id}/") suspend fun getRecording(@Path("id") id: Int): Map<String,Any>
    @POST("recordings/start/") suspend fun startRecording(@Body body: Map<String,Any>): Map<String,Any>
    @POST("recordings/{id}/end/") suspend fun endRecording(@Path("id") id: Int): ApiResponse

    @GET("fakecall/settings/") suspend fun getFakeCall(): Map<String,Any>
    @POST("fakecall/settings/") suspend fun saveFakeCall(@Body body: Map<String,Any>): ApiResponse
    @POST("fakecall/trigger/") suspend fun triggerFakeCall(@Body body: Map<String,Any>): ApiResponse

    // location live
    @POST("location/share/start") suspend fun startLive(@Body body: Map<String,Any>): Map<String,Any>
    @POST("location/share/update") suspend fun updateLive(@Body body: Map<String,Any>): Map<String,Any>
    @POST("location/share/stop") suspend fun stopLive(@Body body: Map<String,Any>): ApiResponse


}
