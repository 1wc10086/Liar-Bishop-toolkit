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

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.gigamole.composeshadowsplus.rsblur.rsBlurShadow
import com.zedalpha.shadowgadgets.compose.clippedShadow

fun Modifier.materialShadow(
    shape: Shape,
    elevation: Dp,
    enabled: Boolean = true,
    isClipped: Boolean = true,
    color: Color = Color.Black
) = composed {
    val isConcavePath by remember(shape) {
        derivedStateOf {
            shape.createOutline(
                size = Size(1f, 1f),
                layoutDirection = LayoutDirection.Ltr,
                density = Density(1f)
            ).let {
                it is Outline.Generic && !it.path.isConvex
            }
        }
    }
    val elev = animateDpAsState(if (enabled) elevation else 0.dp).value

    if (elev > 0.dp) {
        when {
            isConcavePath && Build.VERSION.SDK_INT < Build.VERSION_CODES.Q -> {
                val api21Shadow = Modifier.rsBlurShadow(
                    shape = shape,
                    radius = elev,
                    isAlphaContentClip = isClipped,
                    color = color
                )

                api21Shadow
            }

            else -> {
                val api29Shadow = if (isClipped) {
                    Modifier.clippedShadow(
                        shape = shape,
                        elevation = elev,
                        ambientColor = color,
                        spotColor = color
                    )
                } else {
                    Modifier.shadow(
                        shape = shape,
                        elevation = elev,
                        ambientColor = color,
                        spotColor = color
                    )
                }

                api29Shadow
            }
        }
    } else Modifier
}