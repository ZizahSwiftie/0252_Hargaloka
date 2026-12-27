package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Store
import com.example.hargaloka.data.remote.StoreBody
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StoreState(
    val loading: Boolean = true,
    val items: List<Store> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val saving: Boolean = false
)

// Daftar Toko (SCR-07): CRUDS toko
class StoreViewModel(private val repo: HargalokaRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(StoreState())
    val state: StateFlow<StoreState> = _state.asStateFlow()
    private var searchJob: Job? = null

    init {
        load()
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
            repo.getStores(_state.value.query).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, items = list) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    // id == null -> tambah, selain itu ubah
    fun save(id: Int?, body: StoreBody, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = if (id == null) repo.addStore(body) else repo.updateStore(id, body)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = {
                    emitMessage(if (id == null) "Toko berhasil ditambahkan" else "Toko berhasil diperbarui")
                    onDone()
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menyimpan toko") }
            )
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.deleteStore(id).fold(
                onSuccess = {
                    emitMessage("Toko berhasil dihapus")
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menghapus toko") }
            )
        }
    }
}
