package com.example.v3logros.data.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa un país asociado a uno o más logros del juego Victoria 3.
 *
 * Esta entidad permite filtrar o clasificar en el futuro los logros según la nación con la que
 * pueden conseguirse, incluyendo opciones genéricas como "Cualquiera".
 *
 * @property id Identificador único del país.
 * @property nombre Nombre del país (por ejemplo: España, Japón, Francia...).
 */

@Entity (tableName = "paises")

data class PaisE(
    @PrimaryKey val id : Int = 0,
    val nombre : String
)
