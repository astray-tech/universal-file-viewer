package com.mahmood.documentopenerapp.presentation.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mahmood.documentopenerapp.R


private val DotSize = 8.dp
private val DotSpacing = 2.dp

@Composable
fun DotsIndicator(
    totalDots: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(16.dp)
    ) {
        for (i in 0 until totalDots) {
            val color = if (i == selectedIndex) colorResource(R.color.dark_blue) else Color.LightGray
            Box(
                modifier = Modifier
                    .padding(2.dp)
                    .width(if (i == selectedIndex) 33.dp else DotSize)
                    .height(8.dp)
                    .background(color = color, shape = CircleShape)
            )
        }
    }
}