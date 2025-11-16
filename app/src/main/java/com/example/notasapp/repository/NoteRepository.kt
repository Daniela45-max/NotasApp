package com.example.notasapp.repository // O donde lo tengas

import com.example.notasapp.data.Note // Importa tu clase Note
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.ktx.snapshots

class NoteRepository {

    // 1. Obtenemos la instancia de Firestore y la colección de "notas"
    // Es como apuntar a la "tabla" de notas en la nube.
    private val notesCollection = FirebaseFirestore.getInstance()
        .collection("notes") // Puedes nombrar esta colección como quieras

    /**
     * Inserta una nota en Firestore.
     */
    suspend fun insert(note: Note) {
        // .add() crea un documento con un ID automático en la nube
        notesCollection.add(note).await()
        // .await() es gracias a la librería 'kotlinx-coroutines-play-services'
        // Nos permite usar 'suspend'
    }

    /**
     * Elimina una nota de Firestore.
     * Nota: Necesitamos el ID del documento.
     */
    suspend fun delete(note: Note) {
        if (note.id.isEmpty()) {
            // No podemos borrar una nota si no sabemos su ID de Firestore
            return
        }
        notesCollection.document(note.id).delete().await()
    }

    /**
     * Obtiene un Flow con todas las notas.
     * Esto se actualizará automáticamente cuando haya cambios en la nube.
     */
    fun getAllNotes(): Flow<List<Note>> {
        return notesCollection
            // Ordenamos por prioridad, como antes
            .orderBy("priority", Query.Direction.DESCENDING)
            // .snapshots() devuelve un Flow de Firestore
            .snapshots()
            .map { querySnapshot ->
                // Convertimos los documentos de la nube a nuestra clase 'Note'
                querySnapshot.toObjects(Note::class.java).mapIndexed { index, note ->
                    // IMPORTANTE: Guardamos el ID del documento de Firestore
                    // dentro de nuestro objeto Note. Lo necesitamos para borrar.
                    note.copy(id = querySnapshot.documents[index].id)
                }
            }
            .flowOn(Dispatchers.IO) // Ejecutamos en un hilo de fondo
    }

    /**
     * Busca notas que contengan el texto de búsqueda.
     * Firestore es más limitado que SQL para 'LIKE'.
     * Esta es una forma de buscar "empieza con".
     */
    fun searchNotes(query: String): Flow<List<Note>> {
        return notesCollection
            .orderBy("title") // Necesitas ordenar por el campo que buscas
            .startAt(query) // Busca títulos que empiecen con...
            .endAt(query + '\uf8ff') // ...el texto de búsqueda
            .snapshots()
            .map { querySnapshot ->
                querySnapshot.toObjects(Note::class.java).mapIndexed { index, note ->
                    note.copy(id = querySnapshot.documents[index].id)
                }
            }
            .flowOn(Dispatchers.IO)
    }
}