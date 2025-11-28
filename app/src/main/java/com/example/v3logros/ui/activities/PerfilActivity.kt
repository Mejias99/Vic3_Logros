package com.example.v3logros.ui.activities

import LogrosAdapter
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.v3logros.databinding.ActivityPerfilBinding
import com.example.v3logros.data.database.AppDatabase
import kotlinx.coroutines.launch
import com.example.v3logros.ui.adapters.LogrosPerfilAdapter

/**
 * Activity encargada de mostrar el perfil del usuario.
 *
 * Muestra:
 * - Nombre e insignia.
 * - Estadisticas (Completados, En seguimiento, rareza media y logro más raro).
 * - Logros Completados.
 */
class PerfilActivity : AppCompatActivity() {

    private lateinit var adapter: LogrosPerfilAdapter
    private lateinit var binding: ActivityPerfilBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val usuario = db.usuarioDao().obtenerUsuario()
            val dao = db.logroDao()

            // Nombre y insignia
            binding.tvNombreUsuarioPerfil.text = usuario?.nombre ?: ""
            val nombreInsignia = "insignia${usuario?.IDinsignia ?: 1}"
            val resId = resources.getIdentifier(nombreInsignia, "drawable", packageName)
            binding.ivInsigniaPerfil.setImageResource(resId)

            // Estadísticas
            val completados = dao.getLogrosCompletados()
            val seguidos = dao.getLogrosSeguidos()

            val rarezas = completados.map { it.IDrareza }
            val rarezaMedia = if (rarezas.isNotEmpty()) rarezas.average() else 0.0
            val logroMasRaro = completados.minByOrNull { it.IDrareza }?.nombre ?: "---"

            binding.tvLogrosCompletados.text = "Completados: ${completados.size}"
            binding.tvLogrosSeguidos.text = "En seguimiento: ${seguidos.size}"
            binding.tvRarezaMedia.text = "Rareza media: ${"%.2f".format(rarezaMedia)}%"
            binding.tvLogroMasRaro.text = "Logro más raro: $logroMasRaro"
        }

        // Mostrar logros completados
        adapter = LogrosPerfilAdapter(emptyList())
        binding.rvLogrosCompletadosPerfil.adapter = adapter
        binding.rvLogrosCompletadosPerfil.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            val completados = AppDatabase.getDatabase(applicationContext).logroDao().getLogrosCompletados()
            adapter.updateLista(completados)
        }
    }
}
