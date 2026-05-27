package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@ExperimentalCoroutinesApi
class ObserveHoraExtraUseCaseTest {

    private lateinit var useCase: ObserveHoraExtraUseCase
    private lateinit var repository: HoraExtraRepository

    @Before
    fun setup() {
        repository = mockk()
        useCase = ObserveHoraExtraUseCase(repository)
    }

    @Test
    fun `invoke debe emitir la lista desde el repositorio`() = runTest {
        // Given
        val lista = listOf(
            HoraExtra(1, 10, "Juan", LocalDate.now(), LocalDate.now(), 5.0, 0.0, 100.0)
        )
        every { repository.observeHorasExtras() } returns flowOf(lista)

        // When
        val result = useCase().first()

        // Then
        assertEquals(1, result.size)
        verify { repository.observeHorasExtras() }
    }
}