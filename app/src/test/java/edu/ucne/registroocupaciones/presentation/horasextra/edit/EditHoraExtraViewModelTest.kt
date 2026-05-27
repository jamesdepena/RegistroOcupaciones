package edu.ucne.registroocupaciones.presentation.horasextra.edit

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import edu.ucne.registroocupaciones.domain.empleados.repository.EmpleadoRepository
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.usecase.*
import edu.ucne.registroocupaciones.presentation.empleados.list.MainDispatcherRule
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@ExperimentalCoroutinesApi
class EditHoraExtraViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: EditHoraExtraViewModel
    private lateinit var getHoraExtraUseCase: GetHoraExtraUseCase
    private lateinit var upsertHoraExtraUseCase: UpsertHoraExtraUseCase
    private lateinit var deleteHoraExtraUseCase: DeleteHoraExtraUseCase
    private lateinit var validateHoraExtraUseCase: ValidateHoraExtraUseCase
    private lateinit var empleadoRepository: EmpleadoRepository

    @Before
    fun setup() {
        getHoraExtraUseCase = mockk()
        upsertHoraExtraUseCase = mockk()
        deleteHoraExtraUseCase = mockk()
        validateHoraExtraUseCase = mockk(relaxed = true)
        empleadoRepository = mockk(relaxed = true)

        coJustRun { upsertHoraExtraUseCase(any()) }
        coJustRun { deleteHoraExtraUseCase(any()) }

        viewModel = EditHoraExtraViewModel(
            getHoraExtraUseCase,
            deleteHoraExtraUseCase,
            upsertHoraExtraUseCase,
            validateHoraExtraUseCase,
            empleadoRepository
        )
    }

    @Test
    fun `onEvent Load carga datos correctamente`() = runTest {
        // Given
        val id = 1
        val fecha = LocalDate.now()
        val extra = HoraExtra(id, 1, "Juan", fecha, fecha, 10.0, 0.0, 100.0)
        coEvery { getHoraExtraUseCase(id) } returns extra

        // When
        viewModel.onEvent(EditHoraExtraUiEvent.Load(id))
        advanceUntilIdle()

        // Then
        assertEquals(id, viewModel.state.value.horaExtraId)
        assertEquals("10.0", viewModel.state.value.horasTotales)
    }

    @Test
    fun `cambios en horas totales disparan validacion al guardar`() = runTest {
        // Given
        viewModel.onEvent(EditHoraExtraUiEvent.EmpleadoChanged(1))
        viewModel.onEvent(EditHoraExtraUiEvent.HorasTotalesChanged("15.5"))
        advanceUntilIdle()

        // When
        viewModel.onEvent(EditHoraExtraUiEvent.Save)
        advanceUntilIdle()

        // Then
        verify(atLeast = 1) { validateHoraExtraUseCase(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `onEvent Save ejecuta upsert cuando es valido`() = runTest {
        // Given
        viewModel.onEvent(EditHoraExtraUiEvent.EmpleadoChanged(1))
        viewModel.onEvent(EditHoraExtraUiEvent.HorasTotalesChanged("10.0"))
        viewModel.onEvent(EditHoraExtraUiEvent.HorasNocturnasChanged("0.0"))
        every {
            validateHoraExtraUseCase(any(), any(), any(), any(), any())
        } returns ValidateHoraExtraUseCase.ValidationResult(isValid = true)
        advanceUntilIdle()

        // When
        viewModel.onEvent(EditHoraExtraUiEvent.Save)
        advanceUntilIdle()

        // Then
        coVerify(atLeast = 1) { upsertHoraExtraUseCase(any()) }
        assertTrue(viewModel.state.value.saved)
    }

    @Test
    fun `onEvent Delete ejecuta eliminacion correctamente`() = runTest {
        // Given
        val id = 1
        val extra = HoraExtra(id, 1, "Juan", LocalDate.now(), LocalDate.now(), 5.0, 0.0, 50.0)
        coEvery { getHoraExtraUseCase(id) } returns extra
        viewModel.onEvent(EditHoraExtraUiEvent.Load(id))
        advanceUntilIdle()

        // When
        viewModel.onEvent(EditHoraExtraUiEvent.Delete)
        advanceUntilIdle()

        // Then
        coVerify(atLeast = 1) { deleteHoraExtraUseCase(id) }
        assertTrue(viewModel.state.value.deleted)
    }
}