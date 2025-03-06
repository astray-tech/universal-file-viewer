package com.mahmood.documentopenerapp.domain.usecase

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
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

    // Get the current locale
    fun getLocale(context: Context): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            context.resources.configuration.locale
        }
    }

    // Get the saved language code
    fun getLanguageCode(context: Context): String {
        val preferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return preferences.getString("language", Locale.getDefault().language) ?: Locale.getDefault().language
    }
}
