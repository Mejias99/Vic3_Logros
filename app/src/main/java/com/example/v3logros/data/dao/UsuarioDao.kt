package com.example.v3logros.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.v3logros.data.entity.PaisE
import com.example.v3logros.data.entity.UsuarioE

/**
 * DAO encargado de las operaciones CRUD relacionadas con la entidad [UsuarioE].
 */
@Dao
interface UsuarioDao {

    /**
     * Inserta un usuario en la base de datos.
     * Si ya existe uno con el mismo ID, lo reemplaza.
     *
     * @param usuario Objeto [UsuarioE] a insertar o reemplazar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarUsuario(usuario: UsuarioE)

    /**
     * Recupera el usuario almacenado en la base de datos.
     *
     * @return Objeto [UsuarioE] si existe, o null si no hay ninguno.
     */
    @Query("SELECT * FROM UsuarioE LIMIT 1")
    suspend fun obtenerUsuario(): UsuarioE?

    /**
     * Actualiza los datos del usuario en la base de datos.
     *
     * @param usuario Objeto [UsuarioE] con los datos actualizados.
     */
    @Update
    suspend fun actualizarUsuario(usuario: UsuarioE)
}