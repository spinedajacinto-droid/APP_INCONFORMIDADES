package com.example.sistema_incidencias.comunes

import com.example.sistema_incidencias.empleados.Empleado
import com.example.sistema_incidencias.inconformidades.Inconformidad
import com.example.sistema_incidencias.inconformidades.InconformidadResponse
import com.example.sistema_incidencias.tipos.Tipo
import retrofit2.http.*

interface ApiService {
    @GET("empleados")
    suspend fun getEmpleados(): List<Empleado>

    @GET("inconformidades")
    suspend fun getInconformidades(): List<Inconformidad>

    @POST("inconformidades")
    suspend fun createInconformidad(@Body inconformidad: Inconformidad): InconformidadResponse

    @GET("tipos")
    suspend fun getTipos(): List<Tipo>

    @PATCH("inconformidades/{id}/estado")
    suspend fun updateEstadoInconformidad(
        @Path("id") id: Int,
        @Body body: UpdateEstadoRequest
    ): InconformidadResponse
}

data class UpdateEstadoRequest(
    val estado: String,
    val empleado_id: Int
)
