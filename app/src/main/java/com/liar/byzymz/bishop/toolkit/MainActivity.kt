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

package com.liar.byzymz.bishop.tookit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.*
import androidx.core.view.WindowCompat
import androidx.navigation.compose.*
import androidx.preference.PreferenceManager
import com.liar.byzymz.bishop.tookit.ui.screen.crash.CrashActivity
import com.liar.byzymz.bishop.tookit.util.applyGlobalExceptionHandler
import com.liar.byzymz.bishop.tookit.ui.theme.ThemeManager
import com.liar.byzymz.bishop.tookit.ui.screen.main.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 崩溃处理
        applyGlobalExceptionHandler(CrashActivity::class.java)

        com.liar.byzymz.bishop.tookit.util.LanguageUtil.applyLanguage(this)

        // 启用边缘到边缘和预测性返回
        enableEdgeToEdge()

        val preferences = PreferenceManager.getDefaultSharedPreferences(this)
        val darkTheme = preferences.getString("dark_theme", "-1") ?: "-1"
        AppCompatDelegate.setDefaultNightMode(
            when (darkTheme) {
                "1" -> AppCompatDelegate.MODE_NIGHT_NO
                "2" -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            ThemeManager {
                MainScreen()
            }
        }
    }
}
