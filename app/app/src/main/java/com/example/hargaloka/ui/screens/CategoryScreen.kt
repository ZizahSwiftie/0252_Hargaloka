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
import com.example.hargaloka.data.remote.Category
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.ConfirmDialog
import com.example.hargaloka.ui.components.FormTextField
import com.example.hargaloka.ui.components.ListStateContent
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.components.SearchField
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.viewmodel.CategoryViewModel

// SCR-08 Daftar Kategori: CRUDS kategori (form berupa dialog); ubah/hapus hanya untuk pembuat
@Composable
fun CategoryScreen(container: AppContainer, snackbar: SnackbarHostState, onBack: () -> Unit) {
    val vm: CategoryViewModel = viewModel(factory = vmFactory { CategoryViewModel(container.repository) })
    val state by vm.state.collectAsState()
    val userId by container.tokenStore.userId.collectAsState(initial = null)
    var editing by remember { mutableStateOf<Category?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Category?>(null) }
    CollectMessages(vm.messages, snackbar)

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Daftar Kategori", onBack = onBack)
        SearchField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            placeholder = "Cari kategori",
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ListStateContent(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                emptyText = "Belum ada kategori. Tekan tombol + untuk menambahkan.",
                onRetry = vm::load
            ) {
                LazyColumn(contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { c ->
                        val owner = userId != null && c.createdBy == userId
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(c.name, fontWeight = FontWeight.SemiBold)
                                    Text("Ditambahkan oleh ${c.createdByName ?: "-"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (owner) {
                                    IconButton(onClick = { editing = c; showForm = true }) { Icon(Icons.Default.Edit, contentDescription = "Ubah kategori") }
                                    IconButton(onClick = { toDelete = c }) { Icon(Icons.Default.Delete, contentDescription = "Hapus kategori") }
                                }
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { editing = null; showForm = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah kategori") }
        }
    }

    if (showForm) {
        CategoryFormDialog(
            initial = editing,
            saving = state.saving,
            onDismiss = { showForm = false },
            onSave = { name -> vm.save(editing?.id, name) { showForm = false } }
        )
    }
    toDelete?.let { c ->
        ConfirmDialog(
            title = "Hapus kategori?",
            text = "Kategori ${c.name} akan dihapus. Kategori yang masih dipakai produk tidak dapat dihapus.",
            confirmLabel = "Hapus",
            onConfirm = { toDelete = null; vm.delete(c.id) },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun CategoryFormDialog(initial: Category?, saving: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori" else "Ubah Kategori") },
        text = { FormTextField(name, { name = it; error = null }, "Nama kategori", error = error) },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    val t = name.trim()
                    error = when {
                        t.isEmpty() -> "Nama kategori wajib diisi"
                        t.length > 80 -> "Nama kategori maksimal 80 karakter"
                        else -> null
                    }
                    if (error == null) onSave(t)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
