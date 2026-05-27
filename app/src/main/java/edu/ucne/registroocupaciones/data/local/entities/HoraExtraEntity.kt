package edu.ucne.registroocupaciones.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "horas_extras",
    foreignKeys = [
        ForeignKey(
            entity = EmpleadoEntity::class,
            parentColumns = ["empleadoId"],
            childColumns = ["empleadoId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)

data class HoraExtraEntity(
    @PrimaryKey(autoGenerate = true)
    val horaExtraId: Int = 0,
    val empleadoId: Int,
    val fechaDesde: LocalDate,
    val fechaHasta: LocalDate,
    val horasTotales: Double,
    val horasNocturnas: Double,
    val montoPagado: Double
)