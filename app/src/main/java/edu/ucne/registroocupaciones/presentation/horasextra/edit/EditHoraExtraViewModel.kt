package edu.ucne.registroocupaciones.presentation.horasextra.edit


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import edu.ucne.registroocupaciones.domain.empleados.repository.EmpleadoRepository
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.usecase.*
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class EditHoraExtraViewModel @Inject constructor(
    private val getHoraExtraUseCase: GetHoraExtraUseCase,
    private val deleteHoraExtraUseCase: DeleteHoraExtraUseCase,
    private val upsertHoraExtraUseCase: UpsertHoraExtraUseCase,
    private val validateHoraExtraUseCase: ValidateHoraExtraUseCase,
    private val empleadoRepository: EmpleadoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditHoraExtraUiState())
    val state = _state.asStateFlow()

    init {
        loadEmpleados()
    }

    private fun loadEmpleados() {
        viewModelScope.launch {
            empleadoRepository.observeEmpleados().collect { lista ->
                _state.update { it.copy(empleados = lista) }
            }
        }
    }

    fun onEvent(event: EditHoraExtraUiEvent) {
        when (event) {
            is EditHoraExtraUiEvent.Load -> onLoad(event.id)
            is EditHoraExtraUiEvent.EmpleadoChanged -> _state.update { it.copy(empleadoId = event.empleadoId, empleadoError = null) }
            is EditHoraExtraUiEvent.FechaDesdeChanged -> _state.update { it.copy(fechaDesde = event.fecha, fechaDesdeError = null) }
            is EditHoraExtraUiEvent.FechaHastaChanged -> _state.update { it.copy(fechaHasta = event.fecha, fechaHastaError = null) }
            is EditHoraExtraUiEvent.HorasTotalesChanged -> _state.update { it.copy(horasTotales = event.value, horasTotalesError = null) }
            is EditHoraExtraUiEvent.HorasNocturnasChanged -> _state.update { it.copy(horasNocturnas = event.value, horasNocturnasError = null) }
            EditHoraExtraUiEvent.Save -> onSave()
            EditHoraExtraUiEvent.Delete -> onDelete()
        }
    }

    private fun onLoad(id: Int?) {
        if (id == null || id == 0) {
            _state.update { current ->
                EditHoraExtraUiState(
                    isNew = true,
                    empleados = current.empleados
                )
            }
            return
        }
        _state.update { it.copy(saved = false, deleted = false) }
        viewModelScope.launch {
            getHoraExtraUseCase(id)?.let { item ->
                _state.update { it.copy(
                    isNew = false,
                    horaExtraId = item.horaExtraId,
                    empleadoId = item.empleadoId,
                    fechaDesde = item.fechaDesde,
                    fechaHasta = item.fechaHasta,
                    horasTotales = item.horasTotales.toString(),
                    horasNocturnas = item.horasNocturnas.toString(),
                    montoPagado = item.montoPagado
                ) }
            }
        }
    }

    private fun onSave() {
        viewModelScope.launch {
            val s = _state.value
            val validation = validateHoraExtraUseCase(
                s.empleadoId, s.fechaDesde, s.fechaHasta, s.horasTotales, s.horasNocturnas
            )

            if (!validation.isValid) {
                _state.update { it.copy(
                    empleadoError = validation.empleadoError,
                    fechaDesdeError = validation.fechaDesdeError,
                    fechaHastaError = validation.fechaHastaError,
                    horasTotalesError = validation.horasTotalesError,
                    horasNocturnasError = validation.horasNocturnasError
                ) }
                return@launch
            }

            _state.update { it.copy(isSaving = true) }
            val horaExtra = HoraExtra(
                horaExtraId = s.horaExtraId ?: 0,
                empleadoId = s.empleadoId!!,
                fechaDesde = s.fechaDesde,
                fechaHasta = s.fechaHasta,
                horasTotales = s.horasTotales.toDouble(),
                horasNocturnas = s.horasNocturnas.toDouble(),
                montoPagado = 0.0
            )

            upsertHoraExtraUseCase(horaExtra).onSuccess {
                _state.update { it.copy(isSaving = false, saved = true) }
            }.onFailure { e ->
                _state.update { it.copy(isSaving = false, horasTotalesError = e.message) }
            }
        }
    }

    private fun onDelete() {
        val id = _state.value.horaExtraId ?: return
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true) }
            deleteHoraExtraUseCase(id)
            _state.update { it.copy(isDeleting = false, deleted = true) }
        }
    }

    fun resetNavigation() {
        _state.update { it.copy(saved = false, deleted = false) }
    }
}