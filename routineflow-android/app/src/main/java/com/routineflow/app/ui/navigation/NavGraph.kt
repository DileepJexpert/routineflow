package com.routineflow.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.routineflow.app.ui.builder.RoutineBuilderScreen
import com.routineflow.app.ui.builder.RoutineBuilderViewModel
import com.routineflow.app.ui.player.RoutinePlayerScreen
import com.routineflow.app.ui.routines.RoutineListScreen

object Routes {
    const val ROUTINES = "routines"
    const val BUILDER = "builder?routineId={routineId}"
    const val PLAYER = "player/{routineId}"
    fun builder(routineId: Long? = null) =
        if (routineId == null) "builder" else "builder?routineId=$routineId"
    fun player(routineId: Long) = "player/$routineId"
}

@Composable
fun RoutineFlowNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.ROUTINES) {
        composable(Routes.ROUTINES) {
            RoutineListScreen(
                onCreateRoutine = { navController.navigate(Routes.builder()) },
                onEditRoutine = { routineId -> navController.navigate(Routes.builder(routineId)) },
                onPlayRoutine = { routineId -> navController.navigate(Routes.player(routineId)) }
            )
        }
        composable(
            route = Routes.BUILDER,
            arguments = listOf(
                navArgument("routineId") {
                    type = NavType.LongType
                    defaultValue = RoutineBuilderViewModel.NEW_ROUTINE_ID
                }
            )
        ) {
            RoutineBuilderScreen(
                onSaved = { navController.popBackStack() },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.PLAYER,
            arguments = listOf(navArgument("routineId") { type = NavType.LongType })
        ) {
            RoutinePlayerScreen(
                onExit = { navController.popBackStack() }
            )
        }
    }
}
