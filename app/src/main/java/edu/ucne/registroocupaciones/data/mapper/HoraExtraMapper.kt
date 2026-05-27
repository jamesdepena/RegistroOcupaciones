package edu.ucne.registroocupaciones.data.mapper

import edu.ucne.registroocupaciones.data.local.entities.HoraExtraEntity
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra

fun HoraExtra.toEntity(): HoraExtraEntity =
    HoraExtraEntity(
        horaExtraId = horaExtraId,
        empleadoId = empleadoId,
        fechaDesde = fechaDesde,
        fechaHasta = fechaHasta,
        horasTotales = horasTotales,
        horasNocturnas = horasNocturnas,
        montoPagado = montoPagado
    )

fun HoraExtraEntity.toDomain(): HoraExtra =
    HoraExtra(
        horaExtraId = horaExtraId,
        empleadoId = empleadoId,
        fechaDesde = fechaDesde,
        fechaHasta = fechaHasta,
        horasTotales = horasTotales,
        horasNocturnas = horasNocturnas,
        montoPagado = montoPagado
    )