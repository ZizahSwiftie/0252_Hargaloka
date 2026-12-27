package com.example.hargaloka.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hargaloka.AppContainer
import com.example.hargaloka.ui.components.ConfirmDialog
import com.example.hargaloka.ui.components.ScreenTopBar
import com.example.hargaloka.ui.theme.GreenContainer
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.viewmodel.ProfileViewModel

// SCR-10 Profil: data akun, menuju Kelola Toko / Kategori, dan Logout
@Composable
fun ProfileScreen(container: AppContainer, onStores: () -> Unit, onCategories: () -> Unit, onLoggedOut: () -> Unit) {
    val vm: ProfileViewModel = viewModel(factory = vmFactory { ProfileViewModel(container.repository, container.tokenStore) })
    val state by vm.state.collectAsState()
    var confirmLogout by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Profil")
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = GreenContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text(state.name.ifBlank { "-" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(state.email.ifBlank { "-" })
                    state.error?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
                }
            }
            MenuCard("Kelola Toko", "Lihat, tambah, ubah, dan hapus toko", onStores)
            MenuCard("Kelola Kategori", "Lihat, tambah, ubah, dan hapus kategori", onCategories)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) { Text("Keluar") }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Keluar dari akun?",
            text = "Anda perlu login kembali untuk memakai aplikasi.",
            confirmLabel = "Keluar",
            onConfirm = {
                confirmLogout = false
                vm.logout(onLoggedOut)
            },
            onDismiss = { confirmLogout = false }
        )
    }
}

@Composable
private fun MenuCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
