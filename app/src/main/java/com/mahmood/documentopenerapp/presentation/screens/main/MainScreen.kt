package com.mahmood.documentopenerapp.presentation.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.mahmood.documentopenerapp.presentation.bottomBar.BottomBar
import com.mahmood.documentopenerapp.presentation.screens.bookmark.BookMarkScreen
import com.mahmood.documentopenerapp.presentation.screens.home.HomeScreen
import com.mahmood.documentopenerapp.presentation.screens.settings.SettingsScreen

@Composable
fun MainScreen(modifier: Modifier = Modifier,
               navController: NavHostController
               ) {
    var selectedItemIndex by rememberSaveable {
        mutableStateOf(0)
    }
    Scaffold (
        bottomBar = {
            BottomBar(
                selectedItemIndex = selectedItemIndex,
                onItemSelected = { selectedItemIndex = it }
            )
        }

    ){paddingValues->
        when (selectedItemIndex) {
            0 -> HomeScreen(Modifier.padding(paddingValues))
            1 -> BookMarkScreen(Modifier.padding(paddingValues))
            2 -> SettingsScreen(
                Modifier.padding(paddingValues),
                navController = navController
            )
        }
    }

}