package com.mahmood.documentopenerapp.presentation.screens.bookmark

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.documentopenerapp.R
import com.mahmood.documentopenerapp.presentation.topbar.CenterAlignedTopBar

@Composable
fun BookMarkScreen(modifier: Modifier = Modifier) {

    Scaffold(
        topBar = {
            CenterAlignedTopBar(
                title = "BookMarks"
            )
        },
        containerColor = Color.White
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(R.drawable.no_file_img), contentDescription = "",
                modifier = Modifier
                    .width(230.dp)
                    .height(190.dp)
            )

            Text(
                text = "Oh!",
                modifier = Modifier.padding(top = 16.dp),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold

            )
            Text(
                text = "Seems like you have not bookmarked",
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 18.sp
            )
            Text(
                text = "anything yet",
                modifier = Modifier.padding(top = 8.dp),
                fontSize = 18.sp
                // Optional padding for spacing
            )
            Spacer(modifier = Modifier.height(46.dp))
        }
    }


}