package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.Watch
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WatchlistState(
    val loading: Boolean = true,
    val items: List<Watch> = emptyList(),
    val products: List<Product> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val saving: Boolean = false
)

// Watchlist (SCR-09): daftar pantauan, ubah target harga, hentikan pantauan
class WatchlistViewModel(private val repo: HargalokaRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(WatchlistState())
    val state: StateFlow<WatchlistState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        load()
        viewModelScope.launch {
            repo.getProducts().onSuccess { list -> _state.update { it.copy(products = list) } }
        }
    }

    fun onQueryChange(q: String) {
        _state.update { it.copy(query = q) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            load()
        }
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            repo.getWatchlists(_state.value.query).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, items = list) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    fun add(productId: Int, target: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = repo.addWatch(productId, target)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = {
                    emitMessage("Produk ditambahkan ke watchlist")
                    onDone()
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menambah watchlist") }
            )
        }
    }

    fun updateTarget(id: Int, target: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = repo.updateWatch(id, target)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = {
                    emitMessage("Target harga diperbarui")
                    onDone()
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal memperbarui target") }
            )
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.deleteWatch(id).fold(
                onSuccess = {
                    emitMessage("Pantauan dihentikan")
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menghentikan pantauan") }
            )
        }
    }
}
