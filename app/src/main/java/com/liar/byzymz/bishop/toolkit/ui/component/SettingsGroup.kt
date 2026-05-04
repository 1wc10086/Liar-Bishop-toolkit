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

package com.liar.byzymz.bishop.tookit.ui.component

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Shape

internal val LocalItemPosition = compositionLocalOf { SettingsItemPosition.Single }
internal val LocalCornerRadius  = compositionLocalOf { 6.dp }
internal val LocalCornerRadius2 = compositionLocalOf { 16.dp }
internal val LocalCornerRadius3 = compositionLocalOf { 24.dp }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val settingsEntryShapes: ListItemShapes
    @Composable get() {
        val position = LocalItemPosition.current
        val r  = LocalCornerRadius.current
        val r2 = LocalCornerRadius2.current
        val r3 = LocalCornerRadius3.current

        val pressedShape = when (position) {
            SettingsItemPosition.Single -> RoundedCornerShape(r3)
            else                       -> RoundedCornerShape(r2)
        }

        val normalShape = when (position) {
            SettingsItemPosition.Single -> RoundedCornerShape(
            topStart = r2, topEnd = r2, bottomStart = r2, bottomEnd = r2
        )
        SettingsItemPosition.Middle -> RoundedCornerShape(
            topStart = r, topEnd = r, bottomStart = r, bottomEnd = r
        )

            SettingsItemPosition.Top    -> RoundedCornerShape(
                topStart    = r2,
                topEnd      = r2,
                bottomStart = r,
                bottomEnd   = r,
            )
            SettingsItemPosition.Bottom -> RoundedCornerShape(
                topStart    = r,
                topEnd      = r,
                bottomStart = r2,
                bottomEnd   = r2,
            )
        }

        return ListItemDefaults.shapes(
            shape        = normalShape,
            pressedShape = pressedShape,
            focusedShape = pressedShape,
        )
    }

@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 6.dp,
    spacing: Dp = 2.dp,
    content: @Composable SettingsGroupScope.() -> Unit
) {
    val scope = SettingsGroupScopeImpl()
    scope.content()
    val itemCount = scope.items.size

    CompositionLocalProvider(LocalCornerRadius provides cornerRadius) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            scope.items.forEachIndexed { index, item ->
                val position = when {
                    itemCount == 1  -> SettingsItemPosition.Single
                    index == 0      -> SettingsItemPosition.Top
                    index == itemCount - 1 -> SettingsItemPosition.Bottom
                    else            -> SettingsItemPosition.Middle
                }
                CompositionLocalProvider(LocalItemPosition provides position) {
                    item()
                }
            }
        }
    }
}

interface SettingsGroupScope {
    fun item(content: @Composable () -> Unit)
}

private class SettingsGroupScopeImpl : SettingsGroupScope {
    val items = mutableListOf<@Composable () -> Unit>()
    override fun item(content: @Composable () -> Unit) { items.add(content) }
}
@Composable
internal fun resolvedSettingsShape(override: Shape? = null): Shape {
    val position = LocalItemPosition.current
    val r  = LocalCornerRadius.current
    val r2 = LocalCornerRadius2.current
    return override ?: when (position) {
        SettingsItemPosition.Single -> RoundedCornerShape(
            topStart = r2, topEnd = r2, bottomStart = r2, bottomEnd = r2
        )
        SettingsItemPosition.Middle -> RoundedCornerShape(
            topStart = r, topEnd = r, bottomStart = r, bottomEnd = r
        )
        SettingsItemPosition.Top    -> RoundedCornerShape(
            topStart = r2, topEnd = r2, bottomStart = r, bottomEnd = r
        )
        SettingsItemPosition.Bottom -> RoundedCornerShape(
            topStart = r, topEnd = r, bottomStart = r2, bottomEnd = r2
        )
    }
}

@Composable
internal fun resolvedSettingsPressedShape(override: Shape? = null): Shape {
    val position = LocalItemPosition.current
    val r2 = LocalCornerRadius2.current
    val r3 = LocalCornerRadius3.current
    val medium = 12.dp
    return override ?: when (position) {
        SettingsItemPosition.Single -> RoundedCornerShape(r3)
        SettingsItemPosition.Top    -> RoundedCornerShape(r2) 
        SettingsItemPosition.Middle -> RoundedCornerShape(medium)
        SettingsItemPosition.Bottom -> RoundedCornerShape(r2)
    }
}
@Composable
fun Modifier.autoSettingsCorners(): Modifier = this.clip(resolvedSettingsShape())

enum class SettingsItemPosition { Single, Top, Middle, Bottom }