package com.example.class_companion.ui.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.class_companion.model.Assignment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

@Composable
fun AssignmentListScreen() {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    val db = Firebase.firestore

    var assignmentList by remember { mutableStateOf<List<Assignment>>(emptyList()) }

    LaunchedEffect(Unit) {
        db.collection("users")
            .document(uid)
            .collection("assignments")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    Toast.makeText(context, "Error loading assignments", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                val result = snapshot?.documents?.map { doc ->
                    doc.toObject(Assignment::class.java)?.copy(id = doc.id)
                }?.filterNotNull() ?: emptyList()

                Log.d("ASSIGNMENT_FETCHED", result.toString())
                assignmentList = result.sortedBy { it.dueDate }
            }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Your Assignments",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (assignmentList.isEmpty()) {
                item {
                    Text(
                        "No assignments yet",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(assignmentList) { assignment ->
                    AssignmentCardItem(assignment)
                }
            }
        }
    }
}

@Composable
fun AssignmentCardItem(assignment: Assignment) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    assignment.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Box {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Options")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Delete")
                                }
                            },
                            onClick = {
                                expanded = false
                                Firebase.firestore.collection("users")
                                    .document(uid)
                                    .collection("assignments")
                                    .document(assignment.id)
                                    .delete()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Subject: ${assignment.subject}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                "Due: ${assignment.dueDate}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
