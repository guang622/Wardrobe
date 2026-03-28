package com.looklog.wardrobe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.looklog.wardrobe.ui.navigation.LookLogNavGraph
import com.looklog.wardrobe.ui.theme.LookLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LookLogTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LookLogNavGraph()
                }
            }
        }
    }
}
