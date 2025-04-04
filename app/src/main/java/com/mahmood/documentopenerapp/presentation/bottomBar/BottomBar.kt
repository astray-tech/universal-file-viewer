package com.mahmood.documentopenerapp.presentation.bottomBar

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.domain.model.BottomNavigationItem

@Composable
fun BottomBar(modifier: Modifier = Modifier,
              selectedItemIndex: Int,
              onItemSelected: (Int) -> Unit,
              ) {


    val items = listOf(
        BottomNavigationItem(
            route = "home",
            selectedIcon = R.drawable.ic_home_filled,
            unselectedIcon = R.drawable.ic_home,
            label = stringResource(R.string.home)
        ),
        BottomNavigationItem(
            route = "all_categories",
            selectedIcon = R.drawable.ic_bookmark_filled,
            unselectedIcon = R.drawable.ic_bookmark,
            label = stringResource(R.string.bookmark)
        ),
        BottomNavigationItem(
            route = "search",
            selectedIcon = R.drawable.ic_settings_filled2,
            unselectedIcon = R.drawable.ic_settings,
            label = stringResource(R.string.settings)
        )
    )



        NavigationBar(
            containerColor = Color(0xFFFFFFFF),
        ) {
            items.forEachIndexed { index, item ->

                NavigationBarItem(
                    selected = selectedItemIndex == index,
                    onClick = {
                        onItemSelected(index)
                    },
                    icon = {
                        Image(
                            painter = if (selectedItemIndex == index) {
                                painterResource(id = item.selectedIcon)
                            } else {
                                painterResource(id = item.unselectedIcon)
                            },
                            contentDescription = item.label,
                            modifier = Modifier.size(26.dp),
                        )
                    },
                    alwaysShowLabel = true,
                    label = {
                        Text(
                            text = item.label,
                            color = if (selectedItemIndex == index)colorResource(id = R.color.dark_blue) else Color(0xFF4B4B4B),
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    ),
                    interactionSource = remember { MutableInteractionSource() },
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }





}