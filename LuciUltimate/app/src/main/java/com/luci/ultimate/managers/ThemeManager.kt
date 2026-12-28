package com.luci.ultimate.managers

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.palette.graphics.Palette
import com.google.gson.Gson
import com.luci.ultimate.models.Theme
import com.luci.ultimate.models.ThemePresets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ThemeManager(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("luci_themes", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_CURRENT_THEME_ID = "current_theme_id"
        private const val KEY_CUSTOM_THEME = "custom_theme"
        private const val KEY_WALLPAPER_URI = "wallpaper_uri"
        private const val KEY_USE_DYNAMIC_COLORS = "use_dynamic_colors"
    }

    var currentTheme: Theme
        get() {
            val themeId = prefs.getString(KEY_CURRENT_THEME_ID, "purple_neon") ?: "purple_neon"

            // Check if using dynamic colors from wallpaper
            if (prefs.getBoolean(KEY_USE_DYNAMIC_COLORS, false)) {
                val customThemeJson = prefs.getString(KEY_CUSTOM_THEME, null)
                if (customThemeJson != null) {
                    return gson.fromJson(customThemeJson, Theme::class.java)
                }
            }

            return ThemePresets.getThemeById(themeId) ?: ThemePresets.PURPLE_NEON
        }
        set(value) {
            prefs.edit().apply {
                putString(KEY_CURRENT_THEME_ID, value.id)
                putBoolean(KEY_USE_DYNAMIC_COLORS, false)
                remove(KEY_CUSTOM_THEME)
                apply()
            }
        }

    fun getAllThemes(): List<Theme> = ThemePresets.ALL_THEMES

    fun setThemeById(themeId: String) {
        val theme = ThemePresets.getThemeById(themeId)
        if (theme != null) {
            currentTheme = theme
        }
    }

    fun saveWallpaperUri(uri: String) {
        prefs.edit().putString(KEY_WALLPAPER_URI, uri).apply()
    }

    fun getWallpaperUri(): String? {
        return prefs.getString(KEY_WALLPAPER_URI, null)
    }

    suspend fun extractColorsFromWallpaper(uri: Uri): Theme? = withContext(Dispatchers.IO) {
        try {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                // Reduce size for faster processing
                val maxSize = 500
                val width = info.size.width
                val height = info.size.height
                val sampleSize = Math.max(1, Math.max(width, height) / maxSize)
                decoder.setTargetSampleSize(sampleSize)
            }

            val palette = Palette.from(bitmap).generate()

            // Extract dominant colors
            val vibrantColor = palette.vibrantSwatch?.rgb ?: 0xFF8B5CFF.toInt()
            val darkVibrantColor = palette.darkVibrantSwatch?.rgb ?: 0xFF1A1A28.toInt()
            val lightVibrantColor = palette.lightVibrantSwatch?.rgb ?: 0xFFB86EFF.toInt()
            val dominantColor = palette.dominantSwatch?.rgb ?: vibrantColor
            val darkMutedColor = palette.darkMutedSwatch?.rgb ?: 0xFF0A0A12.toInt()
            val mutedColor = palette.mutedSwatch?.rgb ?: 0xFF2A2440.toInt()

            // Create custom theme from extracted colors
            val customTheme = Theme(
                id = "custom_wallpaper",
                name = "Custom Wallpaper",
                primaryColor = vibrantColor,
                secondaryColor = lightVibrantColor,
                accentColor = dominantColor,
                backgroundColor = darkMutedColor,
                cardBackgroundColor = mutedColor,
                textColor = 0xFFFFFFFF.toInt(),
                glowColor = vibrantColor,
                gradientStart = vibrantColor,
                gradientEnd = darkVibrantColor
            )

            // Save custom theme
            prefs.edit().apply {
                putString(KEY_CUSTOM_THEME, gson.toJson(customTheme))
                putBoolean(KEY_USE_DYNAMIC_COLORS, true)
                apply()
            }

            bitmap.recycle()
            customTheme

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun applyDynamicColors(enable: Boolean) {
        prefs.edit().putBoolean(KEY_USE_DYNAMIC_COLORS, enable).apply()
    }

    fun isDynamicColorsEnabled(): Boolean {
        return prefs.getBoolean(KEY_USE_DYNAMIC_COLORS, false)
    }

    fun resetToDefaultTheme() {
        prefs.edit().apply {
            putString(KEY_CURRENT_THEME_ID, "purple_neon")
            putBoolean(KEY_USE_DYNAMIC_COLORS, false)
            remove(KEY_CUSTOM_THEME)
            remove(KEY_WALLPAPER_URI)
            apply()
        }
    }
}
