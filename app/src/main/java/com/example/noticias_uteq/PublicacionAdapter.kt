package com.example.noticias_uteq

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide

class PublicacionAdapter(
    context: Context,
    private val publicaciones: List<Publicacion>,
    private val seccion: Int
) : ArrayAdapter<Publicacion>(context, 0, publicaciones) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val layout = if (seccion == MainActivity.REVISTAS) R.layout.item_revista else R.layout.item_publicacion
        val view = convertView ?: LayoutInflater.from(context).inflate(layout, parent, false)
        val item = publicaciones[position]
        val imagen = view.findViewById<ImageView>(R.id.imagen)
        view.findViewById<TextView>(R.id.titulo).text = item.titulo ?: "Sin título"
        view.findViewById<TextView>(R.id.fecha).text = if (seccion == MainActivity.REVISTAS) {
            "Año: ${item.anio?.toString() ?: "—"}  ·  Mes: ${item.mes?.toString() ?: "—"}"
        } else {
            item.fecha_publicacion ?: "Fecha no disponible"
        }
        if (seccion != MainActivity.REVISTAS) {
            val categoria = view.findViewById<TextView>(R.id.categoria)
            categoria.visibility = if (seccion == MainActivity.NOTICIAS) View.VISIBLE else View.GONE
            categoria.text = item.categoria ?: "Noticia"
        }
        Glide.with(context).load(item.imagen)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery).centerCrop().into(imagen)
        val abrir = View.OnClickListener { abrirEnlace(item.url) }
        view.findViewById<TextView>(R.id.enlace).setOnClickListener(abrir)
        imagen.setOnClickListener(if (seccion == MainActivity.VIDEOS) abrir else null)
        return view
    }

    private fun abrirEnlace(url: String?) {
        val uri = url?.let { Uri.parse(it) }
        if (uri == null || (uri.scheme != "http" && uri.scheme != "https") || uri.host.isNullOrBlank()) {
            Toast.makeText(context, "Enlace no disponible", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No hay una aplicación para abrir el enlace", Toast.LENGTH_SHORT).show()
        }
    }
}
