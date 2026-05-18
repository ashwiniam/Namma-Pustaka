package com.example.nammapustaka.ui

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object BookDetails : Screen("book_details/{bookId}") {
        fun createRoute(bookId: String) = "book_details/$bookId"
    }
    object QRScanner : Screen("qr_scanner")
    object TeacherDashboard : Screen("teacher_dashboard")
    object OverdueBooks : Screen("overdue_books")
    object Leaderboard : Screen("leaderboard")
    object Profile : Screen("profile")
}
