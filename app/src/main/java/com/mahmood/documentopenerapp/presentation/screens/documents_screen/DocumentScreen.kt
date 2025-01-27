package com.mahmood.documentopenerapp.presentation.screens.documents_screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahmood.documentopenerapp.presentation.topbar.CenterAlignedTopBar

@Composable
fun DocumentScreen(modifier: Modifier = Modifier) {


    Scaffold(
        topBar = {
            CenterAlignedTopBar(
                title = "Document"
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(20.dp)
        ) {
            DocumentRow()
            DocumentRow()
            DocumentRow()
            DocumentRow()
            DocumentRow()
            DocumentRow()
            DocumentRow()
        }

    }

}