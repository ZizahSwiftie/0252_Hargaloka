package com.example.hargaloka

object AppConfig {
    // Emulator Android mengakses komputer lewat 10.0.2.2 (port sesuai PORT di .env backend).
    // HP fisik: ganti dengan IP komputer di Wi-Fi yang sama, misalnya "http://192.168.1.5:3001/api/"
    const val BASE_URL = "http://10.0.2.2:3001/api/"
}
