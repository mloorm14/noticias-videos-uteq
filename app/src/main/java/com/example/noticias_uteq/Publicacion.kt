package com.example.noticias_uteq

import kotlinx.serialization.Serializable

@Serializable
data class Publicacion(
    val titulo: String? = null,
    val categoria: String? = null,
    val fecha_publicacion: String? = null,
    val anio: Int? = null,
    val mes: Int? = null,
    val url: String? = null,
    val imagen: String? = null
)
