package com.example.sistema_incidencias.main

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.example.sistema_incidencias.comunes.DataStoreManager
import com.example.sistema_incidencias.comunes.RetrofitClient
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(dataStoreManager: DataStoreManager, onLoginSuccess: () -> Unit) {
    var empleadoId by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Iniciar Sesión", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = empleadoId,
            onValueChange = { if (it.all { char -> char.isDigit() }) empleadoId = it },
            label = { Text("Número de Empleado") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    if (empleadoId.isNotEmpty()) {
                        isLoading = true
                        scope.launch {
                            try {
                                val idIngresado = empleadoId.toInt()
                                // Obtenemos toda la lista de empleados
                                val empleados = RetrofitClient.instance.getEmpleados()
                                
                                // Buscamos si existe alguno con el ID ingresado
                                val empleadoEncontrado = empleados.find { it.id == idIngresado }

                                if (empleadoEncontrado != null) {
                                    dataStoreManager.saveEmpleadoId(idIngresado)
                                    Toast.makeText(context, "Bienvenido, ${empleadoEncontrado.nombre}", Toast.LENGTH_SHORT).show()
                                    onLoginSuccess()
                                } else {
                                    Toast.makeText(context, "Empleado no encontrado", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
                            } finally {
                                isLoading = false
                            }
                        }
                    } else {
                        Toast.makeText(context, "Ingresa un número de empleado", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Entrar")
            }
        }
    }
}
