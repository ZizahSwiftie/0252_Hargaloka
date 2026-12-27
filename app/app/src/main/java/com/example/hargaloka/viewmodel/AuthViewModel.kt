package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.local.TokenStore
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(val loading: Boolean = false, val error: String? = null)

// Login dan Register (SCR-01, SCR-02)
class AuthViewModel(private val repo: HargalokaRepository) : BaseViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            repo.login(email.trim(), password).fold(
                onSuccess = {
                    _state.value = AuthUiState()
                    onSuccess()
                },
                onFailure = { e -> _state.value = AuthUiState(error = e.message) }
            )
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            repo.register(name.trim(), email.trim(), password).fold(
                onSuccess = {
                    _state.value = AuthUiState()
                    onSuccess()
                },
                onFailure = { e -> _state.value = AuthUiState(error = e.message) }
            )
        }
    }
}

// Pengecekan sesi saat aplikasi dibuka (REQ-AUT-08)
suspend fun hasSession(tokenStore: TokenStore): Boolean = tokenStore.getAccessToken() != null
