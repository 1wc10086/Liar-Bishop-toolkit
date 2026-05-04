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

package com.liar.byzymz.bishop.tookit.ui.component.other

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

object ShapeDefaults {

    @Composable
    fun getDefault(): Shape = MaterialTheme.shapes.medium

    @Composable
    fun getPressed(): Shape = MaterialTheme.shapes.small

    val extremeSmall: Shape get() = RoundedCornerShape(2.dp)
    val extraSmall:   Shape get() = RoundedCornerShape(4.dp)
    val pressed:      Shape get() = RoundedCornerShape(6.dp)
    val mini:         Shape get() = RoundedCornerShape(8.dp)
    val smallMini:    Shape get() = RoundedCornerShape(10.dp)
    val small:        Shape get() = RoundedCornerShape(12.dp)
    val default:      Shape get() = RoundedCornerShape(16.dp)
    val large:        Shape get() = RoundedCornerShape(20.dp)
    val extraLarge:   Shape get() = RoundedCornerShape(24.dp)
    val extremeLarge: Shape get() = RoundedCornerShape(28.dp)
    val circle:       Shape get() = RoundedCornerShape(percent = 50)

    val top: Shape
        get() = RoundedCornerShape(
            topStart = 16.dp, topEnd = 16.dp,
            bottomStart = 4.dp, bottomEnd = 4.dp
        )
    val center: Shape
        get() = RoundedCornerShape(4.dp)
    val bottom: Shape
        get() = RoundedCornerShape(
            topStart = 4.dp, topEnd = 4.dp,
            bottomStart = 16.dp, bottomEnd = 16.dp
        )
    val start: Shape
        get() = RoundedCornerShape(
            topStart = 16.dp, topEnd = 4.dp,
            bottomStart = 16.dp, bottomEnd = 4.dp
        )
    val end: Shape
        get() = RoundedCornerShape(
            topStart = 4.dp, topEnd = 16.dp,
            bottomStart = 4.dp, bottomEnd = 16.dp
        )
    val smallTop: Shape
        get() = RoundedCornerShape(
            topStart = 12.dp, topEnd = 12.dp,
            bottomStart = 4.dp, bottomEnd = 4.dp
        )
    val smallBottom: Shape
        get() = RoundedCornerShape(
            topStart = 4.dp, topEnd = 4.dp,
            bottomStart = 12.dp, bottomEnd = 12.dp
        )
    val smallStart: Shape
        get() = RoundedCornerShape(
            topStart = 12.dp, topEnd = 4.dp,
            bottomStart = 12.dp, bottomEnd = 4.dp
        )
    val smallEnd: Shape
        get() = RoundedCornerShape(
            topStart = 4.dp, topEnd = 12.dp,
            bottomStart = 4.dp, bottomEnd = 12.dp
        )
        
    fun byIndex(index: Int, size: Int, vertical: Boolean = true): Shape = when {
        index == -1 || size == 1 -> default
        index == 0               -> if (vertical) top else start
        index == size - 1        -> if (vertical) bottom else end
        else                     -> center
    }
}