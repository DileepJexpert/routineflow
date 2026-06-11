package com.merapanchang.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.merapanchang.app.R
import com.merapanchang.app.ui.festivals.FestivalsScreen
import com.merapanchang.app.ui.today.TodayScreen

object Routes {
    const val TODAY = "today"
    const val FESTIVALS = "festivals"
}

@Composable
fun PanchangNavGraph() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == Routes.TODAY,
                    onClick = {
                        navController.navigate(Routes.TODAY) {
                            popUpTo(Routes.TODAY)
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.WbSunny, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_today)) }
                )
                NavigationBarItem(
                    selected = currentRoute == Routes.FESTIVALS,
                    onClick = {
                        navController.navigate(Routes.FESTIVALS) {
                            popUpTo(Routes.TODAY)
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Celebration, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_festivals)) }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.TODAY) { TodayScreen() }
            composable(Routes.FESTIVALS) { FestivalsScreen() }
        }
    }
}
