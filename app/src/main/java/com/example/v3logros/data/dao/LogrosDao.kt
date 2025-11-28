package com.example.v3logros.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.v3logros.data.entity.LogrosE
import kotlinx.coroutines.flow.Flow

/**
 * DAO para acceder a los datos de la entidad [LogrosE] en la base de datos Room.
 * Contiene operaciones de inserción, consulta y actualización sobre los logros.
 */
@Dao
interface LogrosDao {

    /**
     * Inserta una lista de logros en la base de datos.
     * Si ya existen, los reemplaza.
     *
     * @param logros Lista de logros a insertar.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarLogros(logros: List<LogrosE>)

    /**
     * Devuelve un flujo en tiempo real con los logros completados.
     *
     * @return Flow con la lista de logros marcados como completados.
     */
    @Query("SELECT * FROM logros WHERE esCompletado = 1")
    fun obtenerLogrosCompletados(): Flow<List<LogrosE>>

    /**
     * Devuelve un flujo con todos los logros registrados.
     *
     * @return Flow con todos los logros de la base de datos.
     */
    @Query("SELECT * FROM logros")
    fun obtenerTodosLosLogros(): Flow<List<LogrosE>>

    /**
     * Devuelve los últimos 3 logros marcados como seguidos.
     *
     * @return Lista de logros seguidos más recientes.
     */
    @Query("SELECT * FROM logros WHERE esSeguido = 1 ORDER BY id DESC LIMIT 3")
    suspend fun getLogrosSeguidos(): List<LogrosE>

    /**
     * Devuelve los últimos 3 logros marcados como completados.
     *
     * @return Lista de logros completados más recientes.
     */
    @Query("SELECT * FROM logros WHERE esCompletado = 1 ORDER BY id DESC LIMIT 3")
    suspend fun getLogrosCompletados(): List<LogrosE>

    /**
     * Obtiene un logro específico por su ID.
     *
     * @param id ID del logro.
     * @return Objeto [LogrosE] correspondiente o null si no existe.
     */
    @Query("SELECT * FROM logros WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): LogrosE?

    /**
     * Marca como completado un logro por su ID.
     *
     * @param id ID del logro a actualizar.
     */
    @Query("UPDATE logros SET esCompletado = 1 WHERE id = :id")
    suspend fun marcarComoCompletado(id: Int)

    /**
     * Devuelve el número total de logros registrados.
     *
     * @return Total de logros en la base de datos.
     */
    @Query("SELECT COUNT(*) FROM logros")
    suspend fun getTotalLogros(): Int

    /**
     * Devuelve el número de logros que se han completado.
     *
     * @return Total de logros completados.
     */
    @Query("SELECT COUNT(*) FROM logros WHERE esCompletado = 1")
    suspend fun getTotalLogrosCompletados(): Int
}