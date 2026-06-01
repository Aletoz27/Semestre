package com.example.notaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.notaria.ui.theme.NotariaTheme
import com.example.notaria.ui.theme.screens.HomeScreen
import com.example.notaria.ui.theme.screens.ListaTramitesScreen
import com.example.notaria.ui.theme.screens.NuevoTramiteScreen
import com.example.notaria.viewmodel.TramiteViewModel

// Actividad principal: punto de entrada de la aplicación
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // Extiende el contenido hasta los bordes de la pantalla
        setContent {
            NotariaTheme {
                NotariaApp()
            }
        }
    }
}

// Composable raíz que configura la navegación de la app
@Composable
fun NotariaApp() {
    val navController = rememberNavController() // Controlador de navegación entre pantallas
    // ViewModel compartido entre todas las pantallas para mantener el estado
    val viewModel: TramiteViewModel = viewModel()

    // Grafo de navegación con 3 destinos
    NavHost(navController, startDestination = "home") {

        // Pantalla principal con acceso a las dos funciones principales
        composable("home") {
            HomeScreen(
                onNuevoRegistro = { navController.navigate("nuevo") },
                onVerLista = { navController.navigate("lista") }
            )
        }

        // Pantalla para crear un nuevo registro notarial
        composable("nuevo") {
            NuevoTramiteScreen(
                viewModel = viewModel,
                onGuardar = { navController.popBackStack() }, // Regresa al home al guardar
                onBack = { navController.popBackStack() }     // Regresa al home al cancelar
            )
        }

        // Pantalla que muestra el libro de registros con búsqueda y ordenamiento
        composable("lista") {
            ListaTramitesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}