package edu.ucne.registroocupaciones.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import edu.ucne.registroocupaciones.presentation.empleado.EmpleadoAdaptiveScreen
import edu.ucne.registroocupaciones.presentation.horasextra.HoraExtraAdaptiveScreen
import edu.ucne.registroocupaciones.presentation.ocupacion.OcupacionAdaptiveScreen

@Composable
fun OcupacionNavHost(
    navController: NavHostController = rememberNavController()
) {
    AdaptiveNavigation(navHostController = navController) {
        NavHost(
            navController = navController,
            startDestination = Screen.OcupacionList
        ) {
            composable<Screen.OcupacionList> {
                OcupacionAdaptiveScreen()
            }

            composable<Screen.EmpleadoList> {
                EmpleadoAdaptiveScreen()
            }

            composable<Screen.HoraExtraList> {
                HoraExtraAdaptiveScreen()
            }
        }
    }
}