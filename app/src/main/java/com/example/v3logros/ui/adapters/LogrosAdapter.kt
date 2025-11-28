import android.content.Intent
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.v3logros.R
import com.example.v3logros.data.entity.LogrosE
import com.example.v3logros.ui.activities.GuiasActivity

/**
 * Adaptador para mostrar una lista de logros en un RecyclerView.
 * Cada ítem incluye una imagen y el nombre del logro, y permite acceder a su guía al hacer clic.
 *
 * @param logros Lista de logros a mostrar.
 */
class LogrosAdapter(private var logros: List<LogrosE>) :
    RecyclerView.Adapter<LogrosAdapter.LogroViewHolder>() {

    /**
     * ViewHolder que representa cada logro en la lista.
     *
     * @param view Vista inflada del ítem.
     */
    inner class LogroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivImagenLogro: ImageView = itemView.findViewById(R.id.ivImagenLogro)
        val tvNombreLogro: TextView = itemView.findViewById(R.id.tvNombreLogro)

    }

    /**
     * Crea una nueva instancia de ViewHolder inflando el layout correspondiente.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_logro, parent, false)
        return LogroViewHolder(view)
    }

    /**
     * Devuelve el número total de elementos en la lista.
     */
    override fun getItemCount():Int = logros.size

    /**
     * Asocia los datos de un logro con su vista correspondiente.
     *
     * - Carga la imagen desde los recursos.
     * - Aplica desaturación si el logro está completado.
     * - Al hacer clic en la imagen, se abre la GuiasActivity con detalles del logro.
     */
    override fun onBindViewHolder(holder: LogroViewHolder, position: Int) {
        val logro = logros[position]
        holder.tvNombreLogro.text = logro.nombre

        // Cargar imagen desde drawable si existe
        val context = holder.itemView.context
        val nombreImagen = logro.imagen.substringBeforeLast(".").lowercase() // "logro.jpg" → "logro"
        Log.d("Archivo", "Buscando recurso: $nombreImagen") // QUITAR
        Log.d("Archivo", "Nombre en DB: ${logro.imagen}") // QUITAR
        val imagenResourceId = context.resources.getIdentifier(nombreImagen, "drawable", context.packageName)
        Log.d("CargaImagen", "Cargando imagen: $nombreImagen → id: $imagenResourceId") // QUITAR
        if (imagenResourceId == 0) {
            Log.e("ImagenNoCargada", "No se encontró drawable para $nombreImagen")
        }
        holder.ivImagenLogro.setImageResource(
            if (imagenResourceId != 0) imagenResourceId else R.drawable.ic_launcher_background
        )

        // Desaturar si está completado
        if (logro.esCompletado == false) {
            holder.ivImagenLogro.clearColorFilter()
        } else {
            val matrix = ColorMatrix()
            matrix.setSaturation(0f)
            holder.ivImagenLogro.colorFilter = ColorMatrixColorFilter (matrix)
        }

        holder.ivImagenLogro.setOnClickListener {
            val intent = Intent(holder.itemView.context, GuiasActivity::class.java)
            intent.putExtra("LOGRO_ID", logro.id) // <- clave
            holder.itemView.context.startActivity(intent)
        }
    }

    /**
     * Actualiza la lista de logros y notifica los cambios al RecyclerView.
     *
     * @param nuevaLista Nueva lista de logros a mostrar.
     */
    fun updateLista(nuevaLista: List<LogrosE>) {
        logros = nuevaLista
        notifyDataSetChanged()
    }
}