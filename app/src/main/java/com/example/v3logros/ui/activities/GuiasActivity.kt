package com.example.v3logros.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.v3logros.data.database.AppDatabase
import com.example.v3logros.databinding.ActivityGuiasBinding
import com.example.v3logros.ui.viewmodels.LogrosViewModel
import kotlinx.coroutines.launch
import com.example.v3logros.ui.components.SwipeToConfirmButton

/**
 * Activity que muestra la guía detallada para un logro específico del juego.
 *
 * Esta pantalla solo se lanza desde otras Activities (como LogrosActivity) y recibe un ID de logro mediante intent.
 * Utiliza un ViewModel para obtener los datos del logro desde la base de datos y los muestra al usuario.
 * Incluye un botón interactivo (SwipeToConfirmButton) para marcar el logro como completado.
 */
class GuiasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuiasBinding
    private lateinit var viewModel: LogrosViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuiasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val logroId = intent.getIntExtra("LOGRO_ID", -1)
        if (logroId == -1) {
            finish()
            return
        }

        // Inicializar ViewModel con DAO
        val logrosDao = AppDatabase.getDatabase(this).logroDao()
        val usuarioDao = AppDatabase.getDatabase(this).usuarioDao()

        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LogrosViewModel(logrosDao, usuarioDao) as T
            }
        })[LogrosViewModel::class.java]

        // Obtener y mostrar el logro
        lifecycleScope.launch {
            val logro = viewModel.getLogroPorId(logroId)
            if (logro != null) {
                binding.tvTituloGuia.text = logro.nombre
                binding.tvDescripcionGuia.text = logro.descripcion
                binding.tvGuiaLogro.text = logro.guia
                binding.swipeButtonCompose.setContent {
                    SwipeToConfirmButton(
                        onSwipeComplete = {
                            lifecycleScope.launch {
                                val dao = AppDatabase.getDatabase(this@GuiasActivity).logroDao()
                                dao.marcarComoCompletado(logroId)
                                viewModel.actualizarInsigniaSiEsNecesario()
                                Toast.makeText(this@GuiasActivity, "¡Logro completado!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
                val nombreImagen = logro.imagen.substringBeforeLast(".")
                val resId = resources.getIdentifier(nombreImagen, "drawable", packageName)
                if (resId != 0) {
                    binding.ivImagenGuia.setImageResource(resId)
                }
            } else {
                finish() // Logro no encontrado
            }
        }
        /*binding.swipeButton.setOnActiveListener {
            // Marcar logro como completado en la base de datos
            lifecycleScope.launch {
                val dao = AppDatabase.getDatabase(this@GuiasActivity).logroDao()
                val logroId = intent.getIntExtra("LOGRO_ID", -1)
                dao.marcarComoCompletado(logroId)
                Toast.makeText(this@GuiasActivity, "¡Logro completado!", Toast.LENGTH_SHORT).show()
            }
        }*/
    }
}