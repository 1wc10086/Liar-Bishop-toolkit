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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

val FancyTransitionEasing = CubicBezierEasing(0.48f, 0.19f, 0.05f, 1.03f)

val AlphaEasing         = CubicBezierEasing(0.4f,  0.4f,  0.17f, 0.9f)
val PointToPointEasing  = CubicBezierEasing(0.55f, 0.55f, 0f,    1f)

@Composable
fun ColorScheme.animated(
    spec: AnimationSpec<Color> = tween(durationMillis = 400, easing = FancyTransitionEasing)
): ColorScheme = ColorScheme(
    primary                 = animateColorAsState(primary,                 spec, "primary").value,
    onPrimary               = animateColorAsState(onPrimary,               spec, "onPrimary").value,
    primaryContainer        = animateColorAsState(primaryContainer,        spec, "primaryContainer").value,
    onPrimaryContainer      = animateColorAsState(onPrimaryContainer,      spec, "onPrimaryContainer").value,
    inversePrimary          = animateColorAsState(inversePrimary,          spec, "inversePrimary").value,

    secondary               = animateColorAsState(secondary,               spec, "secondary").value,
    onSecondary             = animateColorAsState(onSecondary,             spec, "onSecondary").value,
    secondaryContainer      = animateColorAsState(secondaryContainer,      spec, "secondaryContainer").value,
    onSecondaryContainer    = animateColorAsState(onSecondaryContainer,    spec, "onSecondaryContainer").value,

    tertiary                = animateColorAsState(tertiary,                spec, "tertiary").value,
    onTertiary              = animateColorAsState(onTertiary,              spec, "onTertiary").value,
    tertiaryContainer       = animateColorAsState(tertiaryContainer,       spec, "tertiaryContainer").value,
    onTertiaryContainer     = animateColorAsState(onTertiaryContainer,     spec, "onTertiaryContainer").value,

    background              = animateColorAsState(background,              spec, "background").value,
    onBackground            = animateColorAsState(onBackground,            spec, "onBackground").value,

    surface                 = animateColorAsState(surface,                 spec, "surface").value,
    onSurface               = animateColorAsState(onSurface,               spec, "onSurface").value,
    surfaceVariant          = animateColorAsState(surfaceVariant,          spec, "surfaceVariant").value,
    onSurfaceVariant        = animateColorAsState(onSurfaceVariant,        spec, "onSurfaceVariant").value,
    surfaceTint             = animateColorAsState(surfaceTint,             spec, "surfaceTint").value,
    inverseSurface          = animateColorAsState(inverseSurface,          spec, "inverseSurface").value,
    inverseOnSurface        = animateColorAsState(inverseOnSurface,        spec, "inverseOnSurface").value,

    surfaceBright           = animateColorAsState(surfaceBright,           spec, "surfaceBright").value,
    surfaceDim              = animateColorAsState(surfaceDim,              spec, "surfaceDim").value,
    surfaceContainer        = animateColorAsState(surfaceContainer,        spec, "surfaceContainer").value,
    surfaceContainerHigh    = animateColorAsState(surfaceContainerHigh,    spec, "surfaceContainerHigh").value,
    surfaceContainerHighest = animateColorAsState(surfaceContainerHighest, spec, "surfaceContainerHighest").value,
    surfaceContainerLow     = animateColorAsState(surfaceContainerLow,     spec, "surfaceContainerLow").value,
    surfaceContainerLowest  = animateColorAsState(surfaceContainerLowest,  spec, "surfaceContainerLowest").value,

    error                   = animateColorAsState(error,                   spec, "error").value,
    onError                 = animateColorAsState(onError,                 spec, "onError").value,
    errorContainer          = animateColorAsState(errorContainer,          spec, "errorContainer").value,
    onErrorContainer        = animateColorAsState(onErrorContainer,        spec, "onErrorContainer").value,

    outline                 = animateColorAsState(outline,                 spec, "outline").value,
    outlineVariant          = animateColorAsState(outlineVariant,          spec, "outlineVariant").value,
    scrim                   = animateColorAsState(scrim,                   spec, "scrim").value,
)

object Transitions {
    val DefaultTransitionIn  = fadeIn(tween(300))
    val DefaultTransitionOut = fadeOut(tween(300))

    val FadeTransitionIn  = fadeIn(tween(250)) + scaleIn(tween(250), initialScale = 0.975f)
    val FadeTransitionOut = fadeOut(tween(250))

    val SlidingTransitionIn     = fadeIn(tween(350)) + slideInHorizontally(tween(350)) {  it / 16 }
    val BackSlidingTransitionIn = fadeIn(tween(350)) + slideInHorizontally(tween(350)) { -it / 16 }

    val SlidingTransitionOut     = fadeOut(tween(350)) + slideOutHorizontally(tween(350)) { -it / 16 }
    val BackSlidingTransitionOut = fadeOut(tween(350)) + slideOutHorizontally(tween(350)) {  it / 16 }

    val NoEnterAnimation = fadeIn(tween(0))
    val NoExitAnimation  = fadeOut(tween(0))
}

@Composable
fun DefaultTransition(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible  = visible,
        modifier = modifier,
        enter    = Transitions.DefaultTransitionIn,
        exit     = Transitions.DefaultTransitionOut
    ) { content() }
}

@Composable
fun SlidingTransition(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    val density = LocalDensity.current
    AnimatedVisibility(
        visible  = visible,
        modifier = modifier,
        enter    = slideInVertically(tween(300)) {
            with(density) { (-12).dp.toPx() }.roundToInt()
        } + fadeIn(tween(300)),
        exit     = slideOutVertically(tween(150)) {
            with(density) { (-10).dp.toPx() }.roundToInt()
        } + fadeOut(tween(100)),
        content  = content
    )
}

@Composable
fun ExpandingTransition(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible  = visible,
        modifier = modifier,
        enter    = expandVertically(tween(400)) + fadeIn(tween(400)),
        exit     = shrinkVertically(tween(350)) + fadeOut(tween(200)),
        content  = content
    )
}

@Composable
fun HorizontalExpandingTransition(
    visible: Boolean,
    startDirection: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    val enterAnimation = remember(startDirection) {
        if (startDirection) expandHorizontally(expandFrom = Alignment.Start) + fadeIn() + slideInHorizontally { -it }
        else                expandHorizontally()                              + fadeIn() + slideInHorizontally {  it }
    }
    val exitAnimation = remember(startDirection) {
        if (startDirection) shrinkHorizontally(shrinkTowards = Alignment.Start) + fadeOut() + slideOutHorizontally { -it }
        else                shrinkHorizontally()                                 + fadeOut() + slideOutHorizontally {  it }
    }
    AnimatedVisibility(
        visible  = visible,
        modifier = modifier,
        enter    = enterAnimation,
        exit     = exitAnimation,
        content  = content
    )
}

@Composable
fun FadeTransitionPreservingSpace(
    visible: Boolean,
    modifier: Modifier = Modifier,
    animationSpec: AnimationSpec<Float> = tween(durationMillis = 300, easing = EaseInOut),
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        if (visible) 1f else 0f,
        label         = "",
        animationSpec = animationSpec
    )
    Box(modifier = modifier.alpha(alpha)) { content() }
}