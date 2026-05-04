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

package com.liar.byzymz.bishop.tookit.ui.component.buttons

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.liar.byzymz.bishop.tookit.ui.component.other.ShapeDefaults

@Composable
fun AppExtendedFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = ShapeDefaults.large,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    icon: (@Composable () -> Unit)? = null,
    text: @Composable () -> Unit
) {
    ExtendedFloatingActionButton(
        onClick        = onClick,
        modifier       = modifier,
        shape          = shape,
        containerColor = containerColor,
        contentColor   = contentColor,
        elevation      = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        icon = icon ?: {},
        text = text
    )
}

@Composable
fun AppFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = ShapeDefaults.large,
    containerColor: Color = MaterialTheme.colorScheme.tertiaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onTertiaryContainer,
    content: @Composable () -> Unit
) {
    FloatingActionButton(
        onClick        = onClick,
        modifier       = modifier,
        shape          = shape,
        containerColor = containerColor,
        contentColor   = contentColor,
        elevation      = FloatingActionButtonDefaults.elevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        content = content
    )
}