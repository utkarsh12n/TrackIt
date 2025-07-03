package com.example.class_companion.model

data class Assignment(
    val title: String = "",
    val subject: String = "",
    val dueDate: String = "",
    val id: String = ""  // Required to delete
)
