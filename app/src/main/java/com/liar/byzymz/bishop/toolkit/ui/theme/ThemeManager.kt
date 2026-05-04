/*
 * Liar-Bishop-toolkit - Android toolkit for Bishop file formats
 * Copyright (c) 2026 BYZYMZ
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.liar.byzymz.bishop.tookit.ui.theme

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.BuildCompat
import androidx.preference.PreferenceManager
import com.materialkolor.rememberDynamicColorScheme
import java.util.*

val LocalAppLocale = compositionLocalOf { Locale.getDefault() }
val LocalIsDarkTheme = compositionLocalOf { false }

@Composable
fun ThemeManager(content: @Composable () -> Unit) {
    val context     = LocalContext.current
    val preferences = PreferenceManager.getDefaultSharedPreferences(context)

    var darkThemePref by remember {
        mutableStateOf(preferences.getString("dark_theme", "-1") ?: "-1")
    }
    var followSystemAccent by remember {
        mutableStateOf(preferences.getBoolean("follow_system_accent", true))
    }
    var themeColorArgb by remember {
        mutableIntStateOf(preferences.getInt("theme_color", 0))
    }
    var blackDarkTheme by remember {
        mutableStateOf(preferences.getBoolean("black_dark_theme", false))
    }
    var locale by remember { mutableStateOf(Locale.getDefault()) }

    DisposableEffect(Unit) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                "dark_theme"           -> darkThemePref      = preferences.getString("dark_theme", "-1") ?: "-1"
                "follow_system_accent" -> followSystemAccent = preferences.getBoolean("follow_system_accent", true)
                "theme_color"          -> themeColorArgb     = preferences.getInt("theme_color", 0)
                "black_dark_theme"     -> blackDarkTheme     = preferences.getBoolean("black_dark_theme", false)
                "app_language"         -> locale             = Locale(preferences.getString("app_language", "en") ?: "en")
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose { preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val isDark = when (darkThemePref) {
        "1"  -> false
        "2"  -> true
        else -> isSystemInDarkLINTheme(context)
    }
    val isAmoled = isDark && blackDarkTheme

    val useDynamicColor = followSystemAccent && BuildCompat.isAtLeastS()

    val colorScheme: ColorScheme = if (useDynamicColor) {
        val base = if (isDark) dynamicDarkColorScheme(context)
                   else        dynamicLightColorScheme(context)
        if (isAmoled) base.toAmoled() else base
    } else {
        val seedColor = if (themeColorArgb != 0) Color(themeColorArgb)
                        else Color(0xFF1A73E8)
        rememberDynamicColorScheme(
            seedColor = seedColor,
            isDark    = isDark,
            isAmoled  = isAmoled
        )
    }

    val animatedColorScheme = colorScheme.animated()

    CompositionLocalProvider(
    LocalAppLocale provides locale,
    LocalIsDarkTheme provides isDark
) {
    MaterialExpressiveTheme(
        colorScheme = animatedColorScheme,
        content     = content
    )
}
}

private fun ColorScheme.toAmoled(): ColorScheme = copy(
    background              = Color.Black,
    surface                 = Color.Black,
    surfaceDim              = Color.Black,
    surfaceContainer        = Color(0xFF0A0A0A),
    surfaceContainerLow     = Color.Black,
    surfaceContainerLowest  = Color.Black,
    surfaceContainerHigh    = Color(0xFF141414),
    surfaceContainerHighest = Color(0xFF1F1F1F),
    surfaceVariant          = Color(0xFF121212),
    surfaceBright           = Color(0xFF1F1F1F)
)

fun isSystemInDarkLINTheme(context: Context): Boolean {
    val cfg = context.resources.configuration
    return (cfg.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
}