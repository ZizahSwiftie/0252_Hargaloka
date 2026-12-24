package com.example.hargaloka.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hargaloka.data.local.LocalImageHelper
import com.example.hargaloka.data.model.PriceReportDto
import com.example.hargaloka.data.model.StoreDto
import com.example.hargaloka.ui.viewmodel.ProductUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productState: ProductUiState,
    onBackClick: () -> Unit,
    onToggleWatchlist: (Int) -> Unit,
    onSubmitReport: (productId: Int, storeId: Int, price: Double, onSuccess: () -> Unit) -> Unit
) {
    val product = productState.selectedProduct
    var showReportDialog by remember { mutableStateOf(false) }
    val isSaved = product != null && productState.watchlist.any { it.product_id == product.id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(product?.name ?: "Detail Produk") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (product != null) {
                        IconButton(onClick = { onToggleWatchlist(product.id) }) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Simpan ke Watchlist",
                                tint = if (isSaved) MaterialTheme.colorScheme.error else LocalContentColor.current
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (product != null) {
                ExtendedFloatingActionButton(
                    onClick = { showReportDialog = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Lapor Harga") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            if (product != null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(product.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        val detailSubtitle = buildString {
                            append(product.category_name ?: "Umum")
                            if (!product.brand.isNullOrBlank()) {
                                append(" • ${product.brand}")
                            }
                            append(" • Ukuran: ${product.size_label ?: "-"}")
                        }
                        Text(
                            text = detailSubtitle,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (product.lowest_price != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Harga Termurah: ${formatRupiah(product.lowest_price)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Perbandingan Harga di Toko",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (productState.priceReports.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada laporan harga. Jadilah yang pertama!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(productState.priceReports) { report ->
                            PriceReportCard(report)
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog && product != null) {
        ReportPriceDialog(
            stores = productState.stores,
            isLoading = productState.isLoading,
            onDismiss = { showReportDialog = false },
            onSubmit = { storeId, price ->
                onSubmitReport(product.id, storeId, price) {
                    showReportDialog = false
                }
            }
        )
    }
}

@Composable
private fun PriceReportCard(report: PriceReportDto) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.store_name ?: "Toko #${report.store_id}",
                    fontWeight = FontWeight.Bold
                )
                if (!report.store_address.isNullOrBlank()) {
                    Text(
                        text = report.store_address,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Dilaporkan oleh ${report.user_name ?: "Anonim"}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formatRupiah(report.price),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportPriceDialog(
    stores: List<StoreDto>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (storeId: Int, price: Double) -> Unit
) {
    val context = LocalContext.current
    var selectedStore by remember { mutableStateOf(stores.firstOrNull()) }
    var expanded by remember { mutableStateOf(false) }
    var priceText by remember { mutableStateOf("") }
    var selectedPhotoPath by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = LocalImageHelper.saveImageToInternalStorage(context, it)
            selectedPhotoPath = savedPath
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Lapor Harga Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedStore?.name ?: "Pilih Toko",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Toko") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        stores.forEach { store ->
                            DropdownMenuItem(
                                text = { Text(store.name) },
                                onClick = {
                                    selectedStore = store
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { galleryLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (selectedPhotoPath != null) "Foto Bukti Terpilih ✓"
                        else "Pilih Foto Bukti (Opsional)"
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    val storeId = selectedStore?.id
                    if (price != null && price > 0 && storeId != null) {
                        onSubmit(storeId, price)
                    }
                },
                enabled = !isLoading && selectedStore != null && priceText.isNotBlank()
            ) {
                Text("Kirim")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}