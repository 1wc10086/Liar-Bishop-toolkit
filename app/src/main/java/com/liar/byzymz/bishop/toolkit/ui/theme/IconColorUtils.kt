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
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

object IconColorUtils {

    fun getIconContainerColor(
        colorScheme: ColorScheme,
        isDarkMode: Boolean
    ): Color {
        return if (isDarkMode) {
            colorScheme.primary.blend(colorScheme.primaryContainer).copy(alpha = 0.2f)
        } else {
            colorScheme.primaryContainer.blend(colorScheme.primary).copy(alpha = 0.35f)
        }
    }
    
    fun getIconContentColor(
        iconContainerColor: Color,
        colorScheme: ColorScheme
    ): Color {
        val containerLuma = iconContainerColor.luminance()
        val isLightContainer = containerLuma > 0.2f
        
        return if (isLightContainer) {
            Color.Black.blend(colorScheme.onPrimaryContainer)
        } else {
            Color.White.blend(colorScheme.primary)
        }
    }
    
    @Composable
    fun rememberIconColors(
        colorScheme: ColorScheme,
        context: Context
    ): Pair<Color, Color> {
        val isDarkMode = isSystemInDarkLINTheme(context)
        
        return remember(colorScheme, isDarkMode) {
            val containerColor = getIconContainerColor(colorScheme, isDarkMode)
            val contentColor = getIconContentColor(containerColor, colorScheme)
            containerColor to contentColor
        }
    }
    
    @Composable
    fun rememberIconColors(
        colorScheme: ColorScheme
    ): Pair<Color, Color> {
        val context = LocalContext.current
        return rememberIconColors(colorScheme, context)
    }
}