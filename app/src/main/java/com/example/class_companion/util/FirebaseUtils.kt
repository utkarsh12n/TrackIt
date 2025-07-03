package com.example.class_companion.util

import com.google.firebase.database.FirebaseDatabase

fun updateNextClassInRealtime(uid: String, subject: String, day: String, time: String) {
    val nextClass = mapOf(
        "subject" to subject,
        "day" to day,
        "time" to time
    )
    FirebaseDatabase.getInstance()
        .getReference("liveUpdates/$uid/nextClass")
        .setValue(nextClass)
}

fun updateNextAssignmentInRealtime(uid: String, title: String, subject: String, dueDate: String) {
    val nextAssignment = mapOf(
        "title" to title,
        "subject" to subject,
        "dueDate" to dueDate
    )
    FirebaseDatabase.getInstance()
        .getReference("liveUpdates/$uid/nextAssignment")
        .setValue(nextAssignment)
}
