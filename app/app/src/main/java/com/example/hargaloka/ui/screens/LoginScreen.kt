package com.example.hargaloka.ui.screens

import android.util.Patterns
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hargaloka.AppContainer
import com.example.hargaloka.R
import com.example.hargaloka.ui.components.FormTextField
import com.example.hargaloka.ui.vmFactory
import com.example.hargaloka.viewmodel.AuthViewModel

// SCR-01 Login
@Composable
fun LoginScreen(container: AppContainer, onLoggedIn: () -> Unit, onGoRegister: () -> Unit) {
    val vm: AuthViewModel = viewModel(factory = vmFactory { AuthViewModel(container.repository) })
    val state by vm.state.collectAsState()
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hargalokalogo),
                contentDescription = "Logo Hargaloka",
                modifier = Modifier.height(100.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Bandingkan harga pangan, belanja lebih hemat",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            FormTextField(
                value = email,
                onValueChange = { email = it; emailError = null; vm.clearError() },
                label = "Email",
                error = emailError,
                keyboardType = KeyboardType.Email
            )
            FormTextField(
                value = password,
                onValueChange = { password = it; passwordError = null; vm.clearError() },
                label = "Password",
                error = passwordError,
                keyboardType = KeyboardType.Password,
                visualTransformation = PasswordVisualTransformation()
            )
            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    emailError = if (Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) null else "Format email tidak valid"
                    passwordError = if (password.isNotEmpty()) null else "Password wajib diisi"
                    if (emailError == null && passwordError == null) vm.login(email, password, onLoggedIn)
                },
                enabled = !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text("Masuk")
            }
            TextButton(onClick = onGoRegister) { Text("Belum punya akun? Daftar") }
        }
    }
}