package com.mahmood.universalFileViewer.presentation.bottomsheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.universalFileViewer.R

@Composable
fun BottomSheetButton(modifier: Modifier = Modifier,
                      onClick: () -> Unit,
                      title: String,
                      ) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = colorResource(R.color.dark_blue),
            containerColor = Color.White,

            ),
        border = BorderStroke(
            width = 2.dp,
            color = colorResource(R.color.dark_blue)
        ),
        modifier = modifier.fillMaxWidth()


    ) {
        Text(title,
            modifier = Modifier.padding(vertical = 4.dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.W700
        )
    }
}