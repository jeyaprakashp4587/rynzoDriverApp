package com.example.rynzodriver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.rynzodriver.ui.navigation.RootNavGraph
import com.example.rynzodriver.ui.theme.RynzoDriverTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RynzoDriverTheme {
                RootNavGraph()
            }
        }
    }
}
