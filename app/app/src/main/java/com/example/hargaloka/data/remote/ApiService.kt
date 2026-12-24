package com.example.hargaloka.data.remote

import com.example.hargaloka.data.model.BasicMessageResponse
import com.example.hargaloka.data.model.LoginRequest
import com.example.hargaloka.data.model.LoginResponse
import com.example.hargaloka.data.model.MeResponse
import com.example.hargaloka.data.model.RefreshRequest
import com.example.hargaloka.data.model.RegisterRequest
import com.example.hargaloka.data.model.RegisterResponse
import com.example.hargaloka.data.model.*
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
    // --- CATEGORIES & STORES ---
    @GET("categories")
    suspend fun getCategories(): Response<List<CategoryDto>>

    @GET("stores")
    suspend fun getStores(): Response<List<StoreDto>>

    // --- PRODUCTS ---
    @GET("products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): Response<List<ProductDto>>

    @GET("products/{id}")
    suspend fun getProductDetail(@Path("id") id: Int): Response<ProductDto>

    // --- PRICE REPORTS ---
    @GET("price-reports")
    suspend fun getPriceReports(
        @Query("product_id") productId: Int? = null
    ): Response<List<PriceReportDto>>

    @POST("price-reports")
    suspend fun createPriceReport(
        @Header("Authorization") token: String,
        @Body request: CreatePriceReportRequest
    ): Response<BasicMessageResponse>

    // --- WATCHLIST ---
    @GET("watchlists")
    suspend fun getWatchlist(
        @Header("Authorization") token: String
    ): Response<List<WatchlistItemDto>>

    @POST("watchlists/{productId}")
    suspend fun addToWatchlist(
        @Header("Authorization") token: String,
        @Path("productId") productId: Int
    ): Response<BasicMessageResponse>

    @DELETE("watchlists/{productId}")
    suspend fun removeFromWatchlist(
        @Header("Authorization") token: String,
        @Path("productId") productId: Int
    ): Response<BasicMessageResponse>

    @POST("products")
    suspend fun createProduct(
        @Header("Authorization") token: String,
        @Body request: CreateProductRequest
    ): Response<Unit>

    @POST("stores")
    suspend fun createStore(
        @Header("Authorization") token: String,
        @Body request: CreateStoreRequest
    ): Response<Unit>
}