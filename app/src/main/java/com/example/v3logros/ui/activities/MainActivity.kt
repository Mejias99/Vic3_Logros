package com.example.v3logros.ui.activities
import LogrosAdapter
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.v3logros.R
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.v3logros.data.database.AppDatabase
import com.example.v3logros.data.entity.UsuarioE
import com.example.v3logros.databinding.ActivityMainBinding
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate

/**
 * Actividad principal de la aplicación Vic3 Logros.
 *
 * Esta pantalla se muestra al iniciar la app y presenta un resumen visual del progreso del usuario,
 * incluyendo logros completados, seguidos recientemente, y su insignia personalizada.
 * También permite acceder a la vista de perfil, ajustes y otros apartados mediante menús de navegación.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var rvLogrosSeguidos: RecyclerView
    private lateinit var rvLogrosCompletados: RecyclerView
    private lateinit var adapterSeguidos: LogrosAdapter
    private lateinit var adapterCompletados: LogrosAdapter
    private lateinit var binding: ActivityMainBinding

    /**
     * Inicializa la vista, carga datos del usuario, aplica tema guardado,
     * y configura la navegación y el contenido visual principal.
     */
    override fun onCreate(savedInstanceState: Bundle?) {

        // Aplicar tema
        val prefs = getSharedPreferences("ajustes", MODE_PRIVATE)
        val modo = prefs.getInt("modo_tema", AppCompatDelegate.MODE_NIGHT_NO)
        AppCompatDelegate.setDefaultNightMode(modo)

        super.onCreate(savedInstanceState)
        // Conexion con activity_main.xml
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            var usuario = db.usuarioDao().obtenerUsuario()

            if (usuario == null) {
                mostrarDialogoNombreUsuario(db)

                // guardar usuario
                usuario = db.usuarioDao().obtenerUsuario()

            }

            // actualiza la ui
            binding.tvHeaderSaludo.text = "Hola, ${usuario?.nombre ?: ""}"

            // define la insignia
            val nombreInsignia = "insignia${usuario?.IDinsignia}"
            val resId = resources.getIdentifier(nombreInsignia, "drawable", packageName)

            // actualiza la ui
            binding.ivHeaderInsignia.setImageResource(resId)
        }

        // 1. Asocia las vistas del layout
        rvLogrosSeguidos = findViewById(R.id.rvLogrosSeguidos)
        rvLogrosCompletados = findViewById(R.id.rvLogrosCompletados)

        // 2. Crea los adapters vacíos
        adapterSeguidos = LogrosAdapter(emptyList())
        adapterCompletados = LogrosAdapter(emptyList())

        // 3. Configura los RecyclerView
        rvLogrosSeguidos.layoutManager = LinearLayoutManager(this)
        rvLogrosCompletados.layoutManager = LinearLayoutManager(this)
        rvLogrosSeguidos.adapter = adapterSeguidos
        rvLogrosCompletados.adapter = adapterCompletados

        // 4. Carga los datos reales desde la base de datos y el progreso general
        cargarLogros()
        cargarProgresoGeneral()

        // Al pulsar la insignia + saludo (va al perfil)
        binding.layoutPerfil.setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        // Al pulsar el icono de ajustes (va a ajustes)
        binding.ivAjustes.setOnClickListener {
            startActivity(Intent(this, AjustesActivity::class.java))
        }

        // Detectar botón pulsado y lanzar la activity correspondiente
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> {
                    // Ya está en MainActivity
                    true
                }
                R.id.nav_logros -> {
                    startActivity(Intent(this, LogrosActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_wiki -> {
                    val url = "https://vic3.paradoxwikis.com/Victoria_3_Wiki"
                    val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Refresca el saludo y la insignia del usuario al volver a la pantalla.
     */
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val usuario = db.usuarioDao().obtenerUsuario()
            if (usuario != null) {
                binding.tvHeaderSaludo.text = "Hola, ${usuario.nombre}"
                val nombreInsignia = "insignia${usuario.IDinsignia}"
                val resId = resources.getIdentifier(nombreInsignia, "drawable", packageName)
                binding.ivHeaderInsignia.setImageResource(resId)
            }
        }
    }

    /**
     * Carga los logros seguidos y completados desde la base de datos y actualiza los RecyclerViews.
     */
    private fun cargarLogros() {
        val db = AppDatabase.getDatabase(applicationContext)
        val dao = db.logroDao()

        CoroutineScope(Dispatchers.IO).launch {
            val seguidos = dao.getLogrosSeguidos()
            val completados = dao.getLogrosCompletados()

            withContext(Dispatchers.Main) {
                adapterSeguidos.updateLista(seguidos)
                adapterCompletados.updateLista(completados)
            }
        }
    }

    /**
     * Calcula y muestra el porcentaje de logros completados en la barra de progreso.
     */
    private fun cargarProgresoGeneral() {
        val db = AppDatabase.getDatabase(applicationContext)
        val dao = db.logroDao()

        CoroutineScope(Dispatchers.IO).launch {
            val total = dao.getTotalLogros()
            val completados = dao.getTotalLogrosCompletados()

            val porcentaje = if (total > 0) (completados * 100) / total else 0

            withContext(Dispatchers.Main) {
                binding.progresoLogros.progress = porcentaje
                binding.tvProgresoLogros.text = "Progreso: $porcentaje%"
            }
        }
    }

    /**
     * Muestra un diálogo al usuario para introducir su nombre si aún no existe en la base de datos.
     * Guarda el nombre en la base de datos local una vez introducido.
     */
    private fun mostrarDialogoNombreUsuario(db: AppDatabase) {
        val editText = EditText(this).apply {
            hint = "Introduce tu nombre"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }

        AlertDialog.Builder(this)
            .setTitle("Bienvenido!")
            .setMessage("Esta app no guarda datos de usuario en servidores para respetar tu privacidad, ¿Cómo te llamas?")
            .setView(editText)
            .setCancelable(false)
            .setPositiveButton("Aceptar") { _, _ ->
                val nombre = editText.text.toString().trim()
                if (nombre.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.usuarioDao().insertarUsuario(UsuarioE(nombre = nombre))
                        val usuario = db.usuarioDao().obtenerUsuario()

                        // Actualiza la UI tras guardar
                        binding.tvHeaderSaludo.text = "Hola, ${usuario?.nombre}"

                        val nombreInsignia = "insignia${usuario?.IDinsignia}"
                        val resId = resources.getIdentifier(nombreInsignia, "drawable", packageName)
                        binding.ivHeaderInsignia.setImageResource(resId)
                    }
                } else {
                    Toast.makeText(
                        this,
                        "Debes introducir un nombre para usar la app. Tranqui, no se almacenará en nuestros servidores",
                        Toast.LENGTH_SHORT
                    ).show()
                    mostrarDialogoNombreUsuario(db)
                }
            }
            .show()
    }
}