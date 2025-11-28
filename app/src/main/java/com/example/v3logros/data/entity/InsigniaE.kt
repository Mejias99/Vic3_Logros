package com.example.v3logros.data.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa una insignia.
 *
 * @property id Identificador único de la insignia (autogenerado).
 * @property nombre Nombre de la insignia.
 * @property imagen Nombre del archivo de imagen asociado.
 */

@Entity
data class InsigniaE(
    @PrimaryKey (autoGenerate = true) val id : Int,
    val nombre : String,
    val imagen : String
)
