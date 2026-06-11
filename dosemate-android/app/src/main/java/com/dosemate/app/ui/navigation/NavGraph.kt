package com.dosemate.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dosemate.app.R
import com.dosemate.app.ui.editor.MedEditorScreen
import com.dosemate.app.ui.editor.MedEditorViewModel
import com.dosemate.app.ui.meds.MedListScreen
import com.dosemate.app.ui.today.TodayScreen

object Routes {
    const val TODAY = "today"
    const val MEDS = "meds"
    const val EDITOR = "editor?medicationId={medicationId}"
    fun editor(medicationId: Long? = null) =
        if (medicationId == null) "editor" else "editor?medicationId=$medicationId"
}

@Composable
fun DoseMateNavGraph() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == Routes.TODAY || currentRoute == Routes.MEDS

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.TODAY,
                        onClick = {
                            navController.navigate(Routes.TODAY) {
                                popUpTo(Routes.TODAY)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Today, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_today)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.MEDS,
                        onClick = {
                            navController.navigate(Routes.MEDS) {
                                popUpTo(Routes.TODAY)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Default.Medication, contentDescription = null) },
                        label = { Text(stringResource(R.string.tab_meds)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TODAY,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    onAddMedicine = { navController.navigate(Routes.editor()) }
                )
            }
            composable(Routes.MEDS) {
                MedListScreen(
                    onAddMedicine = { navController.navigate(Routes.editor()) },
                    onEditMedicine = { id -> navController.navigate(Routes.editor(id)) }
                )
            }
            composable(
                route = Routes.EDITOR,
                arguments = listOf(
                    navArgument("medicationId") {
                        type = NavType.LongType
                        defaultValue = MedEditorViewModel.NEW_MEDICATION_ID
                    }
                )
            ) {
                MedEditorScreen(
                    onSaved = { navController.popBackStack() },
                    onCancel = { navController.popBackStack() }
                )
            }
        }
    }
}
