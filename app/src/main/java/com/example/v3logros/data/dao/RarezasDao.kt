package com.example.v3logros.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.v3logros.data.entity.PaisE
import com.example.v3logros.data.entity.RarezaE

/**
 * DAO para acceder y gestionar los datos relacionados con las entidades de [RarezaE] en la base de datos.
 */
@Dao
interface RarezasDao {

    /**
     * Inserta una lista de rarezas en la base de datos. Si ya existen, las reemplaza.
     *
     * @param rareza Lista de objetos [RarezaE] a insertar o actualizar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarRarezas(rareza: List<RarezaE>)

    /**
     * Obtiene una rareza a partir de su nombre.
     *
     * @param nombre Nombre exacto de la rareza.
     * @return Objeto [RarezaE] correspondiente al nombre, o null si no se encuentra.
     */
    @Query("SELECT * FROM rarezas WHERE nombre = :nombre LIMIT 1")
    suspend fun obtenerRarezaPorNombre(nombre: String): RarezaE?
}
