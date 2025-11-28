package com.example.v3logros.ui.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.example.v3logros.R
import com.example.v3logros.data.database.AppDatabase
import com.example.v3logros.databinding.ActivityAjustesBinding
import kotlinx.coroutines.launch

/**
 * Activity encargada de gestionar los ajustes de la aplicación.
 *
 * Permite al usuario realizar las siguientes acciones:
 * - Cambiar su nombre de usuario.
 * - Activar o desactivar notificaciones.
 * - Alternar entre tema claro y oscuro.
 * - Consultar la política de privacidad.
 *
 * Los cambios realizados se almacenan localmente mediante SharedPreferences o en la base de datos.
 */
class AjustesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAjustesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        // Aplicar tema antes de inflar vistas
        val prefs = getSharedPreferences("ajustes", MODE_PRIVATE)
        val modoGuardado = prefs.getInt("modo_tema", AppCompatDelegate.MODE_NIGHT_NO)
        AppCompatDelegate.setDefaultNightMode(modoGuardado)

        super.onCreate(savedInstanceState)
        binding = ActivityAjustesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Cambiar nombre de usuario
        binding.btnGuardarNombre.setOnClickListener {
            val nuevoNombre = binding.etNuevoNombre.text.toString().trim()

            if (nuevoNombre.isNotEmpty()) {
                lifecycleScope.launch {
                    val db = AppDatabase.getDatabase(applicationContext)
                    val usuario = db.usuarioDao().obtenerUsuario()
                    if (usuario != null) {
                        val actualizado = usuario.copy(nombre = nuevoNombre)
                        db.usuarioDao().actualizarUsuario(actualizado)
                        Toast.makeText(this@AjustesActivity, "Nombre actualizado", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show()
            }
        }

        // Notificaciones: cargar y guardar
        val notificacionesActivas = prefs.getBoolean("notificaciones_activadas", true)
        binding.switchNotificaciones.isChecked = notificacionesActivas

        binding.switchNotificaciones.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit {
                putBoolean("notificaciones_activadas", isChecked)
            }
        }

        // Preseleccionar color
        when (AppCompatDelegate.getDefaultNightMode()) {
            AppCompatDelegate.MODE_NIGHT_YES -> binding.rbOscuro.isChecked = true
            AppCompatDelegate.MODE_NIGHT_NO -> binding.rbClaro.isChecked = true
        }

        // Listener cambio de color
        binding.rgColores.setOnCheckedChangeListener { _, checkedId ->
            val modo = when (checkedId) {
                R.id.rbClaro -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.rbOscuro -> AppCompatDelegate.MODE_NIGHT_YES
                else -> return@setOnCheckedChangeListener
            }
            println("Modo seleccionado: $modo")

            prefs.edit {
                putInt("modo_tema", modo)
            }
            AppCompatDelegate.setDefaultNightMode(modo)
            recreate()
        }

        // Política de privacidad
        binding.tvPolitica.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Política de privacidad")
                .setMessage(getString(R.string.texto_politica))
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }
}