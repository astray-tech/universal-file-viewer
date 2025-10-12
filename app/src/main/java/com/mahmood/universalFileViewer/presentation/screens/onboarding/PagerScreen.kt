package com.mahmood.universalFileViewer.presentation.screens.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.mahmood.universalFileViewer.objects.OnboardingDataStore
import com.mahmood.universalFileViewer.presentation.navigation.Screens
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PagerScreen(
    modifier: Modifier = Modifier,
    onBoardingPage: OnBoarding,
    pagerState: PagerState,
    navController: NavHostController
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxSize()
            .background(color = Color.White)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Spacer(modifier = Modifier.height(100.dp))

        Image(
            painter = painterResource(onBoardingPage.image),
            contentDescription = "onboarding image",
            modifier = Modifier
                .width(380.dp)
                .height(210.dp)
                .align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(50.dp))

        // Title Text
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            text = stringResource(id = onBoardingPage.title),
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            text = stringResource(id = onBoardingPage.desc),
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            textAlign = TextAlign.Center,
            fontSize = 16.sp
        )

        DotsIndicator(
            totalDots = 3,
            selectedIndex = pagerState.currentPage,
            modifier = Modifier.weight(1f),
        )

        SkipOrFinishButton(
            pagerState = pagerState,
            modifier = modifier,
            onClick = {
                if (pagerState.currentPage == 2) {
                    // Only save onboarding completion when user finishes the last page
                    scope.launch {
                        OnboardingDataStore.saveOnboardingStatus(context, true)
                        navController.navigate(Screens.MainScreen.route) {
                            popUpTo(Screens.OnboardingScreen.route) { inclusive = true }
                        }
                    }
                } else {
                    // Just scroll to the next page, don't save completion status yet
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                }
            },
        )
    }
}

