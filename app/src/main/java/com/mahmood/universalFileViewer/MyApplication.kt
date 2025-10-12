package com.mahmood.universalFileViewer

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder


/**
 * Author: Mahmood Ahmad
 */


// In your Application class (usually MainActivity or MyApplication)
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Configure Coil with video support
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .components {
                    add(VideoFrameDecoder.Factory()) // Essential for video thumbnails
                }
                .build()
        )
    }
}