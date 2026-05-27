package edu.ucne.registroocupaciones.domain.horasextra.usecase

import edu.ucne.registroocupaciones.domain.empleados.repository.EmpleadoRepository
import edu.ucne.registroocupaciones.domain.horasextra.model.HoraExtra
import edu.ucne.registroocupaciones.domain.horasextra.repository.HoraExtraRepository
import jakarta.inject.Inject

class UpsertHoraExtraUseCase @Inject constructor(
    private val repository: HoraExtraRepository,
    private val empleadoRepository: EmpleadoRepository,
    private val validateUseCase: ValidateHoraExtraUseCase,
    private val calculateUseCase: CalculateHoraExtraUseCase
) {

    suspend operator fun invoke(horasExtra: HoraExtra): Result<Unit> {
        return try {
            val validation = validateUseCase(
                empleadoId = horasExtra.empleadoId,
                fechaDesde = horasExtra.fechaDesde,
                fechaHasta = horasExtra.fechaHasta,
                horasTotales = horasExtra.horasTotales.toString(),
                horasNocturnas = horasExtra.horasNocturnas.toString()
            )

            if (!validation.isValid) {
                val errorMsg = validation.empleadoError ?: validation.horasTotalesError
                ?: validation.fechaHastaError ?: "Error de validación"
                return Result.failure(IllegalArgumentException(errorMsg))
            }

            val empleado = empleadoRepository.getEmpleado(horasExtra.empleadoId)
                ?: return Result.failure(Exception("Empleado no encontrado"))

            val montoCalculado = calculateUseCase(
                sueldo = empleado.sueldo,
                horasTotales = horasExtra.horasTotales,
                horasNocturnas = horasExtra.horasNocturnas
            )

            repository.upsert(horasExtra.copy(montoPagado = montoCalculado))
            Result.success(Unit)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}