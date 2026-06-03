package edu.ucne.registroocupaciones.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState

enum class AppDestination(
    val label: String,
    val icon: ImageVector,
    val route: Screen
) {
    OCUPACIONES("Ocupaciones", Icons.Default.Home, Screen.OcupacionList),
    EMPLEADOS("Empleados", Icons.Default.People, Screen.EmpleadoList),
    HORAS_EXTRAS("Horas Extras", Icons.Default.DateRange, Screen.HoraExtraList),
}

@Composable
fun AdaptiveNavigation(
    navHostController: NavHostController,
    content: @Composable () -> Unit
) {
    val navBackStackEntry by navHostController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentDestination = AppDestination.entries.find { destination ->
        currentRoute?.contains(destination.route::class.qualifiedName ?: "") == true
    } ?: AppDestination.OCUPACIONES

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestination.entries.forEach { destination ->
                item(
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) },
                    selected = currentDestination == destination,
                    onClick = {
                        navHostController.navigate(destination.route) {
                            popUpTo(Screen.OcupacionList) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) {
        content()
    }
}