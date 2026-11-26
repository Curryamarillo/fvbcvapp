package com.example.fbcvapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fbcvapp.navigation.Navigator
import com.example.fbcvapp.ui.theme.FbcvAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FbcvAppTheme {
                Navigator()
            }
        }
    }
}
