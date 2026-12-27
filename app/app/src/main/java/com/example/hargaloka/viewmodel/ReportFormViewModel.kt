package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.Report
import com.example.hargaloka.data.remote.ReportBody
import com.example.hargaloka.data.remote.Store
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReportFormState(
    val loading: Boolean = true,
    val products: List<Product> = emptyList(),
    val stores: List<Store> = emptyList(),
    val report: Report? = null,
    val error: String? = null,
    val saving: Boolean = false
)

// Form Laporan (SCR-06): tambah atau ubah laporan harga (reportId < 0 berarti tambah)
class ReportFormViewModel(
    private val repo: HargalokaRepository,
    private val reportId: Int
) : BaseViewModel() {
    private val _state = MutableStateFlow(ReportFormState())
    val state: StateFlow<ReportFormState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val products = repo.getProducts()
            val stores = repo.getStores()
            val report = if (reportId >= 0) repo.getReport(reportId) else null
            val err = products.exceptionOrNull() ?: stores.exceptionOrNull() ?: report?.exceptionOrNull()
            _state.update {
                it.copy(
                    loading = false,
                    products = products.getOrNull() ?: emptyList(),
                    stores = stores.getOrNull() ?: emptyList(),
                    report = report?.getOrNull(),
                    error = err?.message
                )
            }
        }
    }

    // onSaved menerima id laporan agar layar bisa mengaitkan foto lokal (REQ-FOT-02)
    fun save(productId: Int, storeId: Int, price: Int, note: String?, onSaved: (Int) -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true) }
            val body = ReportBody(productId, storeId, price, note)
            val result = if (reportId >= 0) repo.updateReport(reportId, body) else repo.addReport(body)
            _state.update { it.copy(saving = false) }
            result.fold(
                onSuccess = { r ->
                    emitMessage(if (reportId >= 0) "Laporan berhasil diperbarui" else "Laporan berhasil disimpan")
                    onSaved(r.id)
                },
                onFailure = { e -> emitMessage(e.message ?: "Gagal menyimpan laporan") }
            )
        }
    }
}
