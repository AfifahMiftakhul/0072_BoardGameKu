package com.example.a0072_boardgameku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.a0072_boardgameku.ui.theme._0072_BoardGameKuTheme
import com.example.a0072_boardgameku.uicontroller.PetaNavigasi

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            _0072_BoardGameKuTheme {
                PetaNavigasi()
            }
        }
    }
}