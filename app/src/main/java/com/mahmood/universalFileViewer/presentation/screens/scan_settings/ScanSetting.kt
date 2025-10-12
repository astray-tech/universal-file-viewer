package com.mahmood.universalFileViewer.presentation.screens.scan_settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.presentation.topbar.CenterAlignedTopBar
import com.mahmood.universalFileViewer.R
import com.mahmood.universalFileViewer.presentation.bottomsheets.CropModeBottomSheet
import com.mahmood.universalFileViewer.presentation.bottomsheets.DefaultDocsBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanSetting(modifier: Modifier = Modifier,navController: NavHostController) {

    val sheetState = rememberModalBottomSheetState(
    )
    var defaultDocsSheetOpen by rememberSaveable { mutableStateOf(false) }
    var cropSheetOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopBar(
                title = "Scan Settings",
                navController = navController
            )
        },
        containerColor = Color.White
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            ScanSettingItem(
                icon = R.drawable.ic_default_filter,
                title = "Default Filter",
                title2 = "Docs",
                onClick = {
                    defaultDocsSheetOpen = true
                }
            )
            ScanSettingItem(
                icon = R.drawable.ic_crop,
                title = "Crop mode",
                title2 = "Asks every time",
                onClick = {
                    cropSheetOpen = true
                }
            )
        }

    }
    DefaultDocsBottomSheet(
        sheetState = sheetState,
        isSheetOpen =defaultDocsSheetOpen,
        setIsSheetOpen = { defaultDocsSheetOpen = it }
    )
    CropModeBottomSheet(
        sheetState = sheetState,
        isSheetOpen =cropSheetOpen,
        setIsSheetOpen = { cropSheetOpen = it }
    )
}