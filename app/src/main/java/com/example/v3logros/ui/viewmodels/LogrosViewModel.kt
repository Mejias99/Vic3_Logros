package com.example.v3logros.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.v3logros.data.dao.LogrosDao
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import com.example.v3logros.data.dao.UsuarioDao
import com.example.v3logros.data.entity.LogrosE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

/**
 * ViewModel que gestiona la lógica relacionada con los logros.
 * Permite filtrar y observar logros en función de su estado (completado o no)
 * y por nombre, así como recuperar un logro específico por su ID.
 *
 * @param logrosDao Instancia del DAO de logros para acceder a la base de datos.
 */
class LogrosViewModel(private val logrosDao: LogrosDao, private val usuarioDao: UsuarioDao) : ViewModel() {

    /** Estado interno que indica si se deben mostrar los logros completados. */
    private val _mostrarCompletados = MutableStateFlow(false)

    /** Estado interno para el filtro por nombre de logro. */
    private val _filtroNombre = MutableStateFlow("")

    /**
     * Flujo observable que combina todos los logros con los filtros activos,
     * devolviendo solo los que coinciden con el nombre y el estado de completado.
     */
    val logrosFiltrados: StateFlow<List<LogrosE>> = combine(
        logrosDao.obtenerTodosLosLogros(),
        _mostrarCompletados,
        _filtroNombre
    ) { logros, mostrarCompletados, filtro ->
        logros.filter {
            (mostrarCompletados || it.esCompletado != true) &&
                    it.nombre.contains(filtro, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    /**
     * Actualiza el estado para indicar si se deben mostrar los logros completados.
     *
     * @param valor true para mostrar logros completados, false para ocultarlos.
     */
    fun setMostrarCompletados(valor: Boolean) {
        _mostrarCompletados.value = valor
    }

    /**
     * Actualiza el filtro de búsqueda por nombre de logro.
     *
     * @param valor Cadena que debe contener el nombre del logro.
     */
    fun setFiltroNombre(valor: String) {
        _filtroNombre.value = valor
    }

    /**
     * Obtiene un logro específico por su ID desde la base de datos.
     *
     * @param id Identificador del logro.
     * @return Instancia del logro si existe, o null si no se encuentra.
     */
    suspend fun getLogroPorId(id: Int): LogrosE? {
        return logrosDao.getById(id)
    }
    /**
     * Actualiza la insignia del usuario según el número de logros que ha completado.
     *
     * @param usuario obtiene la instancia del usuario.
     * @param logrosCompletados obtiene los logros completados
     * @param nuevaInsigniaId id de la insignia
     */
    fun actualizarInsigniaSiEsNecesario() {
        viewModelScope.launch {
            val usuario = usuarioDao.obtenerUsuario()
            val logrosCompletados = logrosDao.obtenerLogrosCompletados().first().size

            val nuevaInsigniaId = when (logrosCompletados) {
                in 0..19 -> 1
                in 20..39 -> 2
                in 40..59 -> 3
                in 60..79 -> 4
                else -> 5
            }

            if (usuario != null && usuario.IDinsignia != nuevaInsigniaId) {
                usuarioDao.actualizarUsuario(usuario.copy(IDinsignia = nuevaInsigniaId))
            }
        }
    }
}