package com.mahmood.documentopenerapp.presentation.screens.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PagerScreen(modifier: Modifier = Modifier, onBoardingPage: OnBoarding, pagerState: PagerState) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxSize()
            .background(
                color = Color.White
            ),
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {

        Spacer(modifier = Modifier.height(100.dp))

        Image(painter = painterResource(onBoardingPage.image), contentDescription = "onboarding image",
            modifier = Modifier.width(380.dp).height(210.dp).align(Alignment.CenterHorizontally)
            )


        Spacer(modifier = Modifier.height(50.dp))
        // Title Text
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp), // Add some horizontal padding for better spacing
            text = stringResource(id = onBoardingPage.title),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            fontSize = 24.sp // Set a larger font size for the title
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp) // Set padding to make text readable
                ,
            text = stringResource(id = onBoardingPage.desc),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            fontSize = 16.sp // Set a smaller font size for the description
        )

        DotsIndicator(
            totalDots = 3,
            selectedIndex = pagerState.currentPage,
            modifier = Modifier.weight(1f),
        )

        SkipOrFinishButton(
            pagerState = pagerState,
            modifier = modifier,
            onClick = {},
        )

    }
}
