package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

@ExperimentalCoroutinesApi
class GetHoraExtraUseCaseTest {

    private lateinit var useCase: GetHoraExtraUseCase
    private lateinit var repository: HoraExtraRepository

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetHoraExtraUseCase(repository)
    }

    @Test
    fun `invoke debe retornar una hora extra cuando el id existe`() = runTest {
        // Given
        val id = 1
        val horaExtra = HoraExtra(id, 10, "Juan", LocalDate.now(), LocalDate.now(), 10.0, 0.0, 500.0)
        coEvery { repository.getHoraExtra(id) } returns horaExtra

        // When
        val result = useCase(id)

        // Then
        assertNotNull(result)
        coVerify { repository.getHoraExtra(id) }
    }
}