package edu.ucne.registroocupaciones.domain.horasextra.usecase

import jakarta.inject.Inject
import java.time.LocalDate

class ValidateHoraExtraUseCase @Inject constructor() {

    data class ValidationResult(
        val isValid: Boolean,
        val empleadoError: String? = null,
        val fechaDesdeError: String? = null,
        val fechaHastaError: String? = null,
        val horasTotalesError: String? = null,
        val horasNocturnasError: String? = null
    )

    operator fun invoke(
        empleadoId: Int?,
        fechaDesde: LocalDate?,
        fechaHasta: LocalDate?,
        horasTotales: String,
        horasNocturnas: String
    ): ValidationResult {

        val empleadoError = when {
            empleadoId == null || empleadoId <= 0 -> "Debe seleccionar un empleado."
            else -> null
        }

        val fechaDesdeError = when {
            fechaDesde == null -> "Debe seleccionar la fecha de inicio."
            fechaDesde.isAfter(LocalDate.now()) -> "La fecha de inicio no puede ser posterior a la actual."
            else -> null
        }

        val fechaHastaError = when {
            fechaHasta == null -> "Debe seleccionar la fecha de fin."
            fechaHasta.isAfter(LocalDate.now()) -> "La fecha de fin no puede ser posterior a la actual."
            fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta) ->
                "La fecha de inicio no puede ser posterior a la de fin."
            else -> null
        }

        val horasTotalesDouble = horasTotales.toDoubleOrNull()
        val horasTotalesError = when {
            horasTotales.isBlank() -> "Las horas totales no pueden estar vacías."
            horasTotalesDouble == null -> "Las horas totales deben ser un número válido. Ej: 45.5"
            horasTotalesDouble <= 0.0 -> "Las horas totales deben ser mayores que 0.0"
            else -> null
        }

        val horasNocturnasDouble = horasNocturnas.toDoubleOrNull()
        val horasNocturnasError = when {
            horasNocturnas.isBlank() -> "Las horas nocturnas no pueden estar vacías."
            horasNocturnasDouble == null -> "Las horas nocturnas deben ser un número válido."
            horasNocturnasDouble < 0.0 -> "Las horas nocturnas no pueden ser negativas."
            horasTotalesDouble != null && horasNocturnasDouble != null && horasNocturnasDouble > horasTotalesDouble ->
                "Las horas nocturnas no pueden superar a las horas totales de la semana."
            else -> null
        }

        return ValidationResult(
            isValid = empleadoError == null && fechaDesdeError == null &&
                    fechaHastaError == null && horasTotalesError == null &&
                    horasNocturnasError == null,
            empleadoError = empleadoError,
            fechaDesdeError = fechaDesdeError,
            fechaHastaError = fechaHastaError,
            horasTotalesError = horasTotalesError,
            horasNocturnasError = horasNocturnasError
        )
    }
}