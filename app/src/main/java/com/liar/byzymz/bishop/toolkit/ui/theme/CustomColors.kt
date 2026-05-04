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

@file:Suppress("NOTHING_TO_INLINE")

package com.liar.byzymz.bishop.tookit.ui.theme

import androidx.annotation.FloatRange
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.core.graphics.ColorUtils

fun Color.blend(
    color: Color,
    @FloatRange(from = 0.0, to = 1.0) fraction: Float = 0.2f
): Color = Color(ColorUtils.blendARGB(this.toArgb(), color.toArgb(), fraction))

fun Int.blend(
    color: Color,
    @FloatRange(from = 0.0, to = 1.0) fraction: Float = 0.2f
): Int = ColorUtils.blendARGB(this, color.toArgb(), fraction)

fun Int.toColor() = Color(this)

fun ColorScheme.outlineVariant(
    luminance: Float = 0.3f,
    onTopOf: Color = surfaceContainer
) = onSecondaryContainer
    .copy(alpha = luminance)
    .compositeOver(onTopOf)

fun ColorScheme.suggestContainerColorBy(color: Color) = when (color) {
    onPrimary -> primary
    onSecondary -> secondary
    onTertiary -> tertiary
    onPrimaryContainer -> primaryContainer
    onSecondaryContainer -> secondaryContainer
    onTertiaryContainer -> tertiaryContainer
    onError -> error
    onErrorContainer -> errorContainer
    onSurfaceVariant -> surfaceVariant
    inverseOnSurface -> inverseSurface
    else -> surface
}

@Composable
inline fun takeColorFromScheme(
    action: @Composable ColorScheme.(isNightMode: Boolean) -> Color
) = animateColorAsState(
    MaterialTheme.colorScheme.run {
        action(
            if (LocalInspectionMode.current) false else LocalIsDarkTheme.current
        )
    }
).value

inline val ColorScheme.mixedContainer: Color
    @Composable get() = tertiaryContainer.blend(primaryContainer, 0.4f)

inline val ColorScheme.onMixedContainer: Color
    @Composable get() = onTertiaryContainer.blend(onPrimaryContainer, 0.4f)

inline val ColorScheme.primaryContainerFixed: Color
    @Composable get() = if (LocalIsDarkTheme.current)
        primaryContainer.copy(alpha = 0.6f)
    else
        primary.copy(alpha = 0.6f)

inline val ColorScheme.onPrimaryContainerFixed: Color
    @Composable get() = (if (LocalIsDarkTheme.current) onPrimaryContainer else onPrimary)
        .blend(Color.White)

inline val ColorScheme.secondaryContainerFixed: Color
    @Composable get() = if (LocalIsDarkTheme.current)
        secondaryContainer.copy(alpha = 0.6f)
    else
        secondary.copy(alpha = 0.6f)

inline val ColorScheme.onSecondaryContainerFixed: Color
    @Composable get() = (if (LocalIsDarkTheme.current) onSecondaryContainer else onSecondary)
        .blend(Color.White)

inline val ColorScheme.tertiaryContainerFixed: Color
    @Composable get() = if (LocalIsDarkTheme.current)
        tertiaryContainer.copy(alpha = 0.6f)
    else
        tertiary.copy(alpha = 0.6f)

inline val ColorScheme.onTertiaryContainerFixed: Color
    @Composable get() = (if (LocalIsDarkTheme.current) onTertiaryContainer else onTertiary)
        .blend(Color.White)

inline fun Color.takeIf(predicate: Boolean) =
    if (predicate) this else Color.Unspecified

inline fun Color.takeUnless(predicate: Boolean) = takeIf(!predicate)

@Composable
fun Color.inverse(
    fraction: (Boolean) -> Float = { 0.5f },
    darkMode: Boolean = LocalIsDarkTheme.current,
): Color = if (darkMode) blend(Color.White, fraction(true))
else blend(Color.Black, fraction(false))

@Composable
fun Color.inverse(
    fraction: (Boolean) -> Float = { 0.5f },
    color: (Boolean) -> Color,
    darkMode: Boolean = LocalIsDarkTheme.current,
): Color = if (darkMode) blend(color(true), fraction(true))
else blend(color(false), fraction(false))

fun Color.inverseByLuma(
    fraction: (Boolean) -> Float = { 0.5f },
): Color = if (luminance() < 0.3f) blend(Color.White, fraction(true))
else blend(Color.Black, fraction(false))

@Composable
fun Color.harmonizeWithPrimary(
    @FloatRange(from = 0.0, to = 1.0) fraction: Float = 0.2f
): Color = blend(MaterialTheme.colorScheme.primary, fraction)

inline val Green: Color
    @Composable get() = Color(0xFFBADB94).harmonizeWithPrimary(0.2f)

inline val Red: Color
    @Composable get() = Color(0xFFE06565).harmonizeWithPrimary(0.2f)

inline val Blue: Color
    @Composable get() = Color(0xFF0088CC).harmonizeWithPrimary(0.2f)

inline val Black: Color
    @Composable get() = Color(0xFF142329).harmonizeWithPrimary(0.2f)

inline val StrongBlack: Color
    @Composable get() = Color(0xFF141414).harmonizeWithPrimary(0.07f)

inline val White: Color
    @Composable get() = Color(0xFFFFFFFF).harmonizeWithPrimary(0.07f)

inline val BitcoinColor: Color
    @Composable get() = Color(0xFFF7931A).harmonizeWithPrimary(0.2f)

inline val USDTColor: Color
    @Composable get() = Color(0xFF50AF95).harmonizeWithPrimary(0.2f)

inline val TONSpaceColor: Color
    @Composable get() = Color(0xFF232328).harmonizeWithPrimary(0.1f)

inline val TONColor: Color
    @Composable get() = Color(0xFF0098EA).harmonizeWithPrimary(0.2f)

inline val BoostyColor: Color
    @Composable get() = Color(0xFFF15F2C).harmonizeWithPrimary(0.2f)