package com.example.notasapp // O el paquete donde esté

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.notasapp.repository.NoteRepository // Importa el repositorio
import com.example.notasapp.viewmodel.NoteViewModel

class NoteViewModelFactory(
    private val repository: NoteRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Comprueba si la clase que se pide es NoteViewModel
        if (modelClass.isAssignableFrom(NoteViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NoteViewModel(repository) as T
        }
        // Si no, lanza una excepción
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}