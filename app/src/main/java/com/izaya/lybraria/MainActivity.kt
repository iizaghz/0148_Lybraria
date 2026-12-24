package com.izaya.lybraria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.izaya.lybraria.ui.theme.LybrariaTheme
import com.izaya.lybraria.uicontroller.route.LybrariaApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LybrariaTheme {
                LybrariaApp()
            }
        }
    }
}
