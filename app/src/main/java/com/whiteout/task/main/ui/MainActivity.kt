package com.whiteout.task.main.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.whiteout.task.core.navigation.AppNavHost
import com.whiteout.task.ui.theme.Whiteout_taskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Whiteout_taskTheme() {
                AppNavHost()
            }
        }
    }
}