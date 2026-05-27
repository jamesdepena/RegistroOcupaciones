package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import jakarta.inject.Inject

class GetHoraExtraUseCase @Inject constructor(
    private val repository : HoraExtraRepository
) {
    suspend operator fun invoke(id : Int) : HoraExtra? = repository.getHoraExtra(id)
}