package com.example.hargaloka.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.hargaloka.data.remote.Category
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.ProductBody
import com.example.hargaloka.ui.components.DropdownField
import com.example.hargaloka.ui.components.FormTextField

// Form tambah/ubah produk berbentuk dialog (SCR-03 / SCR-04)
@Composable
fun ProductFormDialog(
    initial: Product?,
    categories: List<Category>,
    saving: Boolean,
    onDismiss: () -> Unit,
    onSave: (ProductBody) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var brand by remember { mutableStateOf(initial?.brand ?: "") }
    var size by remember { mutableStateOf(initial?.sizeLabel ?: "") }
    var category by remember { mutableStateOf(categories.firstOrNull { it.id == initial?.categoryId }) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Produk" else "Ubah Produk") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FormTextField(name, { name = it; nameError = null }, "Nama produk", error = nameError)
                FormTextField(brand, { brand = it }, "Merek (opsional)")
                FormTextField(size, { size = it }, "Ukuran, mis. 1 kg (opsional)")
                DropdownField(
                    label = "Kategori",
                    options = categories,
                    selected = category,
                    optionLabel = { it.name },
                    onSelect = { category = it; categoryError = null },
                    error = categoryError ?: if (categories.isEmpty()) "Belum ada kategori. Tambahkan lewat Profil > Kelola Kategori." else null
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    val trimmed = name.trim()
                    nameError = when {
                        trimmed.isEmpty() -> "Nama produk wajib diisi"
                        trimmed.length > 120 -> "Nama produk maksimal 120 karakter"
                        else -> null
                    }
                    categoryError = if (category == null) "Kategori wajib dipilih" else null
                    val selected = category
                    if (nameError == null && selected != null) {
                        onSave(ProductBody(trimmed, brand.trim().ifBlank { null }, size.trim().ifBlank { null }, selected.id))
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
