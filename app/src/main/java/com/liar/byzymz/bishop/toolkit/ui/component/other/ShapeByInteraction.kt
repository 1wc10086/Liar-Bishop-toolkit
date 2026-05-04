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

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

private fun <T> lessSpringySpec() = spring<T>(
    dampingRatio = 0.4f,
    stiffness    = Spring.StiffnessLow
)

@Stable
private class AnimatedCornerShape(
    initialShape : CornerBasedShape,
    private val density      : Density,
    private val animationSpec: FiniteAnimationSpec<Float>,
) : Shape {

    private var size: Size = Size(
        width  = with(density) { 48.dp.toPx() },
        height = with(density) { 48.dp.toPx() }
    )

    private fun CornerSize.toPx() = toPx(size, density)

    private val topStart    = Animatable(initialShape.topStart.toPx())
    private val topEnd      = Animatable(initialShape.topEnd.toPx())
    private val bottomStart = Animatable(initialShape.bottomStart.toPx())
    private val bottomEnd   = Animatable(initialShape.bottomEnd.toPx())

    private val halfHeight get() = size.height / 2f

    private fun Animatable<Float, AnimationVector1D>.bounded() =
        value.coerceIn(0f, halfHeight)

    suspend fun animateTo(target: CornerBasedShape) = coroutineScope {
        launch { topStart   .animateTo(target.topStart   .toPx(), animationSpec) }
        launch { topEnd     .animateTo(target.topEnd     .toPx(), animationSpec) }
        launch { bottomStart.animateTo(target.bottomStart.toPx(), animationSpec) }
        launch { bottomEnd  .animateTo(target.bottomEnd  .toPx(), animationSpec) }
    }

    override fun createOutline(
        size           : Size,
        layoutDirection: LayoutDirection,
        density        : Density
    ): Outline {
        if (size.width > 1f && size.height > 1f) this.size = size
        return androidx.compose.foundation.shape.RoundedCornerShape(
            topStart    = CornerSize(topStart   .bounded()),
            topEnd      = CornerSize(topEnd     .bounded()),
            bottomStart = CornerSize(bottomStart.bounded()),
            bottomEnd   = CornerSize(bottomEnd  .bounded()),
        ).createOutline(size, layoutDirection, density)
    }
}

@Composable
private fun rememberAnimatedShape(
    currentShape : CornerBasedShape,
    animationSpec: FiniteAnimationSpec<Float> = lessSpringySpec(),
): AnimatedCornerShape {
    val density = LocalDensity.current
    val state = remember(animationSpec, density) {
        AnimatedCornerShape(
            initialShape  = currentShape,
            density       = density,
            animationSpec = animationSpec
        )
    }

    val channel = remember { Channel<CornerBasedShape>(Channel.CONFLATED) }
    SideEffect { channel.trySend(currentShape) }

    LaunchedEffect(state, channel) {
        for (target in channel) {
            val newest = channel.tryReceive().getOrNull() ?: target
            launch { state.animateTo(newest) }
        }
    }

    return state
}

@Composable
fun shapeByInteraction(
    shape            : Shape,
    pressedShape     : Shape,
    interactionSource: InteractionSource?,
    animationSpec    : FiniteAnimationSpec<Float> = lessSpringySpec(),
    enabled          : Boolean = true
): Shape {
    if (!enabled || interactionSource == null) return shape

    val pressed by interactionSource.collectIsPressedAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val targetShape = if (pressed || focused) pressedShape else shape
    
    if (targetShape is CornerBasedShape) {
        return rememberAnimatedShape(
            currentShape  = targetShape,
            animationSpec = animationSpec
        )
    }
    return targetShape
}