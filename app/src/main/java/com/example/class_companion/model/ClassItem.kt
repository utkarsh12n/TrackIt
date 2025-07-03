package com.example.class_companion.model

data class ClassItem(
    val subject: String = "",
    val day: String = "",
    val time: String = "",
    val id: String = "" // 🔑 needed for deletion
)
