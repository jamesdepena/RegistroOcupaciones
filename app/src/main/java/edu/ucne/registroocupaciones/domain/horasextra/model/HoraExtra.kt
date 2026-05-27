package edu.ucne.registroocupaciones.domain.horasextra.model

import java.time.LocalDate

data class HoraExtra(
    val horaExtraId: Int = 0,
    val empleadoId: Int,
    val nombreEmpleado: String = "",
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
    val horasTotales: Double,
    val horasNocturnas: Double,
    val montoPagado: Double
)