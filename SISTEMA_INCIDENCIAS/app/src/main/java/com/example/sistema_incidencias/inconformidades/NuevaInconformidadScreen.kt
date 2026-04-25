package com.example.sistema_incidencias.inconformidades

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.sistema_incidencias.comunes.AppTopBar
import com.example.sistema_incidencias.comunes.RetrofitClient
import com.example.sistema_incidencias.tipos.Tipo
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaInconformidadScreen(empleadoId: Int, onNavigateBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf("media") }
    var tipoId by remember { mutableStateOf<Int?>(null) }
    
    val prioridades = listOf("Baja", "Media", "Alta", "Critica")
    var prioridadSeleccionada by remember { mutableStateOf(prioridades[1]) } // Media por defecto
    
    var tipos by remember { mutableStateOf<List<Tipo>>(emptyList()) }
    var expandedTipo by remember { mutableStateOf(false) }
    var expandedPrioridad by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            tipos = RetrofitClient.instance.getTipos()
        } catch (e: Exception) {
            Toast.makeText(context, "Error al cargar tipos", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = "NUEVA INCONFORMIDAD", onBackClick = onNavigateBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de Tipo (Exposed Dropdown Menu)
            ExposedDropdownMenuBox(
                expanded = expandedTipo,
                onExpandedChange = { expandedTipo = !expandedTipo }
            ) {
                OutlinedTextField(
                    value = tipos.find { it.id == tipoId }?.nombre ?: "Seleccionar Tipo",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTipo) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedTipo,
                    onDismissRequest = { expandedTipo = false }
                ) {
                    tipos.forEach { tipo ->
                        DropdownMenuItem(
                            text = { Text(tipo.nombre) },
                            onClick = {
                                tipoId = tipo.id
                                expandedTipo = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Selector de Prioridad (Baja, Media, Alta, Critica)
            ExposedDropdownMenuBox(
                expanded = expandedPrioridad,
                onExpandedChange = { expandedPrioridad = !expandedPrioridad }
            ) {
                OutlinedTextField(
                    value = prioridadSeleccionada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Prioridad") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPrioridad) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedPrioridad,
                    onDismissRequest = { expandedPrioridad = false }
                ) {
                    prioridades.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p) },
                            onClick = {
                                prioridadSeleccionada = p
                                expandedPrioridad = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (titulo.isNotEmpty() && descripcion.isNotEmpty() && tipoId != null) {
                        scope.launch {
                            try {
                                val nueva = Inconformidad(
                                    empleado_id = empleadoId,
                                    tipo_id = tipoId!!,
                                    titulo = titulo,
                                    descripcion = descripcion,
                                    prioridad = prioridadSeleccionada.lowercase()
                                )
                                RetrofitClient.instance.createInconformidad(nueva)
                                Toast.makeText(context, "Registro Exitoso", Toast.LENGTH_LONG).show()
                                onNavigateBack()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error al registrar", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("REGISTRAR")
            }
        }
    }
}
