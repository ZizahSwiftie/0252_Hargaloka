package com.example.hargaloka.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Daftar endpoint backend (sesuai SRS subbab 4.3)
interface ApiService {

    // --- Autentikasi ---
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): MessageResponse
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): AuthResponse
    @POST("auth/refresh") suspend fun refresh(@Body body: RefreshRequest): TokenResponse
    @POST("auth/logout") suspend fun logout(@Body body: RefreshRequest): MessageResponse
    @GET("auth/me") suspend fun me(): MeResponse

    // --- Kategori ---
    @GET("categories") suspend fun getCategories(@Query("q") q: String? = null): List<Category>
    @POST("categories") suspend fun addCategory(@Body body: CategoryBody): Category
    @PUT("categories/{id}") suspend fun updateCategory(@Path("id") id: Int, @Body body: CategoryBody): Category
    @DELETE("categories/{id}") suspend fun deleteCategory(@Path("id") id: Int): MessageResponse

    // --- Toko ---
    @GET("stores") suspend fun getStores(@Query("q") q: String? = null): List<Store>
    @POST("stores") suspend fun addStore(@Body body: StoreBody): Store
    @PUT("stores/{id}") suspend fun updateStore(@Path("id") id: Int, @Body body: StoreBody): Store
    @DELETE("stores/{id}") suspend fun deleteStore(@Path("id") id: Int): MessageResponse

    // --- Produk ---
    @GET("products") suspend fun getProducts(
        @Query("q") q: String? = null,
        @Query("category_id") categoryId: Int? = null
    ): List<Product>
    @GET("products/{id}") suspend fun getProduct(@Path("id") id: Int): Product
    @GET("products/{id}/prices") suspend fun getPrices(@Path("id") id: Int): List<PriceRow>
    @POST("products") suspend fun addProduct(@Body body: ProductBody): Product
    @PUT("products/{id}") suspend fun updateProduct(@Path("id") id: Int, @Body body: ProductBody): Product
    @DELETE("products/{id}") suspend fun deleteProduct(@Path("id") id: Int): MessageResponse

    // --- Laporan harga ---
    @GET("price-reports") suspend fun getReports(
        @Query("q") q: String? = null,
        @Query("mine") mine: Boolean? = null
    ): List<Report>
    @GET("price-reports/{id}") suspend fun getReport(@Path("id") id: Int): Report
    @POST("price-reports") suspend fun addReport(@Body body: ReportBody): Report
    @PUT("price-reports/{id}") suspend fun updateReport(@Path("id") id: Int, @Body body: ReportBody): Report
    @DELETE("price-reports/{id}") suspend fun deleteReport(@Path("id") id: Int): MessageResponse

    // --- Watchlist ---
    @GET("watchlists") suspend fun getWatchlists(@Query("q") q: String? = null): List<Watch>
    @POST("watchlists") suspend fun addWatch(@Body body: WatchCreateBody): Watch
    @PUT("watchlists/{id}") suspend fun updateWatch(@Path("id") id: Int, @Body body: WatchUpdateBody): Watch
    @DELETE("watchlists/{id}") suspend fun deleteWatch(@Path("id") id: Int): MessageResponse
}
