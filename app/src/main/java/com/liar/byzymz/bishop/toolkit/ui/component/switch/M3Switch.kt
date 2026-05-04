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

package com.liar.byzymz.bishop.tookit.ui.component.switch

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun M3Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    
    LaunchedEffect(checked) {
        progress.animateTo(
            targetValue = if (checked) 1f else 0f,
            animationSpec = SwitchAnimationSpec
        )
    }
    
    val toggleableModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            onValueChange = onCheckedChange,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = interactionSource,
            indication = null
        )
    } else {
        Modifier
    }

    Box(
        modifier
            .then(toggleableModifier)
            .wrapContentSize(Alignment.Center)
            .requiredSize(SwitchWidth, SwitchHeight)
    ) {
        SwitchImpl(
            checked = checked,
            enabled = enabled,
            colors = colors,
            progress = progress.value,
            isPressed = isPressed
        )
    }
}

@Composable
private fun SwitchImpl(
    checked: Boolean,
    enabled: Boolean,
    colors: SwitchColors,
    progress: Float,
    isPressed: Boolean
) {
    Canvas(
        Modifier.requiredSize(SwitchWidth, SwitchHeight)
    ) {
        val trackColor = getInterpolatedColor(
            uncheckedColor = colors.uncheckedTrackColor,
            checkedColor = colors.checkedTrackColor,
            disabledUncheckedColor = colors.disabledUncheckedTrackColor,
            disabledCheckedColor = colors.disabledCheckedTrackColor,
            enabled = enabled,
            checked = checked,
            progress = progress
        )
        
        val thumbColor = getInterpolatedColor(
            uncheckedColor = colors.uncheckedThumbColor,
            checkedColor = colors.checkedThumbColor,
            disabledUncheckedColor = colors.disabledUncheckedThumbColor,
            disabledCheckedColor = colors.disabledCheckedThumbColor,
            enabled = enabled,
            checked = checked,
            progress = progress
        )
        
        val borderColor = getInterpolatedColor(
            uncheckedColor = colors.uncheckedBorderColor,
            checkedColor = colors.checkedBorderColor,
            disabledUncheckedColor = colors.disabledUncheckedBorderColor,
            disabledCheckedColor = colors.disabledCheckedBorderColor,
            enabled = enabled,
            checked = checked,
            progress = progress
        )
        
        drawTrack(
            trackColor = trackColor,
            borderColor = borderColor
        )
        
        drawThumb(
            thumbColor = thumbColor,
            progress = progress,
            isPressed = isPressed,
            checked = checked
        )
    }
}

private fun DrawScope.drawTrack(
    trackColor: Color,
    borderColor: Color
) {
    val trackWidth = SwitchWidth.toPx()
    val trackHeight = SwitchHeight.toPx()
    val trackRadius = trackHeight / 2f
    
    drawRoundRect(
        color = trackColor,
        topLeft = Offset.Zero,
        size = Size(trackWidth, trackHeight),
        cornerRadius = CornerRadius(trackRadius, trackRadius)
    )
    
    if (borderColor.alpha > 0f) {
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(TrackStrokeWidth.toPx() / 2, TrackStrokeWidth.toPx() / 2),
            size = Size(
                trackWidth - TrackStrokeWidth.toPx(),
                trackHeight - TrackStrokeWidth.toPx()
            ),
            cornerRadius = CornerRadius(trackRadius, trackRadius),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = TrackStrokeWidth.toPx()
            )
        )
    }
}

private fun DrawScope.drawThumb(
    thumbColor: Color,
    progress: Float,
    isPressed: Boolean,
    checked: Boolean
) {
    val trackWidth = SwitchWidth.toPx()
    val trackHeight = SwitchHeight.toPx()

    val uncheckedThumbRadius = ThumbUncheckedDiameter.toPx() / 2f
    val checkedThumbRadius = ThumbDiameter.toPx() / 2f

    val pressedUncheckedRadius = ThumbDiameter.toPx() / 2f
    val pressedCheckedRadius = ThumbPressedDiameter.toPx() / 2f
    
    val normalThumbRadius = lerp(
        start = uncheckedThumbRadius,
        stop = checkedThumbRadius,
        fraction = progress
    )
    
    val pressedThumbRadius = lerp(
        start = pressedUncheckedRadius,
        stop = pressedCheckedRadius,
        fraction = progress
    )

    val currentDrawRadius = if (isPressed) {
        pressedThumbRadius
    } else {
        normalThumbRadius
    }

    val fixedThumbRadius = ThumbDiameter.toPx() / 2f
    val thumbPadding = ThumbTrackGap.toPx()

    val minThumbOffset = thumbPadding + fixedThumbRadius
    val maxThumbOffset = trackWidth - thumbPadding - fixedThumbRadius

    val thumbOffset = lerp(
        start = minThumbOffset,
        stop = maxThumbOffset,
        fraction = progress
    )

    drawCircle(
        color = thumbColor,
        radius = currentDrawRadius,
        center = Offset(thumbOffset, trackHeight / 2f)
    )
}


@Stable
private fun getInterpolatedColor(
    uncheckedColor: Color,
    checkedColor: Color,
    disabledUncheckedColor: Color,
    disabledCheckedColor: Color,
    enabled: Boolean,
    checked: Boolean,
    progress: Float
): Color {
    return if (enabled) {
        lerp(uncheckedColor, checkedColor, progress)
    } else {
        lerp(disabledUncheckedColor, disabledCheckedColor, progress)
    }
}

private val SwitchWidth = 52.dp
private val SwitchHeight = 32.dp
private val ThumbUncheckedDiameter = 16.dp
private val ThumbDiameter = 24.dp
private val ThumbPressedDiameter = 28.dp
private val TrackStrokeWidth = 2.dp
private val ThumbTrackGap = 4.dp

private val SwitchAnimationSpec: AnimationSpec<Float> = TweenSpec(
    durationMillis = 250 // mtrl_switch_thumb_motion_duration
)

private fun lerp(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}