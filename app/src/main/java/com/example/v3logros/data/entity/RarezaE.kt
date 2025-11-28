package com.example.v3logros.data.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa un nivel de rareza asignado a un logro en la base de datos.
 *
 * @property id Identificador único de la rareza (por ejemplo, 1 = Frecuente, 6 = Legendario).
 * @property nombre Nombre descriptivo de la rareza (Frecuente, Raro, Muy raro...).
 */

@Entity (tableName = "rarezas")

data class RarezaE(
    @PrimaryKey val id : Int = 0,
    val nombre : String
)
