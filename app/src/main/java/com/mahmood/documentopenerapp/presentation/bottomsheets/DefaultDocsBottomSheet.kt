package com.mahmood.documentopenerapp.presentation.bottomsheets

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DefaultDocsBottomSheet(
    modifier: Modifier = Modifier,
    sheetState: SheetState,
    isSheetOpen: Boolean,
    setIsSheetOpen: (Boolean) -> Unit,
) {

    val items = listOf("Original", "Docs", "Image", "super", "Enhance 2")
    var selectedItem by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isSheetOpen) {
        if (isSheetOpen) {
            sheetState.show() // Show the bottom sheet
        } else {
            sheetState.hide() // Hide the bottom sheet
        }
    }

    if (isSheetOpen) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                setIsSheetOpen(false)
            },
            containerColor = Color.White
        ) {

            Column(
                modifier = Modifier
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                items.forEach { item ->
                    BottomSheetRow(
                        title = item,
                        isSelected = item == selectedItem,
                        onClick = {
                            selectedItem = item
                            setIsSheetOpen(false)
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                }

                // "Select" Button
                BottomSheetButton(
                    title = "Select",
                    onClick = {

                    }
                )

            }
        }

    }
}