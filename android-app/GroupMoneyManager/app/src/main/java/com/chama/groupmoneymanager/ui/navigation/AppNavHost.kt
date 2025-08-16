package com.chama.groupmoneymanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.chama.groupmoneymanager.ui.features.auth.login.LoginScreen
import com.chama.groupmoneymanager.ui.features.auth.register.RegisterScreen
import com.chama.groupmoneymanager.ui.features.home.HomeScreen
import com.chama.groupmoneymanager.ui.features.loans.LoanListScreen
import com.chama.groupmoneymanager.ui.features.nests.create.WelcomeScreen
import com.chama.groupmoneymanager.ui.features.nests.members.MembersScreen

@Composable
fun AppNavHost(navController: NavHostController, startDestination: String) {
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToWelcome = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = { navController.navigateUp() },
                onRegisterSuccess = {
                    navController.navigate(Screen.Welcome.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Welcome.route) {
            WelcomeScreen(onSuccess = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Welcome.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToMembers = { nestId ->
                    navController.navigate(Screen.Members.createRoute(nestId))
                },
                onNavigateToManageLoans = { nestId ->
                    navController.navigate(Screen.LoanList.createRoute(nestId))
                }
            )
        }
        composable(
            route = Screen.Members.route,
            arguments = listOf(navArgument("nestId") { type = NavType.LongType })
        ) {
            MembersScreen()
        }
        composable(
            route = Screen.LoanList.route,
            arguments = listOf(navArgument("nestId") { type = NavType.LongType })
        ) { backStackEntry ->
            val nestId = backStackEntry.arguments?.getLong("nestId") ?: 0L
            LoanListScreen(nestId = nestId)
        }
    }
}