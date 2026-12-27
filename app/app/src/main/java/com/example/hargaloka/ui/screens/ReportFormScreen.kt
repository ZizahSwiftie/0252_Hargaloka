package com.example.hargaloka.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.example.hargaloka.AppContainer
import com.example.hargaloka.data.remote.Product
import com.example.hargaloka.data.remote.Store
import com.example.hargaloka.ui.components.CenterMessage
import com.example.hargaloka.ui.components.CollectMessages
import com.example.hargaloka.ui.components.DropdownField
import com.example.hargaloka.ui.components.FormTextField
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.viewmodel.ReportFormViewModel

// SCR-06 Form Laporan: tambah atau ubah laporan harga + foto bukti (kamera atau galeri)
@Composable
fun ReportFormScreen(
    container: AppContainer,
    reportId: Int,
    presetProductId: Int?,
    snackbar: SnackbarHostState,
    onBack: () -> Unit
) {
    val vm: ReportFormViewModel = viewModel(
        key = "report_form_$reportId",
        factory = vmFactory { ReportFormViewModel(container.repository, reportId) }
    )
    val state by vm.state.collectAsState()
    val userId by container.tokenStore.userId.collectAsState(initial = null)
    val context = LocalContext.current
    val isEdit = reportId >= 0
    val scope = rememberCoroutineScope()
    CollectMessages(vm.messages, snackbar)

    var product by remember { mutableStateOf<Product?>(null) }
    var store by remember { mutableStateOf<Store?>(null) }
    var priceText by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }
    var productError by remember { mutableStateOf<String?>(null) }
    var storeError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var noteError by remember { mutableStateOf<String?>(null) }

    // Foto: pendingUri = foto baru yang dipilih, removePhoto = hapus foto lama
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var removePhoto by remember { mutableStateOf(false) }
    val hasExistingPhoto = isEdit && container.photoStore.exists(reportId)

    LaunchedEffect(state.loading) {
        if (!state.loading && !initialized) {
            val r = state.report
            if (r != null) {
                product = state.products.firstOrNull { it.id == r.productId }
                store = state.stores.firstOrNull { it.id == r.storeId }
                priceText = r.price.toString()
                note = r.note ?: ""
            } else if (presetProductId != null) {
                product = state.products.firstOrNull { it.id == presetProductId }
            }
            initialized = true
        }
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) {
            pendingUri = cameraUri
            removePhoto = false
        }
    }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val uri = container.photoStore.newCameraUri()
            cameraUri = uri
            takePicture.launch(uri)
        } else {
            scope.launch { snackbar.showSnackbar("Izin kamera ditolak. Gunakan tombol Galeri atau aktifkan izin di Pengaturan.") }
        }
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            pendingUri = uri
            removePhoto = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar(if (isEdit) "Ubah Laporan" else "Lapor Harga", onBack = onBack)
        when {
            state.loading -> CenterMessage("Memuat...")
            state.error != null && state.products.isEmpty() && state.stores.isEmpty() -> CenterMessage(state.error!!, "Coba lagi", vm::load)
            isEdit && state.report != null && userId != null && state.report!!.userId != userId ->
                CenterMessage("Anda bukan pembuat laporan ini, sehingga tidak dapat mengubahnya.")
            else -> Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DropdownField(
                    label = "Produk",
                    options = state.products,
                    selected = product,
                    optionLabel = { p -> listOfNotNull(p.name, p.brand, p.sizeLabel).joinToString(" ") },
                    onSelect = { product = it; productError = null },
                    error = productError ?: if (state.products.isEmpty()) "Belum ada produk. Tambahkan dulu di Beranda." else null
                )
                DropdownField(
                    label = "Toko",
                    options = state.stores,
                    selected = store,
                    optionLabel = { it.name },
                    onSelect = { store = it; storeError = null },
                    error = storeError ?: if (state.stores.isEmpty()) "Belum ada toko. Tambahkan lewat Profil > Kelola Toko." else null
                )
                FormTextField(
                    value = priceText,
                    onValueChange = { v -> if (v.length <= 9 && v.all { it.isDigit() }) { priceText = v; priceError = null } },
                    label = "Harga (Rp)",
                    error = priceError,
                    keyboardType = KeyboardType.Number
                )
                FormTextField(
                    value = note,
                    onValueChange = { note = it; noteError = null },
                    label = "Catatan (opsional, maks. 255 karakter)",
                    error = noteError,
                    singleLine = false
                )

                Spacer(Modifier.height(8.dp))
                Text("Foto bukti (opsional)", style = MaterialTheme.typography.titleSmall)
                val previewModel: Any? = when {
                    pendingUri != null -> pendingUri
                    hasExistingPhoto && !removePhoto -> container.photoStore.fileFor(reportId)
                    else -> null
                }
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "Pratinjau foto bukti",
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { cameraPermission.launch(Manifest.permission.CAMERA) }) { Text("Kamera") }
                    OutlinedButton(
                        onClick = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    ) { Text("Galeri") }
                    if (previewModel != null) {
                        TextButton(onClick = { pendingUri = null; removePhoto = true }) { Text("Hapus foto") }
                    }
                }
                Text(
                    "Foto disimpan di perangkat ini saja dan tidak diunggah ke server.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    enabled = !state.saving,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        productError = if (product == null) "Produk wajib dipilih" else null
                        storeError = if (store == null) "Toko wajib dipilih" else null
                        val price = priceText.toIntOrNull()
                        priceError = if (price == null || price <= 0) "Harga harus berupa bilangan bulat lebih dari 0" else null
                        noteError = if (note.trim().length > 255) "Catatan maksimal 255 karakter" else null
                        val p = product
                        val s = store
                        if (p != null && s != null && price != null && priceError == null && noteError == null) {
                            vm.save(p.id, s.id, price, note.trim().ifBlank { null }) { savedId ->
                                // Kaitkan foto dengan ID laporan (REQ-FOT-02, REQ-FOT-04)
                                val newPhoto = pendingUri
                                if (newPhoto != null) {
                                    container.photoStore.save(newPhoto, savedId)
                                } else if (removePhoto) {
                                    container.photoStore.delete(savedId)
                                }
                                onBack()
                            }
                        }
                    }
                ) {
                    if (state.saving) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Simpan")
                }
            }
        }
    }
}
