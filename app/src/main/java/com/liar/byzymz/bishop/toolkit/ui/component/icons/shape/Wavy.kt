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

package com.liar.byzymz.bishop.tookit.ui.component.icons.shape;

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.sin

enum class WaveEdge {
    Top,
    Bottom,
    Both
}

class SineWaveShape(
    private val amplitude: Float,
    private val frequency: Float,
    private val edge: WaveEdge,
    private val stepPx: Float = 4f
) : Shape {

    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {

        val width = size.width
        val height = size.height
        val path = Path()

        val omega = 2f * PI.toFloat() * frequency / width

        /* ───────────── TOP EDGE ───────────── */
        if (edge == WaveEdge.Top || edge == WaveEdge.Both) {
            path.moveTo(0f, amplitude)

            var x = 0f
            while (x <= width) {
                val y = amplitude + amplitude * sin(omega * x)
                path.lineTo(x, y)
                x += stepPx
            }
        } else {
            path.moveTo(0f, 0f)
            path.lineTo(width, 0f)
        }

        /* ───────────── RIGHT EDGE ───────────── */
        path.lineTo(width, height)

        /* ───────────── BOTTOM EDGE ───────────── */
        if (edge == WaveEdge.Bottom || edge == WaveEdge.Both) {
            var x = width
            while (x >= 0f) {
                val y = height - amplitude + amplitude * sin(omega * x)
                path.lineTo(x, y)
                x -= stepPx
            }
        } else {
            path.lineTo(0f, height)
        }

        /* ───────────── LEFT EDGE ───────────── */
        path.lineTo(0f, if (edge == WaveEdge.Top || edge == WaveEdge.Both) amplitude else 0f)

        path.close()
        return Outline.Generic(path)
    }
}
