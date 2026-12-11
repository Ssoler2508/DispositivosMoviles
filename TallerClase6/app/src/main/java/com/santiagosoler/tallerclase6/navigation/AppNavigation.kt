package com.santiagosoler.tallerclase6.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.santiagosoler.tallerclase6.ui.screens.DetalleScreen
import com.santiagosoler.tallerclase6.ui.screens.ListaScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "lista"
    ) {
        composable(route = "lista") {
            ListaScreen(
                onItemClick = { id ->
                    navController.navigate("detail/$id") {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = "detail/{itemId}",
            arguments = listOf(
                navArgument("itemId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: -1
            val prevEntry = navController.previousBackStackEntry
            val prevRouteRaw = prevEntry?.destination?.route
            val prevRouteResolved = if (prevRouteRaw == "detail/{itemId}") {
                val prevId = prevEntry.arguments?.getInt("itemId")
                "detail/${prevId ?: "{itemId}"}"
            } else {
                prevRouteRaw
            }

            DetalleScreen(
                itemId = itemId,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                },
                rutaAnteriorEnPila = prevRouteResolved
            )
        }
    }
}
