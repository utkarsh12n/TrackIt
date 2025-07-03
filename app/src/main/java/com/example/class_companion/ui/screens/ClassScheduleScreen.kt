package com.example.class_companion.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.class_companion.model.ClassItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun ClassScheduleScreen() {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = Firebase.firestore

    var classList by remember { mutableStateOf<List<ClassItem>>(emptyList()) }

    // 🔄 Fetch Firestore data and attach IDs
    LaunchedEffect(Unit) {
        db.collection("users")
            .document(uid)
            .collection("classes")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(context, "Error loading classes", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val result = snapshot?.documents?.map { doc ->
                    doc.toObject(ClassItem::class.java)?.copy(id = doc.id)
                }?.filterNotNull() ?: emptyList()

                Log.d("CLASSES_FETCHED", result.toString())
                classList = result
            }
    }

    val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        var foundData = false
        days.forEach { day ->
            val classesForDay = classList.filter { it.day.equals(day, ignoreCase = true) }
            if (classesForDay.isNotEmpty()) {
                foundData = true
                item {
                    Text(day, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(classesForDay) { classItem ->
                    ClassCardItem(classItem)
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }

        if (!foundData) {
            item {
                Text("No classes found", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
fun ClassCardItem(classItem: ClassItem) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    var expanded by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Subject: ${classItem.subject}")
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                }

                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            expanded = false
                            Firebase.firestore.collection("users")
                                .document(uid)
                                .collection("classes")
                                .document(classItem.id)
                                .delete()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Time: ${classItem.time}")
        }
    }
}
