package edu.ucne.registroocupaciones.domain.horasextra.repository

import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import kotlinx.coroutines.flow.Flow

interface HoraExtraRepository {
    fun observeHorasExtras(): Flow<List<HoraExtra>>
    suspend fun getHoraExtra(id: Int): HoraExtra?
    suspend fun upsert(horasExtra: HoraExtra)
    suspend fun delete(id: Int)
}