package com.mahmood.universalFileViewer.presentation.screens.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahmood.universalFileViewer.R

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SkipOrFinishButton(
    modifier: Modifier = Modifier, pagerState: PagerState, onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp,
            ),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.Center
    ) {
        if (pagerState.currentPage == 0 || pagerState.currentPage == 1) {
            OutlinedButton(
                onClick = onClick,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = colorResource(R.color.dark_blue),
                    containerColor = Color.White,

                    ),
                border = BorderStroke(
                    width = 1.dp,
                    color = colorResource(R.color.dark_blue)
                ),
                modifier = modifier.fillMaxWidth()


            ) {
                Text("Skip",
                    modifier = Modifier.padding(vertical = 3.dp),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.W700
                    )
            }
        } else {
            Button(
                onClick = onClick, colors = ButtonDefaults.buttonColors(
                    contentColor = Color.White,
                    containerColor = colorResource(R.color.dark_blue)
                ),
                modifier = modifier.fillMaxWidth()

            ) {
                Text("Let’s go",
                    modifier = Modifier.padding(vertical = 3.dp),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.W700
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(painter = painterResource(R.drawable.ic_arrow_right), contentDescription = "arrow icon",
                    tint = Color(0x77FFFFFF)
                    )
            }
        }


    }
}