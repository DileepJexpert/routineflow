package com.dosemate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.dosemate.app.ui.navigation.DoseMateNavGraph
import com.dosemate.app.ui.theme.DoseMateTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            (application as DoseMateApp).alarmScheduler.refresh()
        }
        setContent {
            DoseMateTheme {
                DoseMateNavGraph()
            }
        }
    }
}
