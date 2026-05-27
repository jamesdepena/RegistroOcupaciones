package edu.ucne.registroocupaciones.domain.horasextra.usecase

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateHoraExtraUseCaseTest {

    private val useCase = CalculateHoraExtraUseCase()

    @Test
    fun `debe calcular correctamente el escenario de 30k con 61 horas totales y 10 nocturnas`() {
        // Given
        val sueldo = 30000.0
        val horasTotales = 61.0
        val horasNocturnas = 10.0

        // When
        val resultado = useCase(sueldo, horasTotales, horasNocturnas)

        // Then
        assertEquals(3980.25, resultado, 0.1)
    }

    @Test
    fun `no debe generar monto extra si no supera las 44 horas y no hay nocturnidad`() {
        // Given
        val sueldo = 25000.0
        val horasTotales = 40.0
        val horasNocturnas = 0.0

        // When
        val resultado = useCase(sueldo, horasTotales, horasNocturnas)

        // Then
        assertEquals(0.0, resultado, 0.0)
    }
}