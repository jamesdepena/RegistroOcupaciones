package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.empleados.model.Empleado
import edu.ucne.registroocupaciones.domain.empleados.repository.EmpleadoRepository
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@ExperimentalCoroutinesApi
class UpsertHoraExtraUseCaseTest {

    private lateinit var useCase: UpsertHoraExtraUseCase
    private lateinit var repository: HoraExtraRepository
    private lateinit var empleadoRepository: EmpleadoRepository
    private lateinit var validateUseCase: ValidateHoraExtraUseCase
    private lateinit var calculateUseCase: CalculateHoraExtraUseCase

    @Before
    fun setup() {
        repository = mockk()
        empleadoRepository = mockk()
        validateUseCase = mockk()
        calculateUseCase = mockk()

        useCase = UpsertHoraExtraUseCase(
            repository,
            empleadoRepository,
            validateUseCase,
            calculateUseCase
        )
    }

    @Test
    fun `invoke debe guardar exitosamente cuando el repositorio responde`() = runTest {
        // Given
        val horaExtra = HoraExtra(
            horaExtraId = 0,
            empleadoId = 1,
            nombreEmpleado = "Juan",
            fechaDesde = LocalDate.now(),
            fechaHasta = LocalDate.now(),
            horasTotales = 10.0,
            horasNocturnas = 0.0,
            montoPagado = 500.0
        )

        val empleadoSimulado = Empleado(
            empleadoId = 1,
            nombres = "Juan",
            fechaIngreso = LocalDate.now(),
            sexo = "M",
            sueldo = 30000.0
        )

        every {
            validateUseCase(any(), any(), any(), any(), any())
        } returns ValidateHoraExtraUseCase.ValidationResult(isValid = true)

        coEvery { empleadoRepository.getEmpleado(1) } returns empleadoSimulado

        every { calculateUseCase(any(), any(), any()) } returns 500.0

        coEvery { repository.upsert(any()) } just Runs

        // When
        val result = useCase(horaExtra)

        // Then
        assertTrue(result.isSuccess)
        coVerify { repository.upsert(any()) }
    }
}