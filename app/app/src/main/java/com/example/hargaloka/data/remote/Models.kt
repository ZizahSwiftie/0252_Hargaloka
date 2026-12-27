package com.example.hargaloka.data.remote

import com.google.gson.annotations.SerializedName

// ---------- Autentikasi ----------
data class User(val id: Int, val name: String, val email: String)
data class RegisterRequest(val name: String, val email: String, val password: String)
data class LoginRequest(val email: String, val password: String)
data class RefreshRequest(val refreshToken: String)
data class AuthResponse(val message: String?, val accessToken: String, val refreshToken: String, val user: User)
data class TokenResponse(val accessToken: String, val refreshToken: String)
data class MeResponse(val user: User)
data class MessageResponse(val message: String?)

// ---------- Kategori ----------
data class Category(
    val id: Int,
    val name: String,
    @SerializedName("created_by") val createdBy: Int,
    @SerializedName("created_by_name") val createdByName: String?
)
data class CategoryBody(val name: String)

// ---------- Toko ----------
data class Store(
    val id: Int,
    val name: String,
    val address: String?,
    @SerializedName("store_type") val storeType: String?,
    @SerializedName("created_by") val createdBy: Int,
    @SerializedName("created_by_name") val createdByName: String?
)
data class StoreBody(
    val name: String,
    val address: String?,
    @SerializedName("store_type") val storeType: String?
)

// ---------- Produk ----------
data class Product(
    val id: Int,
    val name: String,
    val brand: String?,
    @SerializedName("size_label") val sizeLabel: String?,
    @SerializedName("category_id") val categoryId: Int,
    @SerializedName("category_name") val categoryName: String?,
    @SerializedName("created_by") val createdBy: Int,
    @SerializedName("created_by_name") val createdByName: String?,
    @SerializedName("cheapest_price") val cheapestPrice: Int?,
    @SerializedName("cheapest_store") val cheapestStore: String?
)
data class ProductBody(
    val name: String,
    val brand: String?,
    @SerializedName("size_label") val sizeLabel: String?,
    @SerializedName("category_id") val categoryId: Int
)

// Satu baris perbandingan harga: harga terbaru di satu toko
data class PriceRow(
    @SerializedName("report_id") val reportId: Int,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("store_name") val storeName: String,
    val price: Int,
    val note: String?,
    @SerializedName("reported_at") val reportedAt: String?,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("reporter_name") val reporterName: String?,
    @SerializedName("is_cheapest") val isCheapest: Boolean
)

// ---------- Laporan harga ----------
data class Report(
    val id: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String,
    @SerializedName("product_brand") val productBrand: String?,
    @SerializedName("product_size") val productSize: String?,
    @SerializedName("store_id") val storeId: Int,
    @SerializedName("store_name") val storeName: String,
    val price: Int,
    val note: String?,
    @SerializedName("reported_at") val reportedAt: String?,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("user_name") val userName: String?
)
data class ReportBody(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("store_id") val storeId: Int,
    val price: Int,
    val note: String?
)

// ---------- Watchlist ----------
data class Watch(
    val id: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("product_name") val productName: String,
    @SerializedName("product_brand") val productBrand: String?,
    @SerializedName("product_size") val productSize: String?,
    @SerializedName("target_price") val targetPrice: Int,
    @SerializedName("cheapest_price") val cheapestPrice: Int?,
    @SerializedName("cheapest_store") val cheapestStore: String?,
    @SerializedName("target_reached") val targetReached: Boolean
)
data class WatchCreateBody(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("target_price") val targetPrice: Int
)
data class WatchUpdateBody(@SerializedName("target_price") val targetPrice: Int)
