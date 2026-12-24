package com.example.hargaloka.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hargaloka.data.model.CategoryDto
import com.example.hargaloka.data.model.ProductDto
import com.example.hargaloka.data.model.UserDto
import com.example.hargaloka.ui.viewmodel.ProductUiState
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.hargaloka.R

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    user: UserDto?,
    productState: ProductUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (Int?) -> Unit,
    onProductClick: (ProductDto) -> Unit,
    onWatchlistClick: () -> Unit,
    onCreateProduct: (name: String, brand: String?, sizeLabel: String?, categoryId: Int, onSuccess: () -> Unit) -> Unit,
    onCreateStore: (name: String, address: String?, onSuccess: () -> Unit) -> Unit,
    onLogoutClick: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hargalokalogo),
                            contentDescription = "Logo Hargaloka",
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.CenterStart, // <-- ini yang bikin logo rata kiri sejajar "Halo"
                            modifier = Modifier
                                .width(150.dp)
                                .height(36.dp)
                        )
                        Text(
                            text = "Halo, ${user?.name ?: "Pengguna"}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onWatchlistClick) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Watchlist"
                        )
                    }
                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tambah") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Bar
            OutlinedTextField(
                value = productState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari beras, minyak, gula...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Kategori (otomatis turun baris jika penuh, tidak kepotong)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                FilterChip(
                    selected = productState.selectedCategoryId == null,
                    onClick = { onCategorySelect(null) },
                    label = { Text("Semua") }
                )
                productState.categories.forEach { category ->
                    FilterChip(
                        selected = productState.selectedCategoryId == category.id,
                        onClick = { onCategorySelect(category.id) },
                        label = { Text(category.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (productState.errorMessage != null) {
                Text(
                    text = productState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Daftar Produk
            when {
                productState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                productState.products.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Belum ada produk ditemukan.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f), // <-- tambahkan ini agar area scroll pas mengisi sisa layar
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp)
                    ) {
                        items(productState.products) { product ->
                            ProductCard(
                                product = product,
                                onClick = { onProductClick(product) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddProductOrStoreDialog(
            categories = productState.categories,
            isLoading = productState.isLoading,
            onDismiss = { showAddDialog = false },
            onSubmitProduct = { name, brand, sizeLabel, categoryId ->
                onCreateProduct(name, brand, sizeLabel, categoryId) {
                    showAddDialog = false
                }
            },
            onSubmitStore = { name, address ->
                onCreateStore(name, address) {
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
private fun ProductCard(
    product: ProductDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    val subtitle = buildString {
                        append(product.category_name ?: "Umum")
                        if (!product.brand.isNullOrBlank()) {
                            append(" • ${product.brand}")
                        }
                        if (!product.size_label.isNullOrBlank()) {
                            append(" • ${product.size_label}")
                        }
                    }
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (product.lowest_price != null) {
                    Text(
                        text = formatRupiah(product.lowest_price),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (product.report_count != null && product.report_count > 0) {
                    "${product.report_count} laporan harga tersedia"
                } else {
                    "Belum ada laporan harga"
                },
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddProductOrStoreDialog(
    categories: List<CategoryDto>,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSubmitProduct: (name: String, brand: String?, sizeLabel: String?, categoryId: Int) -> Unit,
    onSubmitStore: (name: String, address: String?) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Produk, 1 = Toko

    // State Form Produk
    var productName by remember { mutableStateOf("") }
    var productBrand by remember { mutableStateOf("") }
    var productSize by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull()) }
    var categoryExpanded by remember { mutableStateOf(false) }

    // State Form Toko
    var storeName by remember { mutableStateOf("") }
    var storeAddress by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(if (selectedTab == 0) "Tambah Produk Baru" else "Tambah Toko Baru")
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        label = { Text("Produk") }
                    )
                    FilterChip(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        label = { Text("Toko") }
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (selectedTab == 0) {
                    OutlinedTextField(
                        value = productName,
                        onValueChange = { productName = it },
                        label = { Text("Nama Produk *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = productBrand,
                        onValueChange = { productBrand = it },
                        label = { Text("Merek (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = productSize,
                        onValueChange = { productSize = it },
                        label = { Text("Ukuran (cth: 1 kg, 2 liter)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.name ?: "Pilih Kategori",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Kategori *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        selectedCategory = cat
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Nama Toko *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = storeAddress,
                        onValueChange = { storeAddress = it },
                        label = { Text("Alamat (opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedTab == 0) {
                        val catId = selectedCategory?.id
                        if (productName.isNotBlank() && catId != null) {
                            onSubmitProduct(productName.trim(), productBrand.trim(), productSize.trim(), catId)
                        }
                    } else {
                        if (storeName.isNotBlank()) {
                            onSubmitStore(storeName.trim(), storeAddress.trim())
                        }
                    }
                },
                enabled = !isLoading && if (selectedTab == 0) {
                    productName.isNotBlank() && selectedCategory != null
                } else {
                    storeName.isNotBlank()
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

fun formatRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    format.maximumFractionDigits = 0
    return format.format(value)
}