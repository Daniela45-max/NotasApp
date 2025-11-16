package com.example.notasapp.data


data class Note(

    val id: String = "",
    val title: String = "",
    val content: String = "",
    val priority: Int = 1
) {
    constructor() : this("", "", "", 1)
}