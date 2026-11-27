package com.example.noticias_uteq

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    companion object {
        const val NOTICIAS = 0
        const val VIDEOS = 1
        const val REVISTAS = 2
    }

    private var consulta: Job? = null
    private lateinit var lista: ListView
    private lateinit var mensaje: TextView
    private lateinit var botones: List<Button>
    private var seccion = NOTICIAS

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        lista = findViewById(R.id.lista)
        mensaje = findViewById(R.id.mensaje)
        botones = listOf(findViewById(R.id.btnNoticias), findViewById(R.id.btnVideos), findViewById(R.id.btnRevistas))
        botones.forEachIndexed { index, button -> button.setOnClickListener { cargar(index) } }
        cargar(savedInstanceState?.getInt("seccion") ?: NOTICIAS)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("seccion", seccion)
        super.onSaveInstanceState(outState)
    }

    private fun cargar(index: Int) {
        seccion = index
        consulta?.cancel()
        botones.forEachIndexed { i, button -> button.alpha = if (i == index) 1f else 0.65f }
        findViewById<TextView>(R.id.tituloSeccion).text =
            listOf("Noticias UTEQ", "Videos semanales", "Revistas mensuales")[index]
        lista.adapter = null
        mensaje.visibility = View.VISIBLE
        mensaje.text = "Cargando..."
        consulta = lifecycleScope.launch {
            try {
                val tabla = listOf("noticias", "videos_youtube", "revistas")[index]
                val publicaciones = SupabaseManager.client.from(tabla).select {
                    if (index == REVISTAS) {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                    } else {
                        order("fecha_publicacion", Order.DESCENDING)
                    }
                    limit(10)
                }.decodeList<Publicacion>()
                lista.adapter = PublicacionAdapter(this@MainActivity, publicaciones, index)
                mensaje.text = if (publicaciones.isEmpty()) "No hay publicaciones disponibles." else ""
                mensaje.visibility = if (publicaciones.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje.text = "No se pudieron cargar los datos. Comprueba tu conexión e inténtalo de nuevo."
            }
        }
    }
}
