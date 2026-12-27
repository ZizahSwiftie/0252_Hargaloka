package com.example.hargaloka.data.repository

import com.example.hargaloka.data.local.TokenStore
import com.example.hargaloka.data.remote.*
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class ApiException(val code: Int, override val message: String) : Exception(message)

// Satu pintu akses data untuk semua ViewModel. Setiap fungsi mengembalikan Result
// sehingga error server (400, 401, 403, 404, 409, 500) tidak membuat aplikasi crash (REQ-ALR-05).
class HargalokaRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Result.failure(ApiException(e.code(), errorMessage(e)))
    } catch (e: SocketTimeoutException) {
        Result.failure(ApiException(0, "Waktu permintaan habis. Coba lagi."))
    } catch (e: IOException) {
        Result.failure(ApiException(0, "Tidak dapat terhubung ke server. Periksa koneksi lalu coba lagi."))
    } catch (e: Exception) {
        Result.failure(ApiException(-1, e.message ?: "Terjadi kesalahan"))
    }

    private fun errorMessage(e: HttpException): String {
        val fromServer = try {
            val raw = e.response()?.errorBody()?.string()
            if (raw.isNullOrBlank()) null else JsonParser.parseString(raw).asJsonObject.get("message")?.asString
        } catch (ex: Exception) {
            null
        }
        if (!fromServer.isNullOrBlank()) return fromServer
        return when (e.code()) {
            400 -> "Data yang dikirim tidak valid"
            401 -> "Sesi berakhir, silakan login kembali"
            403 -> "Anda bukan pemilik data ini"
            404 -> "Data tidak ditemukan"
            409 -> "Data konflik dengan data lain"
            else -> "Terjadi kesalahan server"
        }
    }

    // ---------- Autentikasi ----------
    suspend fun register(name: String, email: String, password: String) =
        call { api.register(RegisterRequest(name, email, password)) }

    suspend fun login(email: String, password: String): Result<User> = call {
        val res = api.login(LoginRequest(email, password))
        tokenStore.saveSession(res.accessToken, res.refreshToken, res.user)
        res.user
    }

    suspend fun me(): Result<User> = call {
        val user = api.me().user
        tokenStore.saveUser(user)
        user
    }

    // Logout: cabut refresh token di server (jika bisa), lalu selalu hapus token lokal (REQ-AUT-09)
    suspend fun logout() {
        try {
            tokenStore.getRefreshToken()?.let { api.logout(RefreshRequest(it)) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // abaikan: token lokal tetap dihapus
        }
        tokenStore.clear()
    }

    // ---------- Kategori ----------
    suspend fun getCategories(q: String? = null) = call { api.getCategories(q?.takeIf { it.isNotBlank() }) }
    suspend fun addCategory(name: String) = call { api.addCategory(CategoryBody(name)) }
    suspend fun updateCategory(id: Int, name: String) = call { api.updateCategory(id, CategoryBody(name)) }
    suspend fun deleteCategory(id: Int) = call { api.deleteCategory(id) }

    // ---------- Toko ----------
    suspend fun getStores(q: String? = null) = call { api.getStores(q?.takeIf { it.isNotBlank() }) }
    suspend fun addStore(body: StoreBody) = call { api.addStore(body) }
    suspend fun updateStore(id: Int, body: StoreBody) = call { api.updateStore(id, body) }
    suspend fun deleteStore(id: Int) = call { api.deleteStore(id) }

    // ---------- Produk ----------
    suspend fun getProducts(q: String? = null, categoryId: Int? = null) =
        call { api.getProducts(q?.takeIf { it.isNotBlank() }, categoryId) }
    suspend fun getProduct(id: Int) = call { api.getProduct(id) }
    suspend fun getPrices(id: Int) = call { api.getPrices(id) }
    suspend fun addProduct(body: ProductBody) = call { api.addProduct(body) }
    suspend fun updateProduct(id: Int, body: ProductBody) = call { api.updateProduct(id, body) }
    suspend fun deleteProduct(id: Int) = call { api.deleteProduct(id) }

    // ---------- Laporan harga ----------
    suspend fun getReports(q: String? = null, mine: Boolean = false) =
        call { api.getReports(q?.takeIf { it.isNotBlank() }, if (mine) true else null) }
    suspend fun getReport(id: Int) = call { api.getReport(id) }
    suspend fun addReport(body: ReportBody) = call { api.addReport(body) }
    suspend fun updateReport(id: Int, body: ReportBody) = call { api.updateReport(id, body) }
    suspend fun deleteReport(id: Int) = call { api.deleteReport(id) }

    // ---------- Watchlist ----------
    suspend fun getWatchlists(q: String? = null) = call { api.getWatchlists(q?.takeIf { it.isNotBlank() }) }
    suspend fun addWatch(productId: Int, target: Int) = call { api.addWatch(WatchCreateBody(productId, target)) }
    suspend fun updateWatch(id: Int, target: Int) = call { api.updateWatch(id, WatchUpdateBody(target)) }
    suspend fun deleteWatch(id: Int) = call { api.deleteWatch(id) }
}
