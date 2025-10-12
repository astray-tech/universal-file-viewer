package com.mahmood.universalFileViewer.presentation.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SettingsSection(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit) {
    Column(modifier = modifier
        .background(Color(0xFFFFFFFF))
        .padding(horizontal = 16.dp)

    ) {

        content()
        }
}