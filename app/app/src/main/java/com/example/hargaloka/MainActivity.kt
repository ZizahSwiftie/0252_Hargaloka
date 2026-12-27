package com.example.hargaloka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.hargaloka.ui.navigation.AppNavigation
import com.example.hargaloka.ui.theme.HargalokaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as HargalokaApp).container
        setContent {
            HargalokaTheme {
                AppNavigation(container)
            }
        }
    }
}
