package com.chama.groupmoneymanager.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Welcome : Screen("welcome")
    object Members : Screen("members/{nestId}") {
        fun createRoute(nestId: Long) = "members/$nestId"
    }
    object LoanList : Screen("loan_list/{nestId}") {
        fun createRoute(nestId: Long) = "loan_list/$nestId"
    }
    object CreateNestSuccess : Screen("create_nest_success/{nestName}/{inviteCode}") {
        fun createRoute(nestName: String, inviteCode: String) = "create_nest_success/$nestName/$inviteCode"
    }
}