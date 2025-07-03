package com.example.class_companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.class_companion.navigation.BottomNavScreen
import com.example.class_companion.navigation.BottomNavigationBar
import com.example.class_companion.ui.screens.*
import com.example.class_companion.ui.theme.Class_companionTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            Class_companionTheme {
                val navController = rememberNavController()
                var isLoggedIn by remember {
                    mutableStateOf(FirebaseAuth.getInstance().currentUser != null)
                }

                if (!isLoggedIn) {
                    //  Auth flow: login + signup
                    NavHost(
                        navController = navController,
                        startDestination = "login"
                    ) {
                        composable("login") {
                            LoginScreen(
                                navController = navController,
                                onLoginSuccess = {
                                    isLoggedIn = true
//                                    navController.navigate("home") {
//                                        popUpTo("login") { inclusive = true }
//                                    }
                                }
                            )
                        }

                        composable("signup") {
                            SignupScreen(navController = navController)
                        }
                    }
                } else {
                    // Main app flow with bottom nav
                    Scaffold(
                        bottomBar = {
                            val route = navController.currentBackStackEntryAsState().value?.destination?.route
                            if (route in BottomNavScreen.all.map { it.route }) {
                                BottomNavigationBar(navController)
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = BottomNavScreen.Home.route,
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable(BottomNavScreen.Home.route) {
                                HomeScreen(
                                    onLogout = {
                                        FirebaseAuth.getInstance().signOut()
                                        isLoggedIn = false
                                    },
                                    onNavigateToAddClass = { navController.navigate("add_class") },
                                    onNavigateToSchedule = { navController.navigate(BottomNavScreen.Schedule.route) },
                                    onNavigateToAddAssignment = { navController.navigate("add_assignment") },
                                    onNavigateToAssignmentList = { navController.navigate(BottomNavScreen.Assignments.route) }
                                )
                            }

                            composable(BottomNavScreen.Schedule.route) {
                                ClassScheduleScreen()
                            }

                            composable(BottomNavScreen.Assignments.route) {
                                AssignmentListScreen()
                            }

                            composable("add_class") {
                                AddClassScreen {
                                    navController.popBackStack()
                                }
                            }

                            composable("add_assignment") {
                                AddAssignmentScreen {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
