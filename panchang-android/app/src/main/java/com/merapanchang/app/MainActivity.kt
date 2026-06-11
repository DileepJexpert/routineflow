package com.merapanchang.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.merapanchang.app.ui.navigation.PanchangNavGraph
import com.merapanchang.app.ui.theme.MeraPanchangTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeraPanchangTheme {
                PanchangNavGraph()
            }
        }
    }
}
