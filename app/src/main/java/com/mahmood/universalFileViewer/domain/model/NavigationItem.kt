package com.mahmood.universalFileViewer.domain.model

data class BottomNavigationItem(
    val route: String,
    val selectedIcon: Int,
    val unselectedIcon: Int,
    val label: String
)
