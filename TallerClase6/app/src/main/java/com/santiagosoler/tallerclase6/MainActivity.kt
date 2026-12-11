package com.santiagosoler.tallerclase6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.santiagosoler.tallerclase6.navigation.AppNavigation
import com.santiagosoler.tallerclase6.ui.theme.TallerClase6Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TallerClase6Theme {
                AppNavigation()
            }
        }
    }
}
