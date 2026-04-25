package com.example.sistema_incidencias.inconformidades

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sistema_incidencias.comunes.AppTopBar
import com.example.sistema_incidencias.comunes.StatusBadge
import com.example.sistema_incidencias.comunes.RetrofitClient
import com.example.sistema_incidencias.comunes.DataStoreManager
import com.example.sistema_incidencias.comunes.UpdateEstadoRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DetalleInconformidadScreen(inconformidadId: Int, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dataStoreManager = remember { DataStoreManager(context) }
    var inconformidad by remember { mutableStateOf<Inconformidad?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isUpdating by remember { mutableStateOf(false) }

    fun cargarDetalle() {
        scope.launch {
            isLoading = true
            try {
                val todas = RetrofitClient.instance.getInconformidades()
                inconformidad = todas.find { it.id == inconformidadId }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar detalle", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(inconformidadId) {
        cargarDetalle()
    }

    Scaffold(
        topBar = { AppTopBar(title = "DETALLE DE INCONFORMIDAD", onBackClick = onNavigateBack) }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (inconformidad != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(text = inconformidad!!.titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusBadge(text = inconformidad!!.estado ?: "ABIERTA", isStatus = true)
                    StatusBadge(text = inconformidad!!.prioridad, isStatus = false)
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                InfoRow(label = "Descripción", value = inconformidad!!.descripcion)
                InfoRow(label = "Tipo", value = inconformidad!!.tipo_nombre ?: "N/A")
                InfoRow(label = "Reportado por", value = inconformidad!!.empleado_nombre ?: "N/A")
                
                val fechaOriginal = inconformidad!!.fecha_reporte
                if (fechaOriginal != null) {
                    InfoRow(label = "Fecha", value = formatearSoloFecha(fechaOriginal))
                } else {
                    InfoRow(label = "Fecha", value = "N/A")
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Botón para cerrar inconformidad
                if (inconformidad!!.estado?.lowercase() != "cerrada") {
                    Button(
                        onClick = {
                            scope.launch {
                                isUpdating = true
                                try {
                                    val empleadoId = dataStoreManager.empleadoId.first()
                                    if (empleadoId != null) {
                                        RetrofitClient.instance.updateEstadoInconformidad(
                                            id = inconformidadId,
                                            body = UpdateEstadoRequest(
                                                estado = "cerrada",
                                                empleado_id = empleadoId
                                            )
                                        )
                                        Toast.makeText(context, "Inconformidad cerrada correctamente", Toast.LENGTH_SHORT).show()
                                        cargarDetalle() // Recargar para actualizar UI
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error al cerrar: ${e.message}", Toast.LENGTH_LONG).show()
                                } finally {
                                    isUpdating = false
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        enabled = !isUpdating
                    ) {
                        if (isUpdating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("CERRAR INCONFORMIDAD")
                        }
                    }
                } else {
                    // Mensaje informativo si ya está cerrada
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "ESTA INCONFORMIDAD YA SE ENCUENTRA CERRADA",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

fun formatearSoloFecha(fechaInput: String): String {
    val formats = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd"
    )

    var date: Date? = null
    for (format in formats) {
        try {
            val parser = SimpleDateFormat(format, Locale.getDefault())
            if (format.contains("'Z'")) {
                parser.timeZone = TimeZone.getTimeZone("UTC")
            }
            date = parser.parse(fechaInput)
            if (date != null) break
        } catch (e: Exception) {
        }
    }

    return if (date != null) {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(date)
    } else {
        fechaInput
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
    }
}
