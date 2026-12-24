package com.example.hargaloka.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.local.TokenManager
import com.example.hargaloka.data.model.LoginRequest
import com.example.hargaloka.data.model.RefreshRequest
import com.example.hargaloka.data.model.RegisterRequest
import com.example.hargaloka.data.model.UserDto
import com.example.hargaloka.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: UserDto? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenManager = TokenManager(application)
    private val api = RetrofitClient.apiService

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            if (!token.isNullOrEmpty()) {
                _uiState.value = _uiState.value.copy(isLoggedIn = true)
                fetchProfile(token)
            }
        }
    }

    private fun fetchProfile(token: String) {
        viewModelScope.launch {
            try {
                val res = api.getMe("Bearer $token")
                if (res.isSuccessful && res.body() != null) {
                    _uiState.value = _uiState.value.copy(currentUser = res.body()!!.user)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, email wajib diisi, dan password minimal 6 karakter."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            try {
                val res = api.register(RegisterRequest(name.trim(), email.trim(), password))
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Registrasi berhasil! Silakan login."
                    )
                    onSuccess()
                } else {
                    val errorText = res.errorBody()?.string()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal (${res.code()}): ${errorText ?: "Terjadi kesalahan"}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server: ${e.localizedMessage}"
                )
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email dan password wajib diisi.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, successMessage = null)
            try {
                val res = api.login(LoginRequest(email.trim(), password))
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    tokenManager.saveTokens(body.accessToken, body.refreshToken)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        currentUser = body.user
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Email atau password salah."
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal terhubung ke server: ${e.localizedMessage}"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val refresh = tokenManager.refreshToken.firstOrNull()
            if (!refresh.isNullOrEmpty()) {
                try {
                    api.logout(RefreshRequest(refresh))
                } catch (_: Exception) {
                }
            }
            tokenManager.clearTokens()
            _uiState.value = AuthUiState(isLoggedIn = false)
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}