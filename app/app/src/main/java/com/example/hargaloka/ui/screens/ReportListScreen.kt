package com.example.hargaloka.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.hargaloka.AppContainer
import com.example.hargaloka.data.remote.Report
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.ConfirmDialog
import com.example.hargaloka.ui.components.ListStateContent
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.components.SearchField
import com.example.hargaloka.ui.theme.PriceGreen
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.util.formatDate
import com.example.hargaloka.util.formatRupiah
import com.example.hargaloka.viewmodel.ReportViewModel

// SCR-05 Daftar Laporan: daftar, pencarian, filter "Laporan saya", detail (bottom sheet), hapus
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportListScreen(
    container: AppContainer,
    snackbar: SnackbarHostState,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val vm: ReportViewModel = viewModel(factory = vmFactory { ReportViewModel(container.repository) })
    val state by vm.state.collectAsState()
    val userId by container.tokenStore.userId.collectAsState(initial = null)
    var selected by remember { mutableStateOf<Report?>(null) }
    var toDelete by remember { mutableStateOf<Report?>(null) }
    CollectMessages(vm.messages, snackbar)

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Laporan Harga")
        SearchField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            placeholder = "Cari produk atau toko",
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp)
        )
        Row(Modifier.padding(horizontal = 12.dp)) {
            FilterChip(
                selected = state.mineOnly,
                onClick = { vm.onMineChange(!state.mineOnly) },
                label = { Text("Laporan saya") }
            )
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ListStateContent(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                emptyText = if (state.mineOnly) "Anda belum membuat laporan." else "Belum ada laporan harga.",
                onRetry = vm::load
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.items, key = { it.id }) { r -> ReportCard(r) { selected = r } }
                }
            }
            FloatingActionButton(
                onClick = onAdd,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah laporan") }
        }
    }

    val current = selected
    if (current != null) {
        val isOwner = userId != null && current.userId == userId
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(current.productName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(formatRupiah(current.price), style = MaterialTheme.typography.headlineSmall, color = PriceGreen, fontWeight = FontWeight.Bold)
                Text("Toko: ${current.storeName}")
                Text("Tanggal: ${formatDate(current.reportedAt)}")
                Text("Pelapor: ${current.userName ?: "-"}")
                if (!current.note.isNullOrBlank()) Text("Catatan: ${current.note}")
                Spacer(Modifier.height(8.dp))
                // Foto hanya tersimpan di perangkat pembuat laporan (REQ-FOT-03, REQ-FOT-05)
                if (isOwner && container.photoStore.exists(current.id)) {
                    AsyncImage(
                        model = container.photoStore.fileFor(current.id),
                        contentDescription = "Foto bukti harga",
                        modifier = Modifier.fillMaxWidth().height(220.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        "Foto bukti tidak tersedia (foto hanya tersimpan di perangkat pembuat laporan).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isOwner) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { val id = current.id; selected = null; onEdit(id) }, modifier = Modifier.weight(1f)) { Text("Ubah") }
                        OutlinedButton(onClick = { toDelete = current; selected = null }, modifier = Modifier.weight(1f)) { Text("Hapus") }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    toDelete?.let { r ->
        ConfirmDialog(
            title = "Hapus laporan?",
            text = "Laporan harga ${r.productName} di ${r.storeName} akan dihapus.",
            confirmLabel = "Hapus",
            onConfirm = {
                toDelete = null
                vm.delete(r.id) { container.photoStore.delete(r.id) }
            },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun ReportCard(r: Report, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(r.productName, fontWeight = FontWeight.SemiBold)
                Text(r.storeName, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${formatDate(r.reportedAt)} • oleh ${r.userName ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(formatRupiah(r.price), fontWeight = FontWeight.Bold, color = PriceGreen)
        }
    }
}
