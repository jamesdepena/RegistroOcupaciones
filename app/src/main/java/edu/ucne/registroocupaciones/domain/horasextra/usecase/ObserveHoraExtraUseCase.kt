package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveHoraExtraUseCase @Inject constructor(
    private val repository : HoraExtraRepository
) {
    operator fun invoke() : Flow<List<HoraExtra>> = repository.observeHorasExtras()
}