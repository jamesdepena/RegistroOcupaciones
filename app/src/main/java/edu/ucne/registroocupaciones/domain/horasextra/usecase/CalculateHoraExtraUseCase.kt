package edu.ucne.registroocupaciones.domain.horasextra.usecase

import jakarta.inject.Inject
import kotlin.math.max
import kotlin.math.min

class CalculateHoraExtraUseCase @Inject constructor() {

    operator fun invoke(
        sueldo: Double,
        horasTotales: Double,
        horasNocturnas: Double
    ): Double {
        val FACTOR_MENSUAL = 23.53
        val HORAS_JORNADA = 8.0
        val LIMITE_NORMAL = 44.0
        val LIMITE_35_PORCIENTO = 68.0

        val valorHoraNormal = sueldo / FACTOR_MENSUAL / HORAS_JORNADA

        val totalHorasExtras = max(0.0, horasTotales - LIMITE_NORMAL)

        val rango35 = LIMITE_35_PORCIENTO - LIMITE_NORMAL
        val horasAl35 = min(totalHorasExtras, rango35)
        val horasAl100 = max(0.0, totalHorasExtras - rango35)

        val monto35 = horasAl35 * (valorHoraNormal * 1.35)
        val monto100 = horasAl100 * (valorHoraNormal * 2.0)

        val esExtraNocturna = horasTotales > LIMITE_NORMAL
        val factorNocturno = if (esExtraNocturna) (valorHoraNormal * 1.35 * 0.15) else (valorHoraNormal * 0.15)
        val montoNocturnidad = horasNocturnas * factorNocturno

        val totalExtras = monto35 + monto100 + montoNocturnidad

        return Math.round(totalExtras * 100.0) / 100.0
    }
}