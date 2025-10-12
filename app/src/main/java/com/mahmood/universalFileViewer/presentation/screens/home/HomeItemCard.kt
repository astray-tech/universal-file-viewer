package com.mahmood.universalFileViewer.presentation.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.universalFileViewer.domain.model.HomeItem
import com.mahmood.universalFileViewer.R

@Composable
fun HomeItemCard(homeItem: HomeItem, onClick: (String) -> Unit,modifier: Modifier = Modifier) {
    val files = stringResource(R.string.file)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp)
            .clickable {
                onClick(homeItem.name)
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = homeItem.icon),
                contentDescription = homeItem.name,

            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = homeItem.name,
                style = TextStyle(
                    fontSize = 22.sp
                ),
                color = Color(0xFF4B4B4B),

                )
        }
        Row(
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${homeItem.fileCount} $files",
                color = Color(0xFF4B4B4B),
                fontSize = 16.sp
            )
        }
    }

    HorizontalDivider(
        thickness = 1.dp,
        color = Color(0xFFE7F3FF)
    )
}

@Composable
fun ToolsItemCard(homeItem: HomeItem, onClick: (String) -> Unit) {

    Card(
        modifier = Modifier

            .width(160.dp)
            .height(85.dp)
            .border(2.dp, Color.Gray, RoundedCornerShape(10.dp))
            .clickable {
                onClick(homeItem.name)
            },
        elevation = CardDefaults.cardElevation(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = homeItem.icon),
                contentDescription = homeItem.name,
                modifier = Modifier.width(60.dp).height(60.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = homeItem.name,
                style = TextStyle(
                    fontSize = 18.sp
                ),
                color = Color.Black,
                modifier = Modifier
                    .align(Alignment.CenterVertically),

                )
        }

    }
//    Column(
//        horizontalAlignment = Alignment.CenterHorizontally,
//        modifier = Modifier
//            .clip(RoundedCornerShape(8.dp))
//            .clickable {
//                onClick(homeItem.name)
//            }
//    ) {
//        Card(
//            shape = RoundedCornerShape(12.dp),
//            colors = CardDefaults.cardColors(containerColor = Color(0xFFD6E9FF)),
//            modifier = Modifier
//                .width(64.dp)
//                .height(76.dp)
//
//        ) {
//            Box(
//                contentAlignment = Alignment.Center,
//                modifier = Modifier.fillMaxSize()
//            ) {
//
//            }
//        }
//        Spacer(modifier = Modifier.height(4.dp))
//
//
//
//    }
}