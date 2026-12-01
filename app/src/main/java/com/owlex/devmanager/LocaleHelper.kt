package com.owlex.devmanager

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import java.util.Locale

/** The app language chosen in Settings: "" follows the device, otherwise a language code such as "en" or "ar". */
object LocaleHelper {
    const val Key = "language"

    fun saved(context: Context): String =
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).getString(Key, "").orEmpty()

    /** Returns a context whose resources use the chosen language (and its text direction). */
    fun wrap(base: Context): Context {
        // Without a saved choice the device language is kept, except that Arabic still needs the digit setting below.
        val lang = saved(base).ifEmpty { base.resources.configuration.locales[0].language.takeIf { it == "ar" } ?: return base }
        // Arabic keeps Latin digits (0-9) so numbers match the money and quantities the app formats itself.
        val locale = Locale.forLanguageTag(if (lang == "ar") "ar-u-nu-latn" else lang)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }

    /** English resources whatever the app language: printed and shared statements always stay in English. */
    fun english(context: Context): Context {
        val config = Configuration(context.resources.configuration)
        config.setLocale(Locale.ENGLISH)
        config.setLayoutDirection(Locale.ENGLISH)
        return context.createConfigurationContext(config)
    }

    /** Saves the language and restarts the screen so every string and the layout direction follow it. */
    fun apply(context: Context, lang: String) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString(Key, lang).apply()
        var c: Context? = context
        while (c is ContextWrapper) {
            if (c is Activity) { c.recreate(); return }
            c = c.baseContext
        }
    }
}
