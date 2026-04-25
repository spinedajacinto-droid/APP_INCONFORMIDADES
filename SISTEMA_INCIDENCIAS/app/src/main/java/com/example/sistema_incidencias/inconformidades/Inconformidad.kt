package com.example.sistema_incidencias.inconformidades

data class Inconformidad(
    val id: Int? = null,
    val empleado_id: Int,
    val tipo_id: Int,
    val titulo: String,
    val descripcion: String,
    val estado: String? = "abierta",
    val prioridad: String,
    val fecha_reporte: String? = null,
    val empleado_nombre: String? = null,
    val tipo_nombre: String? = null
)

data class InconformidadResponse(
    val id: Int,
    val message: String
)
