package com.mahmood.universalFileViewer.presentation.screens.excel

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Cell(
    value: String,
    isSelected: Boolean,
    isHighlighted: Boolean, // New parameter to highlight matching text
    onClick: () -> Unit,
    onDoubleClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(120.dp)
            .height(25.dp)
            .border(0.5.dp, ExcelColors.GridLine)
            .background(
                when {
                    isSelected -> ExcelColors.SelectedCell
                    isHighlighted -> Color.Yellow.copy(alpha = 0.3f) // Light yellow highlight
                    else -> ExcelColors.CellBackground
                }
            )
            .clickable(onClick = onClick)
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onDoubleClick() })
            }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = value,
            fontSize = 12.sp,
            color = if (isHighlighted) Color.Red else Color.Black, // Change text color if highlighted
            maxLines = 1
        )
    }
}
