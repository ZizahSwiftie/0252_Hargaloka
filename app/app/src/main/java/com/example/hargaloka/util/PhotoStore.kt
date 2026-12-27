package com.example.hargaloka.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Foto bukti disimpan di penyimpanan internal aplikasi (folder bukti_harga) dan TIDAK diunggah ke server
// (REQ-FOT-02, REQ-FOT-06). Nama file: laporan_<id>.jpg
class PhotoStore(private val context: Context) {

    private val dir: File
        get() = File(context.filesDir, "bukti_harga").apply { if (!exists()) mkdirs() }

    fun fileFor(reportId: Int): File = File(dir, "laporan_$reportId.jpg")

    fun exists(reportId: Int): Boolean = fileFor(reportId).exists()

    // Salin foto (dari kamera atau galeri) ke penyimpanan internal; file lama ikut tertimpa (REQ-FOT-04)
    fun save(source: Uri, reportId: Int): Boolean {
        val target = fileFor(reportId)
        return try {
            val input = context.contentResolver.openInputStream(source) ?: return false
            input.use { inp ->
                target.outputStream().use { out -> inp.copyTo(out) }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun delete(reportId: Int) {
        val f = fileFor(reportId)
        if (f.exists()) f.delete()
    }

    // Uri tujuan untuk hasil jepretan kamera (file sementara di cache)
    fun newCameraUri(): Uri {
        val folder = File(context.cacheDir, "camera").apply { if (!exists()) mkdirs() }
        val file = File(folder, "foto_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}