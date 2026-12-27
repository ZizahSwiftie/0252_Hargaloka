package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Category
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryState(
    val loading: Boolean = true,
    val items: List<Category> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val saving: Boolean = false
)

// Daftar Kategori (SCR-08): CRUDS kategori
class CategoryViewModel(private val repo: HargalokaRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(CategoryState())
    val state: StateFlow<CategoryState> = _state.asStateFlow()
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
            repo.getCategories(_state.value.query).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, items = list) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    // id == null -> tambah, selain itu ubah
    fun save(id: Int?, name: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val result = if (id == null) repo.addCategory(name) else repo.updateCategory(id, name)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = {
                    emitMessage(if (id == null) "Kategori berhasil ditambahkan" else "Kategori berhasil diperbarui")
                    onDone()
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menyimpan kategori") }
            )
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repo.deleteCategory(id).fold(
                onSuccess = {
                    emitMessage("Kategori berhasil dihapus")
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menghapus kategori") }
            )
        }
    }
}
