package com.mahmood.documentopenerapp.presentation.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
        .padding(16.dp)

    ) {

        Spacer(modifier = Modifier.height(6.dp))
        content()
        Spacer(modifier = Modifier.height(8.dp))}
}