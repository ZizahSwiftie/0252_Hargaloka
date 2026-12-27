package com.example.hargaloka.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.hargaloka.data.remote.PriceRow
import com.example.hargaloka.ui.components.CenterMessage
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.ConfirmDialog
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.components.TargetPriceDialog
import com.example.hargaloka.ui.theme.GreenContainer
import com.example.hargaloka.ui.theme.PriceGreen
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.util.formatDate
import com.example.hargaloka.util.formatRupiah
import com.example.hargaloka.viewmodel.ProductDetailViewModel

// SCR-04 Detail Produk: harga terbaru per toko (termurah di atas), lapor harga, pantau harga
@Composable
fun ProductDetailScreen(
    container: AppContainer,
    productId: Int,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onReport: (Int) -> Unit
) {
    val vm: ProductDetailViewModel = viewModel(
        key = "product_$productId",
        factory = vmFactory { ProductDetailViewModel(container.repository, productId) }
    )
    val state by vm.state.collectAsState()
    val userId by container.tokenStore.userId.collectAsState(initial = null)
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showWatch by remember { mutableStateOf(false) }
    CollectMessages(vm.messages, snackbar)

    val product = state.product
    val isOwner = product != null && userId != null && product.createdBy == userId

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Detail Produk", onBack = onBack) {
            if (isOwner) {
                IconButton(onClick = { showEdit = true }) { Icon(Icons.Default.Edit, contentDescription = "Ubah produk") }
                IconButton(onClick = { showDelete = true }) { Icon(Icons.Default.Delete, contentDescription = "Hapus produk") }
            }
        }
        if (product == null) {
            if (state.loading) CenterMessage("Memuat...") else CenterMessage(state.error ?: "Produk tidak ditemukan", "Coba lagi", vm::load)
        } else {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = GreenContainer)) {
                        Column(Modifier.padding(14.dp)) {
                            Text(product.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            val info = listOfNotNull(product.brand, product.sizeLabel, product.categoryName).joinToString(" • ")
                            if (info.isNotEmpty()) Text(info)
                            Text("Ditambahkan oleh ${product.createdByName ?: "-"}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onReport(product.id) }, modifier = Modifier.weight(1f)) { Text("Lapor harga") }
                        OutlinedButton(onClick = { showWatch = true }, modifier = Modifier.weight(1f)) { Text("Pantau harga") }
                    }
                }
                item {
                    Text("Harga terbaru per toko", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                if (state.prices.isEmpty()) {
                    item {
                        Text(
                            "Belum ada laporan harga untuk produk ini. Jadilah yang pertama melaporkan.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val cheapest = state.prices.first().price
                    items(state.prices, key = { it.reportId }) { row -> PriceRowCard(row, row.price - cheapest) }
                }
            }
        }
    }

    if (showEdit && product != null) {
        ProductFormDialog(
            initial = product,
            categories = state.categories,
            saving = state.saving,
            onDismiss = { showEdit = false },
            onSave = { body -> vm.updateProduct(body) { showEdit = false } }
        )
    }
    if (showDelete) {
        ConfirmDialog(
            title = "Hapus produk?",
            text = "Produk yang masih dipakai laporan harga atau watchlist tidak dapat dihapus.",
            confirmLabel = "Hapus",
            onConfirm = {
                showDelete = false
                vm.deleteProduct { onBack() }
            },
            onDismiss = { showDelete = false }
        )
    }
    if (showWatch && product != null) {
        TargetPriceDialog(
            title = "Pantau harga",
            productName = product.name,
            initial = null,
            saving = false,
            onDismiss = { showWatch = false },
            onSave = { target -> vm.addToWatchlist(target) { showWatch = false } }
        )
    }
}

@Composable
private fun PriceRowCard(row: PriceRow, diff: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(row.storeName, fontWeight = FontWeight.SemiBold)
                    if (row.isCheapest) {
                        Surface(color = PriceGreen, shape = MaterialTheme.shapes.small) {
                            Text("Termurah", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Text(
                    "${formatDate(row.reportedAt)} • oleh ${row.reporterName ?: "-"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!row.note.isNullOrBlank()) Text(row.note, style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRupiah(row.price), fontWeight = FontWeight.Bold, color = if (row.isCheapest) PriceGreen else MaterialTheme.colorScheme.onSurface)
                if (diff > 0) Text("+${formatRupiah(diff)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
