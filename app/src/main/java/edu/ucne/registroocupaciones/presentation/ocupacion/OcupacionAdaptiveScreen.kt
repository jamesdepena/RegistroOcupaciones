package edu.ucne.registroocupaciones.presentation.ocupacion

import androidx.activity.compose.BackHandler
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import edu.ucne.registroocupaciones.presentation.ocupacion.edit.EditOcupacionScreen
import edu.ucne.registroocupaciones.presentation.ocupacion.list.OcupacionListScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun OcupacionAdaptiveScreen() {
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
                OcupacionListScreen(
                    onDrawer = { },
                    goToOcupacion = { id ->
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                        }
                    },
                    createOcupacion = {
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, 0)
                        }
                    }
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val ocupacionId = navigator.currentDestination?.contentKey
                EditOcupacionScreen(
                    ocupacionId = ocupacionId,
                    onNavigateBack = {
                        scope.launch { navigator.navigateBack() }
                    },
                    onDrawer = { }
                )
            }
        }
    )
}