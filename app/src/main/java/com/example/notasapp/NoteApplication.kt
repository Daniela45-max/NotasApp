package com.example.notasapp // O el paquete donde esté

import android.app.Application
import com.example.notasapp.repository.NoteRepository

class NoteApplication : Application() {

    // Con Firebase, el repositorio no depende de nada.
    // Simplemente lo creamos.
    val repository: NoteRepository by lazy {
        NoteRepository()
    }
}