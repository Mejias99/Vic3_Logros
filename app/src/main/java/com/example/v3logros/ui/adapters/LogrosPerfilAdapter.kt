package com.example.v3logros.ui.adapters

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.v3logros.R
import com.example.v3logros.data.entity.LogrosE
import com.example.v3logros.databinding.ItemLogroPerfilBinding

/**
 * Adaptador para mostrar logros completados del usuario en la vista de perfil.
 * Cada logro se presenta con su nombre, rareza y una imagen desaturada.
 *
 * @param logros Lista inicial de logros a mostrar.
 */
class LogrosPerfilAdapter(private var logros: List<LogrosE>) :
    RecyclerView.Adapter<LogrosPerfilAdapter.LogroViewHolder>() {

    /**
     * ViewHolder que contiene la vista de un logro en el perfil.
     *
     * @param binding Enlace con la vista definida en el layout item_logro_perfil.xml
     */
    inner class LogroViewHolder(val binding: ItemLogroPerfilBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * Crea un nuevo ViewHolder al inflar el layout correspondiente.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogroViewHolder {
        val binding = ItemLogroPerfilBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogroViewHolder(binding)
    }

    /**
     * Asocia un logro con su vista.
     *
     * - Muestra nombre y rareza.
     * - Carga la imagen correspondiente.
     * - Aplica filtro de desaturación para indicar logro completado.
     */
    override fun onBindViewHolder(holder: LogroViewHolder, position: Int) {
        val logro = logros[position]
        val ctx = holder.itemView.context

        holder.binding.tvTituloLogro.text = logro.nombre
        holder.binding.tvRarezaLogro.text = "Rareza: ${logro.IDrareza}"

        val nombreImagen = logro.imagen.substringBeforeLast(".")
        val resId = ctx.resources.getIdentifier(nombreImagen, "drawable", ctx.packageName)
        holder.binding.ivImagenLogro.setImageResource(
            if (resId != 0) resId else R.drawable.ic_launcher_background
        )

        val matrix = ColorMatrix().apply { setSaturation(0f) }
        holder.binding.ivImagenLogro.colorFilter = ColorMatrixColorFilter(matrix)
    }

    /**
     * Devuelve el número total de logros a mostrar.
     */
    override fun getItemCount(): Int = logros.size

    /**
     * Actualiza la lista de logros y notifica los cambios al RecyclerView.
     *
     * @param nuevaLista Lista actualizada de logros.
     */
    fun updateLista(nuevaLista: List<LogrosE>) {
        logros = nuevaLista
        notifyDataSetChanged()
    }
}