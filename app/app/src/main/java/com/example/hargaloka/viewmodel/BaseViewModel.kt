package com.example.hargaloka.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Dasar semua ViewModel: menyediakan "messages" untuk ditampilkan sebagai snackbar
open class BaseViewModel : ViewModel() {
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    protected fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }
}
