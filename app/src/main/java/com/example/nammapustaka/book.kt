package com.example.nammapustaka

data class LibraryBook(
    val documentId: String = "",
    val title: String = "",
    val author: String = "",
    val category: String = "",
    val status: String = "Available",
    val issuedTo: String = ""
)

object LibraryBooks {
    val sampleBooks = mutableListOf(
        LibraryBook(title = "Wings of Fire", author = "A.P.J Abdul Kalam", category = "Biography"),
        LibraryBook(title = "Atomic Habits", author = "James Clear", category = "Self Help"),
        LibraryBook(title = "The Alchemist", author = "Paulo Coelho", category = "Fiction")
    )
}
