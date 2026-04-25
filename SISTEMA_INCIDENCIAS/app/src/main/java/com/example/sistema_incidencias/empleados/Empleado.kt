package com.example.sistema_incidencias.empleados

data class Empleado(
    val id: Int,
    val nombre: String,
    val email: String,
    val departamento: String,
    val puesto: String
)
