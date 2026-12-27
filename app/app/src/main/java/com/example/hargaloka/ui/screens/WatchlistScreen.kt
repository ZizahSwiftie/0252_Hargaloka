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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hargaloka.AppContainer
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.Watch
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.ConfirmDialog
import com.example.hargaloka.ui.components.DropdownField
import com.example.hargaloka.ui.components.FormTextField
import com.example.hargaloka.ui.components.ListStateContent
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.components.SearchField
import com.example.hargaloka.ui.components.TargetPriceDialog
import com.example.hargaloka.ui.theme.PriceGreen
import com.example.hargaloka.ui.theme.WarningOrange
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.util.formatRupiah
import com.example.hargaloka.viewmodel.WatchlistViewModel

// SCR-09 Watchlist: pantauan milik sendiri, target harga, status tercapai/belum
@Composable
fun WatchlistScreen(container: AppContainer, snackbar: SnackbarHostState) {
    val vm: WatchlistViewModel = viewModel(factory = vmFactory { WatchlistViewModel(container.repository) })
    val state by vm.state.collectAsState()
    var editing by remember { mutableStateOf<Watch?>(null) }
    var toDelete by remember { mutableStateOf<Watch?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    CollectMessages(vm.messages, snackbar)

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Watchlist")
        SearchField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            placeholder = "Cari produk pantauan",
            modifier = Modifier.fillMaxWidth().padding(12.dp)
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ListStateContent(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                emptyText = "Belum ada produk yang dipantau. Tekan tombol + atau gunakan \"Pantau harga\" di Detail Produk.",
                onRetry = vm::load
            ) {
                LazyColumn(contentPadding = PaddingValues(12.dp, 0.dp, 12.dp, 88.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.items, key = { it.id }) { w ->
                        Card(
                            Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(w.productName, fontWeight = FontWeight.SemiBold)
                                    Text("Target: ${formatRupiah(w.targetPrice)}", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        if (w.cheapestPrice != null) "Termurah saat ini: ${formatRupiah(w.cheapestPrice)} di ${w.cheapestStore ?: "-"}"
                                        else "Belum ada laporan harga",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Surface(
                                        color = if (w.targetReached) PriceGreen else WarningOrange,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.padding(top = 4.dp)
                                    ) {
                                        Text(
                                            if (w.targetReached) "Target tercapai" else "Belum tercapai",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { editing = w }) { Icon(Icons.Default.Edit, contentDescription = "Ubah target") }
                                IconButton(onClick = { toDelete = w }) { Icon(Icons.Default.Delete, contentDescription = "Hentikan pantauan") }
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { showAdd = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah pantauan") }
        }
    }

    editing?.let { w ->
        TargetPriceDialog(
            title = "Ubah target harga",
            productName = w.productName,
            initial = w.targetPrice,
            saving = state.saving,
            onDismiss = { editing = null },
            onSave = { target -> vm.updateTarget(w.id, target) { editing = null } }
        )
    }
    toDelete?.let { w ->
        ConfirmDialog(
            title = "Hentikan pantauan?",
            text = "${w.productName} akan dihapus dari watchlist.",
            confirmLabel = "Hentikan",
            onConfirm = { toDelete = null; vm.delete(w.id) },
            onDismiss = { toDelete = null }
        )
    }
    if (showAdd) {
        AddWatchDialog(
            products = state.products,
            saving = state.saving,
            onDismiss = { showAdd = false },
            onSave = { product, target -> vm.add(product.id, target) { showAdd = false } }
        )
    }
}

@Composable
private fun AddWatchDialog(
    products: List<Product>,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Product, Int) -> Unit
) {
    var product by remember { mutableStateOf<Product?>(null) }
    var target by remember { mutableStateOf("") }
    var productError by remember { mutableStateOf<String?>(null) }
    var targetError by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Pantauan") },
        text = {
            Column {
                DropdownField(
                    label = "Produk",
                    options = products,
                    selected = product,
                    optionLabel = { p -> listOfNotNull(p.name, p.brand, p.sizeLabel).joinToString(" ") },
                    onSelect = { product = it; productError = null },
                    error = productError
                )
                FormTextField(
                    value = target,
                    onValueChange = { v -> if (v.length <= 9 && v.all { it.isDigit() }) { target = v; targetError = null } },
                    label = "Target harga (Rp)",
                    error = targetError,
                    keyboardType = KeyboardType.Number
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    productError = if (product == null) "Produk wajib dipilih" else null
                    val value = target.toIntOrNull()
                    targetError = if (value == null || value <= 0) "Target harga harus berupa bilangan bulat lebih dari 0" else null
                    val p = product
                    if (p != null && value != null && targetError == null) onSave(p, value)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
