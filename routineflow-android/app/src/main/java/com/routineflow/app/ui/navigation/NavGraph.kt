package com.routineflow.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.routineflow.app.ui.builder.RoutineBuilderScreen
import com.routineflow.app.ui.player.RoutinePlayerScreen
import com.routineflow.app.ui.routines.RoutineListScreen

object Routes {
    const val ROUTINES = "routines"
    const val BUILDER = "builder"
    const val PLAYER = "player/{routineId}"
    fun player(routineId: Long) = "player/$routineId"
}

@Composable
fun RoutineFlowNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.ROUTINES) {
        composable(Routes.ROUTINES) {
            RoutineListScreen(
                onCreateRoutine = { navController.navigate(Routes.BUILDER) },
                onPlayRoutine = { routineId -> navController.navigate(Routes.player(routineId)) }
            )
        }
        composable(Routes.BUILDER) {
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
