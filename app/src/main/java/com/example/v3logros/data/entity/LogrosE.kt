package com.example.v3logros.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
/**
 * Representa un logro.
 *
 * @property id Identificador único del logro (autogenerado).
 * @property nombre Nombre del logro tal como aparece en el juego.
 * @property descripcion Breve resumen del objetivo del logro.
 * @property IDrareza Clave foránea que enlaza con la tabla de rarezas.
 * @property imagen Nombre del archivo de imagen asociado al logro.
 * @property IDpais Clave foránea que enlaza con la tabla de países.
 * @property guia Texto detallado que explica cómo obtener el logro.
 * @property esSeguido Indica si el logro está marcado como "en seguimiento" por el usuario.
 * @property esCompletado Indica si el logro ha sido completado por el usuario.
 */
@Entity (tableName = "logros")
data class LogrosE (
    @PrimaryKey (autoGenerate = true) val id : Int = 0,
    val nombre : String,
    val descripcion : String,
    val IDrareza : Int,
    val imagen: String,
    val IDpais : Int,
    val guia : String,
    val esSeguido : Boolean? = false,
    val esCompletado : Boolean? = false
)