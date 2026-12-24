package com.example.hargaloka.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.local.TokenManager
import com.example.hargaloka.data.model.*
import com.example.hargaloka.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class ProductUiState(
    val isLoading: Boolean = false,
    val categories: List<CategoryDto> = emptyList(),
    val products: List<ProductDto> = emptyList(),
    val stores: List<StoreDto> = emptyList(),
    val selectedCategoryId: Int? = null,
    val searchQuery: String = "",
    val selectedProduct: ProductDto? = null,
    val priceReports: List<PriceReportDto> = emptyList(),
    val watchlist: List<WatchlistItemDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProductViewModel(application: Application) : AndroidViewModel(application) {

    private val api = RetrofitClient.apiService
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(ProductUiState())
    val uiState: StateFlow<ProductUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val catRes = api.getCategories()
                val storeRes = api.getStores()
                val prodRes = api.getProducts()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    categories = catRes.body() ?: emptyList(),
                    stores = storeRes.body() ?: emptyList(),
                    products = prodRes.body() ?: emptyList()
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal memuat data: ${e.localizedMessage}"
                )
            }
        }
    }

    fun onSearchChange(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        fetchProducts(query, _uiState.value.selectedCategoryId)
    }

    fun onCategorySelected(categoryId: Int?) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
        fetchProducts(_uiState.value.searchQuery, categoryId)
    }

    fun fetchProducts(search: String? = null, categoryId: Int? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.getProducts(
                    search = if (search.isNullOrBlank()) null else search,
                    categoryId = categoryId
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        products = res.body() ?: emptyList()
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat produk (${res.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.localizedMessage}"
                )
            }
        }
    }

    fun loadProductDetail(product: ProductDto) {
        _uiState.value = _uiState.value.copy(
            selectedProduct = product,
            priceReports = emptyList(),
            errorMessage = null,
            successMessage = null
        )
        viewModelScope.launch {
            try {
                val res = api.getPriceReports(productId = product.id)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        priceReports = res.body() ?: emptyList()
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    fun submitPriceReport(productId: Int, storeId: Int, price: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            if (token.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "Silakan login terlebih dahulu.")
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.createPriceReport(
                    token = "Bearer $token",
                    request = CreatePriceReportRequest(productId, storeId, price)
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Laporan harga berhasil dikirim!"
                    )
                    // Refresh laporan harga & daftar produk
                    _uiState.value.selectedProduct?.let { loadProductDetail(it) }
                    fetchProducts(_uiState.value.searchQuery, _uiState.value.selectedCategoryId)
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal mengirim laporan (${res.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.localizedMessage}"
                )
            }
        }
    }

    fun loadWatchlist() {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull() ?: return@launch
            try {
                val res = api.getWatchlist("Bearer $token")
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        watchlist = res.body() ?: emptyList()
                    )
                }
            } catch (_: Exception) {
            }
        }
    }

    fun toggleWatchlist(productId: Int) {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            if (token.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "Silakan login terlebih dahulu.")
                return@launch
            }
            val isSaved = _uiState.value.watchlist.any { it.product_id == productId }
            try {
                val res = if (isSaved) {
                    api.removeFromWatchlist("Bearer $token", productId)
                } else {
                    api.addToWatchlist("Bearer $token", productId)
                }
                if (res.isSuccessful) {
                    loadWatchlist()
                }
            } catch (_: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = "Gagal memperbarui watchlist")
            }
        }
    }

    fun createProduct(
        name: String,
        brand: String?,
        sizeLabel: String?,
        categoryId: Int,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            if (token.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "Silakan login terlebih dahulu.")
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.createProduct(
                    "Bearer $token",
                    CreateProductRequest(
                        name = name,
                        brand = brand?.ifBlank { null },
                        size_label = sizeLabel?.ifBlank { null },
                        category_id = categoryId
                    )
                )
                if (res.isSuccessful) {
                    fetchProducts(_uiState.value.searchQuery, _uiState.value.selectedCategoryId)
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal menambahkan produk (${res.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.message}"
                )
            }
        }
    }

    fun createStore(
        name: String,
        address: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            if (token.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(errorMessage = "Silakan login terlebih dahulu.")
                return@launch
            }
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.createStore(
                    "Bearer $token",
                    CreateStoreRequest(
                        name = name,
                        address = address?.ifBlank { null }
                    )
                )
                if (res.isSuccessful) {
                    val storesRes = api.getStores()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        stores = if (storesRes.isSuccessful) storesRes.body() ?: emptyList() else _uiState.value.stores,
                        successMessage = "Toko berhasil ditambahkan!"
                    )
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal menambahkan toko (${res.code()})"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error: ${e.message}"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}