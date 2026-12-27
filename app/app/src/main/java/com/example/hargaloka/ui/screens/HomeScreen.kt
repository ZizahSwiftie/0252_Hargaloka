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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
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
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.ListStateContent
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.components.SearchField
import com.example.hargaloka.ui.theme.PriceGreen
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.util.formatRupiah
import com.example.hargaloka.viewmodel.HomeViewModel

// SCR-03 Beranda: daftar produk + harga termurah, pencarian, filter kategori, tambah produk
@Composable
fun HomeScreen(container: AppContainer, snackbar: SnackbarHostState, onProductClick: (Int) -> Unit) {
    val vm: HomeViewModel = viewModel(factory = vmFactory { HomeViewModel(container.repository) })
    val state by vm.state.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    CollectMessages(vm.messages, snackbar)

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Hargaloka")
        SearchField(
            value = state.query,
            onValueChange = vm::onQueryChange,
            placeholder = "Cari produk atau merek",
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(selected = state.categoryId == null, onClick = { vm.onCategoryFilter(null) }, label = { Text("Semua") })
            }
            items(state.categories, key = { it.id }) { c ->
                FilterChip(selected = state.categoryId == c.id, onClick = { vm.onCategoryFilter(c.id) }, label = { Text(c.name) })
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            ListStateContent(
                loading = state.loading,
                error = state.error,
                isEmpty = state.products.isEmpty(),
                emptyText = "Belum ada produk. Tekan tombol + untuk menambahkan.",
                onRetry = vm::loadProducts
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.products, key = { it.id }) { p -> ProductCard(p) { onProductClick(p.id) } }
                }
            }
            FloatingActionButton(
                onClick = { showForm = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah produk") }
        }
    }

    if (showForm) {
        ProductFormDialog(
            initial = null,
            categories = state.categories,
            saving = state.saving,
            onDismiss = { showForm = false },
            onSave = { body -> vm.addProduct(body) { showForm = false } }
        )
    }
}

@Composable
fun ProductCard(p: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(p.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            val info = listOfNotNull(p.brand, p.sizeLabel, p.categoryName).joinToString(" • ")
            if (info.isNotEmpty()) Text(info, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            if (p.cheapestPrice != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Termurah", style = MaterialTheme.typography.labelMedium, color = PriceGreen)
                    Text(formatRupiah(p.cheapestPrice), fontWeight = FontWeight.Bold, color = PriceGreen)
                    Text("di ${p.cheapestStore ?: "-"}", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Text("Belum ada laporan harga", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
