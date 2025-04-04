package com.mahmood.documentopenerapp.presentation.screens.ImageToPdf

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

fun loadRewardedAd(context: Context, onAdLoaded: (RewardedAd?) -> Unit) {
    val adRequest = AdRequest.Builder().build()

    RewardedAd.load(
        context,
        "ca-app-pub-3940256099942544/5224354917", // Replace with your actual Rewarded Ad Unit ID
        adRequest,
        object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                // Log the error or handle ad load failure
                Log.d("RewardedAd", "Ad failed to load: ${adError.message}")
                onAdLoaded(null)
            }

            override fun onAdLoaded(ad: RewardedAd) {
                // Ad loaded successfully
                onAdLoaded(ad)
            }
        }
    )
}

fun prepareAndShowRewardedAd(
    context: Context,
    rewardedAd: RewardedAd?,
    onAdReady: (RewardedAd) -> Unit,
    onAdFailed: () -> Unit
) {
    if (rewardedAd != null) {
        // Ad already loaded, show immediately
        onAdReady(rewardedAd)
    } else {
        // Load a new ad
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            context,
            "ca-app-pub-3940256099942544/5224354917", // Replace with your actual Rewarded Ad Unit ID
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    // Log the error or handle ad load failure
                    Log.d("RewardedAd", "Ad failed to load: ${adError.message}")
                    onAdFailed()
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    // Ad loaded successfully
                    onAdReady(ad)
                }
            }
        )
    }
}