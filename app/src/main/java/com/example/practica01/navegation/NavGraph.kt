package com.example.practica01.navegation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.currencyconverter.screens.ConversionScreen
import com.example.currencyconverter.screens.HistoryScreen
import com.example.currencyconverter.screens.LoginScreen
import com.example.currencyconverter.viewmodels.AuthViewModel

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screens.Login.route
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            navController.navigate(Screens.Conversion.route) {
                popUpTo(Screens.Login.route) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screens.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screens.Conversion.route) {
                        popUpTo(Screens.Login.route) { inclusive = true }
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Screens.Conversion.route) {
            ConversionScreen(
                onNavigateToHistory = {
                    navController.navigate(Screens.History.route)
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Screens.Login.route) {
                        popUpTo(Screens.Conversion.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screens.History.route) {
            HistoryScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}

sealed class Screens(val route: String) {
    object Login : Screens("login")
    object Conversion : Screens("conversion")
    object History : Screens("history")
}