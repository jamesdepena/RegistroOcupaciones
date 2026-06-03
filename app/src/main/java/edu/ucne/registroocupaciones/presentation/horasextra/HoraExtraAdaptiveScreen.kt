package edu.ucne.registroocupaciones.presentation.horasextra

import androidx.activity.compose.BackHandler
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import edu.ucne.registroocupaciones.presentation.horasextra.edit.EditHoraExtraScreen
import edu.ucne.registroocupaciones.presentation.horasextra.list.HoraExtraListScreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HoraExtraAdaptiveScreen() {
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
                HoraExtraListScreen(
                    onDrawer = { },
                    goToEdit = { id ->
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                        }
                    },
                    goToCreate = {
                        scope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, 0)
                        }
                    }
                )
            }
        },
        detailPane = {
            AnimatedPane {
                val horaExtraId = navigator.currentDestination?.contentKey
                EditHoraExtraScreen(
                    horaExtraId = horaExtraId,
                    onNavigateBack = {
                        scope.launch { navigator.navigateBack() }
                    },
                    onDrawer = { }
                )
            }
        }
    )
}