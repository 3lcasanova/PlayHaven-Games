package com.casanova.playhaven

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.casanova.playhaven.ui.PlayHavenApp
import com.casanova.playhaven.ui.theme.PlayHavenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PlayHavenTheme {
                PlayHavenApp()
            }
        }
    }
}
