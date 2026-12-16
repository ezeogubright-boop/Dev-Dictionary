package com.example.ui.navigation

sealed interface Screen {
    data object Home : Screen
    data object Saved : Screen
    data object AddWord : Screen
    data object History : Screen
    data object Scanner : Screen
    data object Datasets : Screen
    data class TermDetail(val termId: String) : Screen
}
