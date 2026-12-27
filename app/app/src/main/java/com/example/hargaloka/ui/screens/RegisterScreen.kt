package com.example.hargaloka.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hargaloka.AppContainer
import com.example.hargaloka.ui.components.FormTextField
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.viewmodel.AuthViewModel

// SCR-02 Register (REQ-AUT-02: nama wajib, email valid, password minimal 8 karakter, konfirmasi sama)
@Composable
fun RegisterScreen(container: AppContainer, onBack: () -> Unit, onRegistered: () -> Unit) {
    val vm: AuthViewModel = viewModel(factory = vmFactory { AuthViewModel(container.repository) })
    val state by vm.state.collectAsState()
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Buat Akun", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(16.dp))
            FormTextField(name, { name = it; nameError = null; vm.clearError() }, "Nama lengkap", error = nameError)
            FormTextField(email, { email = it; emailError = null; vm.clearError() }, "Email", error = emailError, keyboardType = KeyboardType.Email)
            FormTextField(
                password, { password = it; passError = null; vm.clearError() }, "Password (minimal 8 karakter)",
                error = passError, keyboardType = KeyboardType.Password, visualTransformation = PasswordVisualTransformation()
            )
            FormTextField(
                confirm, { confirm = it; confirmError = null; vm.clearError() }, "Konfirmasi password",
                error = confirmError, keyboardType = KeyboardType.Password, visualTransformation = PasswordVisualTransformation()
            )
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth()) }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    nameError = if (name.isNotBlank()) null else "Nama wajib diisi"
                    emailError = if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null else "Format email tidak valid"
                    passError = if (password.length >= 8) null else "Password minimal 8 karakter"
                    confirmError = if (confirm == password) null else "Konfirmasi password tidak sama"
                    if (listOf(nameError, emailError, passError, confirmError).all { it == null }) {
                        vm.register(name, email, password, onRegistered)
                    }
                },
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Daftar")
            }
            TextButton(onClick = onBack) { Text("Sudah punya akun? Masuk") }
        }
    }
}
