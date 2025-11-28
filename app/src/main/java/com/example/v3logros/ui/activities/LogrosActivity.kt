package com.example.v3logros.ui.activities

import LogrosAdapter
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.v3logros.R
import com.example.v3logros.data.database.AppDatabase
import com.example.v3logros.databinding.ActivityLogrosBinding
import com.example.v3logros.ui.viewmodels.LogrosViewModel
import kotlinx.coroutines.launch

/**
 * Activity encargada de mostrar los logros.
 *
 * Permite al usuario realizar las siguientes acciones:
 * - Consultar todos los logros.
 * - Filtrar logros por nombre a través de un buscador.
 * - Acceder a la guía de cada logro al pulsar encima.
 * - Opción "Mostrar completados" en forma de check.
 */
class LogrosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogrosBinding
    private lateinit var viewModel: LogrosViewModel
    private lateinit var adapter: LogrosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar ViewBinding
        binding = ActivityLogrosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar ViewModel con DAO
        val logrosDao = AppDatabase.getDatabase(this).logroDao()
        val usuarioDao = AppDatabase.getDatabase(this).usuarioDao()
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LogrosViewModel(logrosDao, usuarioDao) as T
            }
        })[LogrosViewModel::class.java]

        // Configurar RecyclerView
        adapter = LogrosAdapter(emptyList())
        binding.rvLogros.adapter = adapter
        binding.rvLogros.layoutManager = LinearLayoutManager(this)

        // Observador de logros filtrados
        lifecycleScope.launch {
            viewModel.logrosFiltrados.collect { logros ->
                adapter.updateLista(logros)
            }
        }

        // Mostrar/ocultar logros completados
        binding.cbMostrarCompletados.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setMostrarCompletados(isChecked)
        }

        // Filtro por nombre
        binding.etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setFiltroNombre(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Bottom Navigation
        binding.bottomNavigation.selectedItemId = R.id.nav_logros

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_logros -> true // Ya estás aquí
                R.id.nav_wiki -> {
                    val url = "https://vic3.paradoxwikis.com/Victoria_3_Wiki"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }

        // Marcar el ítem actual
        binding.bottomNavigation.selectedItemId = R.id.nav_logros
    }
}