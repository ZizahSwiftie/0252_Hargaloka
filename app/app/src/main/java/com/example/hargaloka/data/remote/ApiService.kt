package com.example.hargaloka.data.remote

import com.example.hargaloka.data.model.BasicMessageResponse
import com.example.hargaloka.data.model.LoginRequest
import com.example.hargaloka.data.model.LoginResponse
import com.example.hargaloka.data.model.MeResponse
import com.example.hargaloka.data.model.RefreshRequest
import com.example.hargaloka.data.model.RegisterRequest
import com.example.hargaloka.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshRequest): Response<BasicMessageResponse>

    @GET("auth/me")
    suspend fun getMe(@Header("Authorization") token: String): Response<MeResponse>
}