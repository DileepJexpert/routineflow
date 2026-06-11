package com.routineflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.routineflow.app.ui.navigation.RoutineFlowNavGraph
import com.routineflow.app.ui.theme.RoutineFlowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoutineFlowTheme {
                RoutineFlowNavGraph()
            }
        }
    }
}
