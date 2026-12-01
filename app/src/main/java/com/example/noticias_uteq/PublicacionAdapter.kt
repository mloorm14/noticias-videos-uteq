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

    private val locale = java.util.Locale.forLanguageTag("es-EC")
    private val months = java.text.DateFormatSymbols(locale).months
    private val inputDate = java.text.SimpleDateFormat("yyyy-MM-dd", locale).apply { isLenient = false }
    private val displayDate = java.text.SimpleDateFormat("d 'de' MMMM 'de' yyyy", locale)

    override fun getViewTypeCount() = 2
    override fun getItemViewType(position: Int) = if (seccion == MainActivity.NOTICIAS && position > 0) 1 else 0

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val layout = when {
            seccion == MainActivity.REVISTAS -> R.layout.item_revista
            seccion == MainActivity.VIDEOS -> R.layout.item_video
            position == 0 -> R.layout.item_publicacion
            else -> R.layout.item_breve
        }
        val view = convertView ?: LayoutInflater.from(context).inflate(layout, parent, false)
        val item = publicaciones[position]
        val imagen = view.findViewById<ImageView>(R.id.imagen)
        view.findViewById<TextView>(R.id.titulo).text = item.titulo ?: "Sin título"
        val fecha = if (seccion == MainActivity.REVISTAS) {
            listOfNotNull(item.mes?.takeIf { it in 1..12 }?.let { months[it - 1] }, item.anio?.toString()).joinToString(" · ")
        } else {
            item.fecha_publicacion?.let { raw ->
                runCatching { displayDate.format(requireNotNull(inputDate.parse(raw.take(10)))) }.getOrDefault(raw)
            }
        }
        view.findViewById<TextView>(R.id.fecha).apply {
            text = fecha
            visibility = if (fecha.isNullOrBlank()) View.GONE else View.VISIBLE
        }
        view.findViewById<TextView>(R.id.categoria).apply {
            text = item.categoria
            visibility = if (item.categoria.isNullOrBlank()) View.GONE else View.VISIBLE
        }
        if (layout == R.layout.item_video || layout == R.layout.item_publicacion) {
            val frame = imagen.parent as View
            val width = parent.width - parent.paddingLeft - parent.paddingRight
            if (width > 0) frame.layoutParams = frame.layoutParams.apply {
                height = if (layout == R.layout.item_video) width * 9 / 16 else width / 2
            }
        }
        val request = Glide.with(imagen).load(item.imagen)
            .placeholder(R.drawable.ic_noticias).error(R.drawable.ic_noticias)
        imagen.scaleType = ImageView.ScaleType.CENTER
        if (seccion == MainActivity.REVISTAS) request.fitCenter().into(imagen)
        else request.centerCrop().into(imagen)
        view.isFocusable = true
        view.setOnClickListener { abrirEnlace(item.url) }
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
