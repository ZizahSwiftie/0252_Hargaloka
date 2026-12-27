package com.example.hargaloka.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.hargaloka.data.local.TokenStore
import com.example.hargaloka.data.repository.HargalokaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ProfileState(val name: String = "", val email: String = "", val loading: Boolean = true, val error: String? = null)

// Profil (SCR-10): data akun dan Logout
class ProfileViewModel(
    private val repo: HargalokaRepository,
    private val tokenStore: TokenStore
) : BaseViewModel() {
    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            // tampilkan data tersimpan dulu, lalu segarkan dari server
            _state.value = ProfileState(
                name = tokenStore.userName.first() ?: "",
                email = tokenStore.userEmail.first() ?: "",
                loading = true
            )
            repo.me().fold(
                onSuccess = { u -> _state.value = ProfileState(name = u.name, email = u.email, loading = false) },
                onFailure = { e -> _state.value = _state.value.copy(loading = false, error = e.message) }
            )
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }
}
