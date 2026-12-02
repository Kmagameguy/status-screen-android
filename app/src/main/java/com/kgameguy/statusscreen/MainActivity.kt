package com.kgameguy.statusscreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kgameguy.statusscreen.ui.AppRoot
import com.kgameguy.statusscreen.ui.theme.StatusScreenTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = (application as StatusScreenApp).container.viewModelFactory

        setContent {
            StatusScreenTheme {
                AppRoot(factory)
            }
        }
    }
}
