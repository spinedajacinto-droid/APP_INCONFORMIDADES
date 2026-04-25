package com.example.sistema_incidencias.inconformidades

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

@Composable
fun SeguimientoScreen(empleadoId: Int, onNavigateToDetalle: (Int) -> Unit, onNavigateBack: () -> Unit) {
    val context = LocalContext.current
    var inconformidades by remember { mutableStateOf<List<Inconformidad>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val all = RetrofitClient.instance.getInconformidades()
            // Filtramos por el empleado logueado
            inconformidades = all.filter { it.empleado_id == empleadoId }
        } catch (e: Exception) {
            Toast.makeText(context, "Error al cargar datos", Toast.LENGTH_SHORT).show()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = "MIS INCONFORMIDADES", onBackClick = onNavigateBack) }
    ) { innerPadding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(inconformidades) { item ->
                    InconformidadItem(item, onClick = { item.id?.let { onNavigateToDetalle(it) } })
                }
            }
        }
    }
}

@Composable
fun InconformidadItem(item: Inconformidad, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = item.descripcion, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusBadge(text = item.estado ?: "ABIERTA", isStatus = true)
                StatusBadge(text = item.prioridad, isStatus = false)
            }
        }
    }
}
