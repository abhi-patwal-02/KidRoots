package com.example.kidroots.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kidroots.ui.auth.AuthScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "auth") {
        composable("auth") {
            AuthScreen(
                onNavigateToRole = { role ->
                    when (role) {
                        "parent" -> navController.navigate("parent_dashboard") {
                            popUpTo("auth") { inclusive = true }
                        }
                        "child" -> navController.navigate("child_dashboard") {
                            popUpTo("auth") { inclusive = true }
                        }
                        "expert" -> navController.navigate("expert_dashboard") {
                            popUpTo("auth") { inclusive = true }
                        }
                        "admin" -> navController.navigate("admin_dashboard") {
                            popUpTo("auth") { inclusive = true }
                        }
                        else -> navController.navigate("parent_dashboard") {
                            popUpTo("auth") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("parent_dashboard") {
            com.example.kidroots.ui.parent.ParentDashboardScreen(
                onLogout = {
                    navController.navigate("auth") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable("child_dashboard") {
            com.example.kidroots.ui.child.ChildDashboardScreen(
                onLogout = {
                    navController.navigate("auth") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable("expert_dashboard") {
            PlaceholderScreen("Expert Dashboard")
        }
        composable("admin_dashboard") {
            PlaceholderScreen("Admin Dashboard")
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = title)
    }
}
