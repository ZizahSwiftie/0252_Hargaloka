package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Category
import com.example.hargaloka.data.remote.PriceRow
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.ProductBody
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailState(
    val loading: Boolean = true,
    val product: Product? = null,
    val prices: List<PriceRow> = emptyList(),
    val categories: List<Category> = emptyList(),
    val error: String? = null,
    val saving: Boolean = false
)

// Detail Produk (SCR-04): perbandingan harga per toko, ubah/hapus produk, tambah ke watchlist
class ProductDetailViewModel(
    private val repo: HargalokaRepository,
    private val productId: Int
) : BaseViewModel() {
    private val _state = MutableStateFlow(DetailState())
    val state: StateFlow<DetailState> = _state.asStateFlow()

    init {
        load()
        viewModelScope.launch {
            repo.getCategories().onSuccess { list -> _state.update { it.copy(categories = list) } }
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val product = repo.getProduct(productId)
            val prices = repo.getPrices(productId)
            val err = product.exceptionOrNull() ?: prices.exceptionOrNull()
            _state.update {
                it.copy(
                    loading = false,
                    product = product.getOrNull() ?: it.product,
                    prices = prices.getOrNull() ?: it.prices,
                    error = err?.message
                )
            }
        }
    }

    fun updateProduct(body: ProductBody, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = repo.updateProduct(productId, body)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = {
                    emitMessage("Produk berhasil diperbarui")
                    onDone()
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal memperbarui produk") }
            )
        }
    }

    fun deleteProduct(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repo.deleteProduct(productId).fold(
                onSuccess = { onDeleted() },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menghapus produk") }
            )
        }
    }

    fun addToWatchlist(target: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            repo.addWatch(productId, target).fold(
                onSuccess = {
                    emitMessage("Produk ditambahkan ke watchlist")
                    onDone()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menambah watchlist") }
            )
        }
    }
}
