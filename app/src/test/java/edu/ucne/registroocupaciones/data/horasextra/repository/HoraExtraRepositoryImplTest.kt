package edu.ucne.registroocupaciones.data.horasextra.repository

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import edu.ucne.registroocupaciones.data.local.dao.EmpleadoDao
import edu.ucne.registroocupaciones.data.local.dao.HoraExtraDao
import edu.ucne.registroocupaciones.data.local.entities.EmpleadoEntity
import edu.ucne.registroocupaciones.data.local.entities.HoraExtraEntity
import edu.ucne.registroocupaciones.data.repository.HoraExtraRepositoryImpl
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@ExperimentalCoroutinesApi
class HoraExtraRepositoryImplTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var repository: HoraExtraRepositoryImpl
    private lateinit var horaExtraDao: HoraExtraDao
    private lateinit var empleadoDao: EmpleadoDao

    @Before
    fun setup() {
        horaExtraDao = mockk(relaxed = true)
        empleadoDao = mockk(relaxed = true)
        repository = HoraExtraRepositoryImpl(horaExtraDao, empleadoDao)
    }

    @Test
    fun `upsert debe llamar al dao para guardar el registro`() = runTest {
        // Given
        val horaExtra = HoraExtra(
            horaExtraId = 0,
            empleadoId = 1,
            nombreEmpleado = "Juan",
            fechaDesde = LocalDate.now(),
            fechaHasta = LocalDate.now(),
            horasTotales = 10.0,
            horasNocturnas = 2.0,
            montoPagado = 500.0
        )
        coEvery { horaExtraDao.upsert(any()) } just Runs

        // When
        repository.upsert(horaExtra)

        // Then
        coVerify { horaExtraDao.upsert(any()) }
    }

    @Test
    fun `getHoraExtra debe retornar objeto con el nombre del empleado vinculado`() = runTest {
        // Given
        val id = 1
        val empId = 10

        // CAMBIO: Usamos LocalDate.parse para las fechas en la Entity
        val entity = HoraExtraEntity(
            horaExtraId = id,
            empleadoId = empId,
            fechaDesde = LocalDate.parse("2026-05-01"),
            fechaHasta = LocalDate.parse("2026-05-07"),
            horasTotales = 40.0,
            horasNocturnas = 5.0,
            montoPagado = 2000.0
        )

        val empleadoEntity = EmpleadoEntity(
            empleadoId = empId,
            fechaIngreso = LocalDate.parse("2026-01-01"),
            nombres = "James Bond",
            sexo = "Masculino",
            sueldo = 30000.0
        )

        coEvery { horaExtraDao.getById(id) } returns entity
        coEvery { empleadoDao.getById(empId) } returns empleadoEntity

        // When
        val result = repository.getHoraExtra(id)

        // Then
        assertNotNull(result)
        assertEquals("James Bond", result?.nombreEmpleado)
    }

    @Test
    fun `observeHorasExtras debe mapear lista de entities a dominio con nombres de empleados`() = runTest {
        // Given
        val entities = listOf(
            HoraExtraEntity(
                1, 10,
                LocalDate.now(), LocalDate.now(),
                10.0, 0.0, 100.0
            )
        )
        val empleado = EmpleadoEntity(
            empleadoId = 10,
            fechaIngreso = LocalDate.now(),
            nombres = "James Bond",
            sexo = "Masculino",
            sueldo = 30000.0
        )

        every { horaExtraDao.observeAll() } returns flowOf(entities)
        coEvery { empleadoDao.getById(10) } returns empleado

        // When
        val result = repository.observeHorasExtras().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("James Bond", result[0].nombreEmpleado)
    }
}