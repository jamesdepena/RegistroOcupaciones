package edu.ucne.registroocupaciones.presentation.horasextra.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucne.registroocupaciones.domain.horasextra.usecase.DeleteHoraExtraUseCase
import edu.ucne.registroocupaciones.domain.horasextra.usecase.ObserveHoraExtraUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListHoraExtraViewModel @Inject constructor(
    private val observeHoraExtraUseCase: ObserveHoraExtraUseCase,
    private val deleteHoraExtraUseCase: DeleteHoraExtraUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ListHoraExtraUiState(isLoading = true))
    val state: StateFlow<ListHoraExtraUiState> = _state.asStateFlow()

    init {
        onEvent(ListHoraExtraUiEvent.Load)
    }

    fun onEvent(event: ListHoraExtraUiEvent) {
        when (event) {
            ListHoraExtraUiEvent.Load -> observeHorasExtras()
            is ListHoraExtraUiEvent.Delete -> onDelete(event.id)
            ListHoraExtraUiEvent.CreateNew -> _state.update { it.copy(navigateToCreate = true) }
            is ListHoraExtraUiEvent.Edit -> _state.update { it.copy(navigateToEditId = event.id) }
            is ListHoraExtraUiEvent.ShowMessage -> _state.update { it.copy(message = event.message) }
        }
    }

    private fun observeHorasExtras() {
        viewModelScope.launch {
            observeHoraExtraUseCase().collectLatest { lista ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        horasExtras = lista,
                        message = null
                    )
                }
            }
        }
    }

    private fun onDelete(id: Int) {
        viewModelScope.launch {
            try {
                deleteHoraExtraUseCase(id)
                onEvent(ListHoraExtraUiEvent.ShowMessage("Registro eliminado correctamente"))
            } catch (e: Exception) {
                onEvent(ListHoraExtraUiEvent.ShowMessage("Error: ${e.message}"))
            }
        }
    }

    fun onNavigationHandled() {
        _state.update {
            it.copy(
                navigateToCreate = false,
                navigateToEditId = null
            )
        }
    }
}