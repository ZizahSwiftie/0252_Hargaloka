package com.example.hargaloka.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

// Membuat ViewModel dengan parameter (repository, id produk, dst.)
@Suppress("UNCHECKED_CAST")
fun <T : ViewModel> vmFactory(create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        override fun <V : ViewModel> create(modelClass: Class<V>): V = create() as V
    }
