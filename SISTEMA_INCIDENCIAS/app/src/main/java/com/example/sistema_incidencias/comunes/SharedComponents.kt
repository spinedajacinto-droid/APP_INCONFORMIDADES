package com.example.sistema_incidencias.comunes

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String = "SISTEMA DE INCONFORMIDADES",
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Regresar"
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun StatusBadge(text: String, isStatus: Boolean) {
    val color = if (isStatus) {
        when (text.lowercase()) {
            "abierta" -> Color(0xFF28A745) // Success
            "revisión" -> Color(0xFFB38E5D) // Secondary / Dorado
            "cerrada" -> Color(0xFFDC3545) // Danger
            else -> Color.Gray
        }
    } else {
        when (text.lowercase()) {
            "baja" -> Color(0xFF28A745) // Success
            "media" -> Color(0xFFFFEB3B) // Amarillo (mantenemos para contraste si es necesario, o Info)
            "alta" -> Color(0xFFFF9800) // Naranja
            "critica" -> Color(0xFFDC3545) // Danger
            else -> Color.Gray
        }
    }

    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            color = if (!isStatus && text.lowercase() == "media") Color.Black else Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
