package com.example.hargaloka

import android.app.Application
import android.content.Context
import com.example.hargaloka.data.local.TokenStore
import com.example.hargaloka.data.remote.NetworkModule
import com.example.hargaloka.data.repository.HargalokaRepository
import com.example.hargaloka.util.PhotoStore
import kotlinx.coroutines.flow.MutableSharedFlow

// Wadah objek bersama (token store, repository, penyimpan foto)
class AppContainer(context: Context) {
    val tokenStore = TokenStore(context)
    val photoStore = PhotoStore(context)

    // Diisi saat refresh token gagal -> UI kembali ke layar Login (REQ-AUT-07)
    val sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val network = NetworkModule(tokenStore) { sessionExpired.tryEmit(Unit) }
    val repository = HargalokaRepository(network.api, tokenStore)
}

class HargalokaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(applicationContext)
    }
}
