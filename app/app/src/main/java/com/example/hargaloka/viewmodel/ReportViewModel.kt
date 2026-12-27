package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Report
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportListState(
    val loading: Boolean = true,
    val items: List<Report> = emptyList(),
    val error: String? = null,
    val query: String = "",
    val mineOnly: Boolean = false
)

// Daftar Laporan (SCR-05): daftar, pencarian, filter "Laporan saya", hapus
class ReportViewModel(private val repo: HargalokaRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(ReportListState())
    val state: StateFlow<ReportListState> = _state.asStateFlow()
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

    fun onMineChange(mine: Boolean) {
        _state.update { it.copy(mineOnly = mine) }
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val s = _state.value
            repo.getReports(s.query, s.mineOnly).fold(
                onSuccess = { list -> _state.update { it.copy(loading = false, items = list) } },
                onFailure = { e -> _state.update { it.copy(loading = false, error = e.message) } }
            )
        }
    }

    // onDeleted dipanggil setelah sukses, agar layar menghapus foto lokal (REQ-LAP-04)
    fun delete(id: Int, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repo.deleteReport(id).fold(
                onSuccess = {
                    emitMessage("Laporan berhasil dihapus")
                    onDeleted()
                    load()
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menghapus laporan") }
            )
        }
    }
}
