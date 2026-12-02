package com.dam.showstream

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dam.showstream.ui.ShowStreamTheme
import com.dam.showstream.ui.ShowStreamGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ShowStreamApplication).container
        setContent { ShowStreamTheme { ShowStreamGraph(container) } }
    }
}
