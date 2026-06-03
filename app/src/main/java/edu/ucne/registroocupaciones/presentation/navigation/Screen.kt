package edu.ucne.registroocupaciones.presentation.navigation

import kotlinx.serialization.Serializable

sealed class Screen {
    @Serializable
    data object OcupacionList : Screen()

    @Serializable
    data object EmpleadoList : Screen()

    @Serializable
    data object HoraExtraList : Screen()
}