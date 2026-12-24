package com.example.hargaloka.data.model

data class CategoryDto(
    val id: Int,
    val name: String,
    val slug: String? = null
)

data class StoreDto(
    val id: Int,
    val name: String,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class ProductDto(
    val id: Int,
    val name: String,
    val brand: String? = null,
    val size_label: String? = null,
    val category_id: Int? = null,
    val category_name: String? = null,
    val lowest_price: Double? = null,
    val highest_price: Double? = null,
    val report_count: Int? = 0,
    val description: String? = null
)

data class PriceReportDto(
    val id: Int,
    val product_id: Int,
    val store_id: Int,
    val store_name: String? = null,
    val store_address: String? = null,
    val user_name: String? = null,
    val price: Double,
    val reported_at: String? = null
)

data class CreatePriceReportRequest(
    val product_id: Int,
    val store_id: Int,
    val price: Double
)

data class WatchlistItemDto(
    val id: Int,
    val product_id: Int,
    val product_name: String,
    val lowest_price: Double? = null,
    val size_label: String? = null
)

data class CreateProductRequest(
    val name: String,
    val brand: String? = null,
    val size_label: String? = null,
    val category_id: Int
)

data class CreateStoreRequest(
    val name: String,
    val address: String? = null
)