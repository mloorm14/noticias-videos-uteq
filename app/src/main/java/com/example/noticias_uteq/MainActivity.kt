package com.example.noticias_uteq

import android.os.Bundle
import android.view.View
import android.widget.Button
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.widget.ListView
import android.widget.TextView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.SystemBarStyle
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
    private lateinit var retry: Button
    private lateinit var progress: View
    private val positions = IntArray(3)
    private val offsets = IntArray(3)
    private var seccion = NOTICIAS

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        lista = findViewById(R.id.lista)
        mensaje = findViewById(R.id.mensaje)
        retry = findViewById(R.id.retry)
        progress = findViewById(R.id.progress)
        retry.setOnClickListener { cargar(seccion) }
        val nav = findViewById<BottomNavigationView>(R.id.navigation)
        val ids = listOf(R.id.noticias, R.id.videos, R.id.revistas)
        seccion = savedInstanceState?.getInt("seccion") ?: NOTICIAS
        savedInstanceState?.getIntArray("positions")?.copyInto(positions)
        savedInstanceState?.getIntArray("offsets")?.copyInto(offsets)
        nav.selectedItemId = ids[seccion]
        nav.setOnItemSelectedListener {
            val index = ids.indexOf(it.itemId)
            if (index != seccion) cargar(index)
            true
        }
        cargar(seccion)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        recordarPosicion()
        outState.putIntArray("positions", positions)
        outState.putIntArray("offsets", offsets)
        outState.putInt("seccion", seccion)
        super.onSaveInstanceState(outState)
    }

    private fun recordarPosicion() {
        val first = lista.getChildAt(0) ?: return
        positions[seccion] = lista.firstVisiblePosition
        offsets[seccion] = first.top
    }

    private fun cargar(index: Int) {
        recordarPosicion()
        seccion = index
        consulta?.cancel()
        retry.visibility = View.GONE
        progress.visibility = View.VISIBLE
        findViewById<TextView>(R.id.tituloSeccion).setText(
            listOf(R.string.latest, R.string.weekly, R.string.library)[index]
        )
        lista.adapter = null
        mensaje.visibility = View.VISIBLE
        mensaje.setText(R.string.loading)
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
                lista.setSelectionFromTop(positions[index], offsets[index])
                lista.alpha = 0f
                lista.animate().alpha(1f).setDuration(140).start()
                progress.visibility = View.GONE
                mensaje.setText(R.string.empty)
                mensaje.visibility = if (publicaciones.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                progress.visibility = View.GONE
                retry.visibility = View.VISIBLE
                mensaje.setText(R.string.error)
            }
        }
    }
}
