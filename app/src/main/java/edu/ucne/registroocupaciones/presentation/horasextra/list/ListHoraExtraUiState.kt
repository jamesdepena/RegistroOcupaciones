package edu.ucne.registroocupaciones.presentation.horasextra.list

import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra

data class ListHoraExtraUiState(
    val isLoading: Boolean = false,
    val horasExtras: List<HoraExtra> = emptyList(),
    val message: String? = null,
    val navigateToCreate: Boolean = false,
    val navigateToEditId: Int? = null
)