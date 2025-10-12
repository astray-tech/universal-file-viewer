package com.mahmood.universalFileViewer.domain.usecase

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import com.mahmood.universalFileViewer.MainActivity
import com.mahmood.universalFileViewer.presentation.screens.settings.getActivity
import java.util.Locale

object LocaleHelper {
    fun setLocale(context: Context, languageCode: String) {
        // Save selected language to preferences
        val preferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        preferences.edit().putString("language", languageCode).apply()

        // Update the app locale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            // For Android N and above, use AppCompatDelegate
            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val config = android.content.res.Configuration(context.resources.configuration)
            config.setLocales(LocaleList(locale))

            context.resources.updateConfiguration(config, context.resources.displayMetrics)
        } else {
            // For older Android versions
            val locale = Locale(languageCode)
            Locale.setDefault(locale)

            val resources = context.resources
            val config = Configuration(resources.configuration)
            config.setLocale(locale)
            context.createConfigurationContext(config)

            resources.updateConfiguration(config, resources.displayMetrics)
        }
    }

    // Restart the entire application to apply language changes
    fun applyLanguageAndRecreateApp(context: Context, languageCode: String) {
        setLocale(context, languageCode)

        // Get the activity and recreate it
        val activity = context.getActivity()
        activity?.let {
            // Use Intent to restart the main activity
            val intent = Intent(context, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)

            // Finish the current activity
            it.finish()
        }
    }

    // Get the saved language code
    fun getLanguageCode(context: Context): String {
        val preferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return preferences.getString("language", Locale.getDefault().language) ?: Locale.getDefault().language
    }
}