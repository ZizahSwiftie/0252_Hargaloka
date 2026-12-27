package com.example.hargaloka.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hargaloka.AppContainer
import com.example.hargaloka.data.remote.Store
import com.example.hargaloka.data.remote.StoreBody
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.ConfirmDialog
import com.example.hargaloka.ui.components.FormTextField
import com.example.hargaloka.ui.components.ListStateContent
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.components.SearchField
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.viewmodel.StoreViewModel

// SCR-07 Daftar Toko: CRUDS toko (form berupa dialog); ubah/hapus hanya untuk pembuat
@Composable
fun StoreScreen(container: AppContainer, snackbar: SnackbarHostState, onBack: () -> Unit) {
    val vm: StoreViewModel = viewModel(factory = vmFactory { StoreViewModel(container.repository) })
    val state by vm.state.collectAsState()
    val userId by container.tokenStore.userId.collectAsState(initial = null)
    var editing by remember { mutableStateOf<Store?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Store?>(null) }
    CollectMessages(vm.messages, snackbar)

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Daftar Toko", onBack = onBack)
        SearchField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            placeholder = "Cari toko",
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ListStateContent(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                emptyText = "Belum ada toko. Tekan tombol + untuk menambahkan.",
                onRetry = vm::load
            ) {
                LazyColumn(contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { s ->
                        val owner = userId != null && s.createdBy == userId
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(s.name, fontWeight = FontWeight.SemiBold)
                                    val info = listOfNotNull(s.storeType, s.address).joinToString(" • ")
                                    if (info.isNotEmpty()) Text(info, style = MaterialTheme.typography.bodySmall)
                                    Text("Ditambahkan oleh ${s.createdByName ?: "-"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (owner) {
                                    IconButton(onClick = { editing = s; showForm = true }) { Icon(Icons.Default.Edit, contentDescription = "Ubah toko") }
                                    IconButton(onClick = { toDelete = s }) { Icon(Icons.Default.Delete, contentDescription = "Hapus toko") }
                                }
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah toko") }
        }
    }

    if (showForm) {
        StoreFormDialog(
            initial = editing,
            saving = state.saving,
            onDismiss = { showForm = false },
            onSave = { body -> vm.save(editing?.id, body) { showForm = false } }
        )
    }
    toDelete?.let { s ->
        ConfirmDialog(
            title = "Hapus toko?",
            text = "Toko ${s.name} akan dihapus. Toko yang masih dipakai laporan harga tidak dapat dihapus.",
            confirmLabel = "Hapus",
            onConfirm = { toDelete = null; vm.delete(s.id) },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun StoreFormDialog(initial: Store?, saving: Boolean, onDismiss: () -> Unit, onSave: (StoreBody) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var type by remember { mutableStateOf(initial?.storeType ?: "") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var typeError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Toko" else "Ubah Toko") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FormTextField(name, { name = it; nameError = null }, "Nama toko", error = nameError)
                FormTextField(address, { address = it; addressError = null }, "Alamat (opsional)", error = addressError)
                FormTextField(type, { type = it; typeError = null }, "Jenis toko, mis. Minimarket (opsional)", error = typeError)
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    nameError = when {
                        name.trim().isEmpty() -> "Nama toko wajib diisi"
                        name.trim().length > 120 -> "Nama toko maksimal 120 karakter"
                        else -> null
                    }
                    addressError = if (address.trim().length > 255) "Alamat maksimal 255 karakter" else null
                    typeError = if (type.trim().length > 50) "Jenis toko maksimal 50 karakter" else null
                    if (nameError == null && addressError == null && typeError == null) {
                        onSave(StoreBody(name.trim(), address.trim().ifBlank { null }, type.trim().ifBlank { null }))
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
