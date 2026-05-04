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

package com.liar.byzymz.bishop.tookit.ui.component.icons;

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

val HeartShape: Shape = object : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            val height = size.height
            val width = size.width
            moveTo(0.5f * width, 0.25f * height)
            cubicTo(
                0.5f * width,
                0.225f * height,
                0.45833334f * width,
                0.125f * height,
                0.29166666f * width,
                0.125f * height
            )
            cubicTo(
                0.041666668f * width,
                0.125f * height,
                0.041666668f * width,
                0.4f * height,
                0.041666668f * width,
                0.4f * height
            )
            cubicTo(
                0.041666668f * width,
                0.5833333f * height,
                0.20833333f * width,
                0.76666665f * height,
                0.5f * width,
                0.9166667f * height
            )
            cubicTo(
                0.7916667f * width,
                0.76666665f * height,
                0.9583333f * width,
                0.5833333f * height,
                0.9583333f * width,
                0.4f * height
            )
            cubicTo(
                0.9583333f * width,
                0.4f * height,
                0.9583333f * width,
                0.125f * height,
                0.7083333f * width,
                0.125f * height
            )
            cubicTo(
                0.5833333f * width,
                0.125f * height,
                0.5f * width,
                0.225f * height,
                0.5f * width,
                0.25f * height
            )
            close()
        }


        return Outline.Generic(path)
    }
}