package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import jakarta.inject.Inject

class DeleteHoraExtraUseCase @Inject constructor(
    private val repository : HoraExtraRepository
) {
    suspend operator fun invoke(id : Int) = repository.delete(id)
}