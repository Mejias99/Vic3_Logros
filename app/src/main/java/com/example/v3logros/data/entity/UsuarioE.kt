package com.example.v3logros.data.entity
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa al único usuario de la aplicación, ya que la app está diseñada para uso individual.
 *
 * @property id Identificador único del usuario. Siempre será 1.
 * @property nombre Nombre personalizado que el usuario introduce al comenzar a usar la app.
 * @property IDinsignia Clave foránea que indica la insignia actual del usuario.
 * @property IDcolor Clave foránea que indica el color activo en la interfaz de la app.
 */

@Entity
data class UsuarioE (
    @PrimaryKey val id: Int = 1,  // siempre será 1
    val nombre : String,
    val IDinsignia : Int = 1,
    val IDcolor : Int = 1
)