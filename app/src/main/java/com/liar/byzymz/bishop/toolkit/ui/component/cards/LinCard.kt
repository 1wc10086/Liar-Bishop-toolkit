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

package com.liar.byzymz.bishop.tookit.ui.component.cards

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.liar.byzymz.bishop.tookit.ui.component.resolvedSettingsPressedShape
import com.liar.byzymz.bishop.tookit.ui.component.resolvedSettingsShape
import com.liar.byzymz.bishop.tookit.ui.component.other.DynamicIconShapeContainer
import com.liar.byzymz.bishop.tookit.ui.component.other.container
import com.liar.byzymz.bishop.tookit.ui.component.other.shapeByInteraction
import com.liar.byzymz.bishop.tookit.ui.component.switch.EnhancedSwitch
import com.liar.byzymz.bishop.tookit.ui.theme.AppTypography

private val IconStartTransition: AnimatedContentTransitionScope<ImageVector>.() -> ContentTransform =
    {
        (fadeIn() + scaleIn() + slideInVertically()) togetherWith
                (fadeOut() + scaleOut() + slideOutVertically()) using
                SizeTransform(clip = false)
    }
/*
/不要改Color相关,内部Color计算很复杂,乱改会让夜间日间颜色混乱
*/
@Composable
fun LinCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    shape: Shape? = null,
    pressedShape: Shape? = null,
    enabled: Boolean = true,

    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    iconTint: Color = Color.Unspecified,
    enableIconShape: Boolean = true,
    autoShadowElevation: Dp = 1.dp,

    enableSwitchMode: Boolean = false,
    isChecked: Boolean = false,
    onSwitchChanged: (Boolean) -> Unit = {},

    enableRadioMode: Boolean = false,
    isSelected: Boolean = false,
    onRadioSelected: () -> Unit = {},

    enableCheckboxMode: Boolean = false,
    isCheckboxChecked: Boolean = false,
    onCheckboxChanged: (Boolean) -> Unit = {},

    badge: (@Composable RowScope.() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,

    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val resolvedContainerColor: Color = when {
        enableRadioMode    && isSelected        -> MaterialTheme.colorScheme.secondaryContainer
        enableCheckboxMode && isCheckboxChecked -> MaterialTheme.colorScheme.secondaryContainer
        else                                    -> containerColor
    }
    val resolvedContentColor: Color = when {
        contentColor != Color.Unspecified -> contentColor
        resolvedContainerColor != Color.Unspecified ->
            contentColorFor(resolvedContainerColor)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val normalShape  : Shape = resolvedSettingsShape(shape)
    val pressShape   : Shape = resolvedSettingsPressedShape(pressedShape)

    val animatedShape: Shape = shapeByInteraction(
        shape             = normalShape,
        pressedShape      = pressShape,
        interactionSource = interactionSource,
        enabled           = enabled
    )

    val cardOnClick: (() -> Unit)? = when {
        enableSwitchMode   -> { { onSwitchChanged(!isChecked) } }
        enableRadioMode    -> { { onRadioSelected() } }
        enableCheckboxMode -> { { onCheckboxChanged(!isCheckboxChecked) } }
        else               -> onClick
    }

    Card(
        shape = RectangleShape,
        modifier = modifier
            .fillMaxWidth()
            .container(
                shape               = animatedShape,
                resultPadding       = 0.dp,
                color               = resolvedContainerColor,
                autoShadowElevation = autoShadowElevation
            )
            .alpha(
                animateFloatAsState(
                    targetValue = if (enabled) 1f else 0.5f,
                    label       = "lincard_alpha"
                ).value
            ),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor   = resolvedContentColor
        )
    ) {
        val clickModifier = if (cardOnClick != null && enabled) {
            Modifier.clickable(
                interactionSource = interactionSource,
                indication        = LocalIndication.current,
                onClick           = cardOnClick
            )
        } else Modifier

        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .then(clickModifier)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon?.let { imageVector ->
                if (enableIconShape) {
                    DynamicIconShapeContainer {
                        AnimatedContent(
                            targetState    = imageVector,
                            transitionSpec = IconStartTransition,
                            label          = "icon_anim"
                        ) { currentIcon ->
                            Icon(
                                imageVector        = currentIcon,
                                contentDescription = null,
                                modifier           = Modifier.size(24.dp),
                                tint = iconTint
                                    .takeIf { it != Color.Unspecified }
                                    ?: resolvedContentColor
                            )
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState    = imageVector,
                        transitionSpec = IconStartTransition,
                        label          = "icon_anim_raw"
                    ) { currentIcon ->
                        Icon(
                            imageVector        = currentIcon,
                            contentDescription = null,
                            modifier           = Modifier.size(24.dp),
                            tint = iconTint
                                .takeIf { it != Color.Unspecified }
                                ?: resolvedContentColor
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp)
            ) {
                Row {
                    AnimatedContent(
                        targetState    = title,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier       = Modifier.weight(1f, fill = badge == null),
                        label          = "title_anim"
                    ) { currentTitle ->
                        Text(
                            text  = currentTitle,
                            style = AppTypography.preferenceTitle
                        )
                    }
                    badge?.invoke(this)
                }

                AnimatedContent(
                    targetState    = description,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label          = "desc_anim"
                ) { currentDesc ->
                    currentDesc?.let {
                        Column {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text  = it,
                                style = AppTypography.preferenceDescription,
                                color = LocalContentColor.current.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            when {
                enableSwitchMode   -> EnhancedSwitch(
                    checked         = isChecked,
                    onCheckedChange = onSwitchChanged
                )
                enableRadioMode    -> RadioButton(
                    selected = isSelected,
                    onClick  = onRadioSelected
                )
                enableCheckboxMode -> Checkbox(
                    checked         = isCheckboxChecked,
                    onCheckedChange = onCheckboxChanged
                )
                else               -> trailingContent?.invoke()
            }
        }
    }
}

@Composable
fun RadioLinCard(
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    isSelected: Boolean,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    pressedShape: Shape? = null
) {
    LinCard(
        modifier        = modifier,
        title           = title,
        description     = description,
        icon            = icon,
        shape           = shape,
        pressedShape    = pressedShape,
        enableRadioMode = true,
        isSelected      = isSelected,
        onRadioSelected = onSelected
    )
}

@Composable
fun CheckboxLinCard(
    title: String,
    description: String? = null,
    icon: ImageVector? = null,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    pressedShape: Shape? = null
) {
    LinCard(
        modifier           = modifier,
        title              = title,
        description        = description,
        icon               = icon,
        shape              = shape,
        pressedShape       = pressedShape,
        enableCheckboxMode = true,
        isCheckboxChecked  = isChecked,
        onCheckboxChanged  = onCheckedChange
    )
}