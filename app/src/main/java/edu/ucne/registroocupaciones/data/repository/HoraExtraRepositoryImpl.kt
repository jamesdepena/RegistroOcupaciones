package edu.ucne.registroocupaciones.data.repository

import edu.ucne.registroocupaciones.data.local.dao.HoraExtraDao
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import edu.ucne.registroocupaciones.data.local.dao.EmpleadoDao
import edu.ucne.registroocupaciones.data.mapper.toDomain
import edu.ucne.registroocupaciones.data.mapper.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HoraExtraRepositoryImpl @Inject constructor(
    private val horaExtraDao: HoraExtraDao,
    private val empleadoDao: EmpleadoDao
) : HoraExtraRepository {

    override fun observeHorasExtras(): Flow<List<HoraExtra>> {
        return horaExtraDao.observeAll().map { listaEntities ->
            listaEntities.map { entity ->
                val empleado = empleadoDao.getById(entity.empleadoId)
                entity.toDomain().copy(
                    nombreEmpleado = empleado?.nombres ?: "Empleado no encontrado"
                )
            }
        }
    }

    override suspend fun getHoraExtra(id: Int): HoraExtra? {
        val entity = horaExtraDao.getById(id) ?: return null
        val empleado = empleadoDao.getById(entity.empleadoId)

        return entity.toDomain().copy(
            nombreEmpleado = empleado?.nombres ?: "Empleado no encontrado"
        )
    }

    override suspend fun upsert(horasExtra: HoraExtra) {
        horaExtraDao.upsert(horasExtra.toEntity())
    }

    override suspend fun delete(id: Int) {
        horaExtraDao.deleteById(id)
    }
}