package com.mahmood.documentopenerapp.presentation.bottomsheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.documentopenerapp.domain.model.LanguageItem

@Composable
fun LanguageBottomSheetRow(
    modifier: Modifier = Modifier,
    item: LanguageItem,
    isSelected: Boolean,
    onClick: () -> Unit = {},

    ) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(32.dp),
        color = Color(0xFFFFFFFF),
        contentColor = Color.Black,
        border = BorderStroke(
            1.dp,
            if (isSelected) Color(0xFF007AFF) else Color(0xFFE7F3FF)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Image(painter = painterResource(item.flagIcon), contentDescription = item.name)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = item.name,
                style = TextStyle(fontSize = 16.sp),
                modifier = Modifier.padding(vertical = 3.dp)
            )
        }


    }
}