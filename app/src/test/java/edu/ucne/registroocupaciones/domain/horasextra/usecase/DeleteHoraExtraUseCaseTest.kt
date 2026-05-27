package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class DeleteHoraExtraUseCaseTest {

    private lateinit var useCase: DeleteHoraExtraUseCase
    private lateinit var repository: HoraExtraRepository

    @Before
    fun setup() {
        repository = mockk()
        useCase = DeleteHoraExtraUseCase(repository)
    }

    @Test
    fun `invoke debe llamar al repositorio cuando el id es valido`() = runTest {
        // Given
        val idValido = 1
        coEvery { repository.delete(idValido) } just Runs

        // When
        useCase(idValido)

        // Then
        coVerify { repository.delete(idValido) }
    }
}