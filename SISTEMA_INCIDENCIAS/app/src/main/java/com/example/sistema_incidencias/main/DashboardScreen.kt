package com.example.sistema_incidencias.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.sistema_incidencias.comunes.AppTopBar
import com.example.sistema_incidencias.comunes.DataStoreManager
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    dataStoreManager: DataStoreManager,
    onNavigateToNueva: () -> Unit,
    onNavigateToSeguimiento: () -> Unit,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { AppTopBar() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))
            
            DashboardButton(
                text = "NUEVA INCONFORMIDAD",
                icon = Icons.Default.Add,
                onClick = onNavigateToNueva
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            DashboardButton(
                text = "SEGUIMIENTO DE INCONFORMIDADES",
                icon = Icons.Default.List,
                onClick = onNavigateToSeguimiento
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    scope.launch {
                        dataStoreManager.clearEmpleadoId()
                        onLogout()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CERRAR SESIÓN")
            }
        }
    }
}

@Composable
fun DashboardButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge)
        }
    }
}
