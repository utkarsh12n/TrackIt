package com.example.class_companion.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.CalendarToday
//import androidx.compose.material.icons.filled.Class_
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
//import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onNavigateToAddClass: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToAddAssignment: () -> Unit,
    onNavigateToAssignmentList: () -> Unit
) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

    var nextClass by remember { mutableStateOf<Map<String, String>?>(null) }
    var nextAssignment by remember { mutableStateOf<Map<String, String>?>(null) }

    val dbRef = FirebaseDatabase.getInstance().getReference("liveUpdates/$uid")

    // Load nextClass and nextAssignment
    LaunchedEffect(Unit) {
        dbRef.child("nextClass").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                nextClass = snapshot.value as? Map<String, String>
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Error loading class", Toast.LENGTH_SHORT).show()
            }
        })

        dbRef.child("nextAssignment").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                nextAssignment = snapshot.value as? Map<String, String>
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Error loading assignment", Toast.LENGTH_SHORT).show()
            }
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Welcome to TrackIt👋",
            style = MaterialTheme.typography.headlineSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onNavigateToAddClass,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Class")
            }

            Button(
                onClick = onNavigateToAddAssignment,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.DateRange, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Assignment")
            }
        }

        Button(
            onClick = onNavigateToSchedule,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Class Schedule")
        }

        Button(
            onClick = onNavigateToAssignmentList,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Assignments")
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("📘 Next Class", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                if (nextClass != null) {
                    Text("Subject: ${nextClass!!["subject"]}")
                    Text("Day: ${nextClass!!["day"]}")
                    Text("Time: ${nextClass!!["time"]}")
                } else {
                    Text("No upcoming class")
                }
            }
        }

        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("📝 Next Assignment", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                if (nextAssignment != null) {
                    Text("Title: ${nextAssignment!!["title"]}")
                    Text("Subject: ${nextAssignment!!["subject"]}")
                    Text("Due: ${nextAssignment!!["dueDate"]}")
                } else {
                    Text("No upcoming assignment")
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f)) // Push logout to bottom

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Lock, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Log Out")
        }
    }
}
