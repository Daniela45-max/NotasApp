package com.example.notasapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.notasapp.ui.AddNoteScreen
import com.example.notasapp.ui.NoteListScreen
import com.example.notasapp.ui.theme.NotasAppTheme // Asegúrate de que este sea el nombre de tu tema
import com.example.notasapp.viewmodel.NoteViewModel
import com.example.notasapp.viewmodel.NoteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Obtenemos el factory del Application
        val viewModelFactory = NoteViewModelFactory((application as NoteApplication).repository)

        setContent {
            NotasAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // El ViewModel se crea aquí y se pasa a las pantallas que lo necesiten
                    val viewModel: NoteViewModel = viewModel(factory = viewModelFactory)
                    AppNavigation(viewModel = viewModel)
                }
            }
        }
    }
}

// Separamos la lógica de navegación
@Composable
fun AppNavigation(viewModel: NoteViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "note_list") {

        // Ruta 1: Lista de Notas
        composable("note_list") {
            NoteListScreen(
                viewModel = viewModel,
                onAddNoteClicked = {
                    navController.navigate("add_note")
                }
            )
        }

        // Ruta 2: Añadir Nota
        composable("add_note") {
            AddNoteScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack() // Regresa a la pantalla anterior
                }
            )
        }
    }
}