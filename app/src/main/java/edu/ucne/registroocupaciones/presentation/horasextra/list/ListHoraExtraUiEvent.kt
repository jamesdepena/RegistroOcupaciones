package edu.ucne.registroocupaciones.presentation.horasextra.list

sealed interface ListHoraExtraUiEvent {
    data object Load : ListHoraExtraUiEvent
    data class Delete(val id: Int) : ListHoraExtraUiEvent
    data object CreateNew : ListHoraExtraUiEvent
    data class Edit(val id: Int) : ListHoraExtraUiEvent
    data class ShowMessage(val message: String) : ListHoraExtraUiEvent
}