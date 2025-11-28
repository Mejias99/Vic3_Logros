package com.example.v3logros.data.dao

import androidx.room.*
import com.example.v3logros.data.entity.PaisE

/**
 * DAO para gestionar las operaciones sobre la entidad [PaisE] en la base de datos Room.
 */
@Dao
interface PaisesDao {

    /**
     * Inserta la lista de países en la base de datos.
     *
     * @param paises Lista de objetos [PaisE] a insertar.
     */
    @Insert
    suspend fun insertarPaises(paises: List<PaisE>)
}