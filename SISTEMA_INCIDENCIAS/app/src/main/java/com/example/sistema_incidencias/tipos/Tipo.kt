package com.example.sistema_incidencias.tipos

data class Tipo(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val nivel_gravedad: Int,
    val activo: Int
)
