package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Category
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.ProductBody
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeState(
    val loading: Boolean = true,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val categoryId: Int? = null,
    val saving: Boolean = false
)

// Beranda (SCR-03): daftar produk beserta harga termurah, pencarian, filter kategori, tambah produk
class HomeViewModel(private val repo: HargalokaRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        loadCategories()
        loadProducts()
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadProducts()
        }
    }

    fun onCategoryFilter(id: Int?) {
        _state.update { it.copy(categoryId = id) }
        loadProducts()
    }

    fun loadCategories() {
        viewModelScope.launch {
            repo.getCategories().onSuccess { list -> _state.update { it.copy(categories = list) } }
        }
    }

    fun loadProducts() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val s = _state.value
            repo.getProducts(s.query, s.categoryId).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, products = list) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    fun addProduct(body: ProductBody, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = repo.addProduct(body)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = {
                    emitMessage("Produk berhasil ditambahkan")
                    onDone()
                    loadProducts()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menambah produk") }
            )
        }
    }
}
