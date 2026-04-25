package com.example.sistema_incidencias

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.sistema_incidencias.comunes.DataStoreManager
import com.example.sistema_incidencias.main.LoginScreen
import com.example.sistema_incidencias.main.DashboardScreen
import com.example.sistema_incidencias.inconformidades.NuevaInconformidadScreen
import com.example.sistema_incidencias.inconformidades.SeguimientoScreen
import com.example.sistema_incidencias.inconformidades.DetalleInconformidadScreen
import com.example.sistema_incidencias.ui.theme.SISTEMA_INCIDENCIASTheme
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dataStoreManager = DataStoreManager(this)
        
        enableEdgeToEdge()
        setContent {
            SISTEMA_INCIDENCIASTheme {
                val navController = rememberNavController()
                val empleadoId by dataStoreManager.empleadoId.collectAsState(initial = null)

                NavHost(
                    navController = navController,
                    startDestination = if (empleadoId == null) "login" else "dashboard"
                ) {
                    composable("login") {
                        LoginScreen(dataStoreManager) {
                            navController.navigate("dashboard") {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    }
                    composable("dashboard") {
                        DashboardScreen(
                            dataStoreManager = dataStoreManager,
                            onNavigateToNueva = { navController.navigate("nueva") },
                            onNavigateToSeguimiento = { navController.navigate("seguimiento") },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("nueva") {
                        empleadoId?.let { id ->
                            NuevaInconformidadScreen(id) {
                                navController.popBackStack()
                            }
                        }
                    }
                    composable("seguimiento") {
                        empleadoId?.let { id ->
                            SeguimientoScreen(
                                empleadoId = id,
                                onNavigateToDetalle = { inconformidadId ->
                                    navController.navigate("detalle/$inconformidadId")
                                },
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                    composable(
                        route = "detalle/{inconformidadId}",
                        arguments = listOf(navArgument("inconformidadId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("inconformidadId") ?: 0
                        DetalleInconformidadScreen(id) {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
