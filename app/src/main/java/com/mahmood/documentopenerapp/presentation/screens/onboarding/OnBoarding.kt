package com.mahmood.documentopenerapp.presentation.screens.onboarding

import androidx.compose.ui.res.stringResource
import com.mahmood.documentopenerapp.R

sealed class OnBoarding(
    val title: Int,
    val desc: Int,
    val image: Int
) {

    object First : OnBoarding(
        title = R.string.welcome_message,
        desc = R.string.welcome_message_desc,
        image = R.drawable.onboarding_img1
    )

    object Second : OnBoarding(
        title = R.string.edit_message,
        desc = R.string.edit_message_desc,
        image = R.drawable.onboarding_img2

    )

    object Third : OnBoarding(
        title = R.string.getStarted_message,
        desc = R.string.getStarted_message_desc,
        image = R.drawable.onboarding_img3

    )


}