package edu.ucne.registroocupaciones.presentation.empleado

import androidx.activity.compose.BackHandler
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import edu.ucne.registroocupaciones.presentation.empleado.edit.EditEmpleadoScreen
import edu.ucne.registroocupaciones.presentation.empleado.list.EmpleadoListScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun EmpleadoAdaptiveScreen() {
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    BackHandler(navigator.canNavigateBack()) {
        scope.launch { navigator.navigateBack() }
    }

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane {
                EmpleadoListScreen(
                    onDrawer = { },
                    goToEmpleado = { id ->
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                        }
                    },
                    createEmpleado = {
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, 0)
                        }
                    }
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val empleadoId = navigator.currentDestination?.contentKey
                EditEmpleadoScreen(
                    empleadoId = empleadoId,
                    onNavigateBack = {
                        scope.launch { navigator.navigateBack() }
                    },
                    onDrawer = { }
                )
            }
        }
    )
}