package com.mahmood.documentopenerapp.presentation.screens.documents_screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.mahmood.documentopenerapp.R

@Composable
fun DocumentRow(modifier: Modifier = Modifier) {


    var isFavourite by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Image(
            painter = painterResource(R.drawable.ic_doc),
            contentDescription = "Document Icon",
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "1421. pdf",
                style = TextStyle(fontSize = 16.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Date created ",
                style = TextStyle(fontSize = 12.sp, color = Color.Gray),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            painter = painterResource(if (isFavourite) R.drawable.ic_star_filled else R.drawable.ic_star_outline),
            contentDescription = "Star",
            tint = if (isFavourite) Color.Yellow else Color.Gray,
            modifier = Modifier.clickable {
                isFavourite = !isFavourite
            }

        )
    }
}