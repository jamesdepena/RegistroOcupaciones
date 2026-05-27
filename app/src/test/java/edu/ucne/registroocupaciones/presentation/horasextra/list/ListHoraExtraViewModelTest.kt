package edu.ucne.registroocupaciones.presentation.horasextra.list

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.usecase.DeleteHoraExtraUseCase
import edu.ucne.registroocupaciones.domain.horasextra.usecase.ObserveHoraExtraUseCase
import edu.ucne.registroocupaciones.presentation.empleados.list.MainDispatcherRule
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@ExperimentalCoroutinesApi
class ListHoraExtraViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: ListHoraExtraViewModel
    private lateinit var observeHoraExtraUseCase: ObserveHoraExtraUseCase
    private lateinit var deleteHoraExtraUseCase: DeleteHoraExtraUseCase

    @Before
    fun setup() {
        observeHoraExtraUseCase = mockk()
        deleteHoraExtraUseCase = mockk()

        every { observeHoraExtraUseCase() } returns flowOf(emptyList())
    }

    @Test
    fun `init carga lista de horas extras correctamente`() = runTest {
        // Given
        val horasExtrasPrueba = listOf(
            HoraExtra(1, 101, "Juan Perez", LocalDate.now(), LocalDate.now(), 40.0, 5.0, 1500.0),
            HoraExtra(2, 102, "Ana Garcia", LocalDate.now(), LocalDate.now(), 35.0, 2.0, 1200.0)
        )
        every { observeHoraExtraUseCase() } returns flowOf(horasExtrasPrueba)

        // When
        viewModel = ListHoraExtraViewModel(observeHoraExtraUseCase, deleteHoraExtraUseCase)
        advanceUntilIdle()

        // Then
        assertFalse(viewModel.state.value.isLoading)
        assertEquals(2, viewModel.state.value.horasExtras.size)
        assertEquals("Juan Perez", viewModel.state.value.horasExtras[0].nombreEmpleado)
    }

    @Test
    fun `onEvent Delete elimina registro y muestra mensaje de exito`() = runTest {
        // Given
        val targetId = 1
        coEvery { deleteHoraExtraUseCase(targetId) } returns Unit
        viewModel = ListHoraExtraViewModel(observeHoraExtraUseCase, deleteHoraExtraUseCase)

        // When
        viewModel.onEvent(ListHoraExtraUiEvent.Delete(targetId))
        advanceUntilIdle()

        // Then
        coVerify { deleteHoraExtraUseCase(targetId) }
        assertEquals("Registro eliminado correctamente", viewModel.state.value.message)
    }

    @Test
    fun `onEvent Delete maneja error y muestra mensaje de excepcion`() = runTest {
        // Given
        val targetId = 2
        val errorMessage = "Fallo en la base de datos"
        coEvery { deleteHoraExtraUseCase(targetId) } throws Exception(errorMessage)
        viewModel = ListHoraExtraViewModel(observeHoraExtraUseCase, deleteHoraExtraUseCase)

        // When
        viewModel.onEvent(ListHoraExtraUiEvent.Delete(targetId))
        advanceUntilIdle()

        // Then
        coVerify { deleteHoraExtraUseCase(targetId) }
        assertEquals("Error: $errorMessage", viewModel.state.value.message)
    }

    @Test
    fun `onEvent CreateNew activa navegacion a creacion`() = runTest {
        // Given
        viewModel = ListHoraExtraViewModel(observeHoraExtraUseCase, deleteHoraExtraUseCase)

        // When
        viewModel.onEvent(ListHoraExtraUiEvent.CreateNew)

        // Then
        assertTrue(viewModel.state.value.navigateToCreate)
    }

    @Test
    fun `onEvent Edit activa navegacion con el id correcto`() = runTest {
        // Given
        val targetId = 55
        viewModel = ListHoraExtraViewModel(observeHoraExtraUseCase, deleteHoraExtraUseCase)

        // When
        viewModel.onEvent(ListHoraExtraUiEvent.Edit(targetId))

        // Then
        assertEquals(targetId, viewModel.state.value.navigateToEditId)
    }

    @Test
    fun `onNavigationHandled limpia los estados de navegacion`() = runTest {
        // Given
        viewModel = ListHoraExtraViewModel(observeHoraExtraUseCase, deleteHoraExtraUseCase)
        viewModel.onEvent(ListHoraExtraUiEvent.CreateNew)
        viewModel.onEvent(ListHoraExtraUiEvent.Edit(10))

        // When
        viewModel.onNavigationHandled()

        // Then
        assertFalse(viewModel.state.value.navigateToCreate)
        assertNull(viewModel.state.value.navigateToEditId)
    }
}