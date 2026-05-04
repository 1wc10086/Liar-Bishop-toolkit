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

import android.content.SharedPreferences
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.preference.PreferenceManager
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.theme.IconColorUtils

const val PREF_ICON_SHAPE_INDEX    = "icon_shape_index"
const val DEFAULT_ICON_SHAPE_INDEX = 6

data class IconShapeEntry(
    val shape: Shape?,
    val padding: Dp = 6.dp,
    val iconSize: Dp = 24.dp,
    @StringRes val nameResId: Int
)

val iconShapeNameRes: List<Int> = listOf(
    R.string.icon_shape_none,
    R.string.icon_shape_circle,
    R.string.icon_shape_rounded_small,
    R.string.icon_shape_rounded_medium,
    R.string.icon_shape_rounded_large,
    R.string.icon_shape_cut,
    R.string.icon_shape_cookie9,
    R.string.icon_shape_cookie6,
    R.string.icon_shape_cookie4,
    R.string.icon_shape_clover4,
    R.string.icon_shape_clover8,
    R.string.icon_shape_sunny,
    R.string.icon_shape_very_sunny,
    R.string.icon_shape_flower,
    R.string.icon_shape_burst,
    R.string.icon_shape_soft_burst,
    R.string.icon_shape_gem,
    R.string.icon_shape_diamond,
    R.string.icon_shape_puffy,
    R.string.icon_shape_puffy_diamond,
)

@Composable
fun rememberIconShapeEntries(): List<IconShapeEntry> {
    val s9      = MaterialShapes.Cookie9Sided.toShape()
    val s6      = MaterialShapes.Cookie6Sided.toShape()
    val s4      = MaterialShapes.Cookie4Sided.toShape()
    val cl4     = MaterialShapes.Clover4Leaf.toShape()
    val cl8     = MaterialShapes.Clover8Leaf.toShape()
    val sunny   = MaterialShapes.Sunny.toShape()
    val vsunny  = MaterialShapes.VerySunny.toShape()
    val flower  = MaterialShapes.Flower.toShape()
    val burst   = MaterialShapes.Burst.toShape()
    val sburst  = MaterialShapes.SoftBurst.toShape()
    val gem     = MaterialShapes.Gem.toShape()
    val diamond = MaterialShapes.Diamond.toShape()
    val puffy   = MaterialShapes.Puffy.toShape()
    val puffyd  = MaterialShapes.PuffyDiamond.toShape()

    return remember(s9, s6, s4, cl4, cl8, sunny, vsunny, flower,
                    burst, sburst, gem, diamond, puffy, puffyd) {
        val n = iconShapeNameRes
        listOf(
            IconShapeEntry(null,                    0.dp, 24.dp, n[0]),
            IconShapeEntry(CircleShape,             6.dp, 24.dp, n[1]),
            IconShapeEntry(RoundedCornerShape(12.dp), 6.dp, 24.dp, n[2]),
            IconShapeEntry(RoundedCornerShape(16.dp), 6.dp, 24.dp, n[3]),
            IconShapeEntry(RoundedCornerShape(24.dp), 6.dp, 24.dp, n[4]),
            IconShapeEntry(CutCornerShape(8.dp),    8.dp, 24.dp, n[5]),
            IconShapeEntry(s9,                      8.dp, 24.dp, n[6]),
            IconShapeEntry(s6,                      8.dp, 24.dp, n[7]),
            IconShapeEntry(s4,                      8.dp, 24.dp, n[8]),
            IconShapeEntry(cl4,                     8.dp, 24.dp, n[9]),
            IconShapeEntry(cl8,                     8.dp, 24.dp, n[10]),
            IconShapeEntry(sunny,                   8.dp, 24.dp, n[11]),
            IconShapeEntry(vsunny,                  8.dp, 24.dp, n[12]),
            IconShapeEntry(flower,                  8.dp, 24.dp, n[13]),
            IconShapeEntry(burst,                   8.dp, 24.dp, n[14]),
            IconShapeEntry(sburst,                  8.dp, 24.dp, n[15]),
            IconShapeEntry(gem,                     8.dp, 24.dp, n[16]),
            IconShapeEntry(diamond,                 8.dp, 24.dp, n[17]),
            IconShapeEntry(puffy,                   8.dp, 24.dp, n[18]),
            IconShapeEntry(puffyd,                  8.dp, 24.dp, n[19]),
        )
    }
}

@Composable
fun rememberIconShapeIndex(): Int {
    val context    = LocalContext.current
    val prefs      = remember { PreferenceManager.getDefaultSharedPreferences(context) }
    val indexState = remember {
        mutableIntStateOf(prefs.getInt(PREF_ICON_SHAPE_INDEX, DEFAULT_ICON_SHAPE_INDEX))
    }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == PREF_ICON_SHAPE_INDEX) {
                indexState.intValue = prefs.getInt(PREF_ICON_SHAPE_INDEX, DEFAULT_ICON_SHAPE_INDEX)
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return indexState.intValue
}

@Composable
fun rememberCurrentIconShapeEntry(overrideEntry: IconShapeEntry? = null): IconShapeEntry {
    if (overrideEntry != null) return overrideEntry
    val entries = rememberIconShapeEntries()
    val index   = rememberIconShapeIndex()
    return entries.getOrElse(index) { entries[DEFAULT_ICON_SHAPE_INDEX] }
}

@Composable
fun DynamicIconShapeContainer(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    overrideEntry: IconShapeEntry? = null,
    content: @Composable () -> Unit
) {
    val entry = rememberCurrentIconShapeEntry(overrideEntry)
    
    val colorScheme = MaterialTheme.colorScheme
    val (containerColor, contentColor) = IconColorUtils.rememberIconColors(colorScheme)

    AnimatedContent(
        targetState    = entry,
        transitionSpec = {
            (fadeIn(spring()) +
                    scaleIn(initialScale = 0.82f, animationSpec = spring()) +
                    slideInVertically(spring()) { -it / 4 }) togetherWith
            (fadeOut(spring()) +
                    scaleOut(targetScale = 0.82f, animationSpec = spring()) +
                    slideOutVertically(spring()) { it / 4 }) using
            SizeTransform(clip = false)
        },
        modifier = modifier
    ) { currentEntry ->
        if (!enabled || currentEntry.shape == null) {
            Box(contentAlignment = Alignment.Center) { content() }
        } else {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .materialShadow(
                            shape     = currentEntry.shape,
                            elevation = 0.65.dp,
                            isClipped = true,
                            color     = Color.Black
                        )
                        .background(color = containerColor, shape = currentEntry.shape)
                        .clip(currentEntry.shape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(currentEntry.iconSize)) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun IconShapePreviewBox(
    entry: IconShapeEntry,
    modifier: Modifier = Modifier
) {
    val outline = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
    Box(modifier = modifier.size(40.dp), contentAlignment = Alignment.Center) {
        when (val shape = entry.shape) {
            null -> Icon(
                imageVector        = Icons.Rounded.Block,
                contentDescription = null,
                tint               = outline,
                modifier           = Modifier.size(26.dp)
            )
            else -> Box(modifier = Modifier.size(32.dp).border(2.dp, outline, shape))
        }
    }
}
