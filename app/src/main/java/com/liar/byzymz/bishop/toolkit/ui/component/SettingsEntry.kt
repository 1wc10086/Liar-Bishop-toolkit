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

package com.liar.byzymz.bishop.tookit.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.liar.byzymz.bishop.tookit.ui.component.other.DynamicIconShapeContainer
import com.liar.byzymz.bishop.tookit.ui.component.switch.*
import com.liar.byzymz.bishop.tookit.ui.component.text.AnimatedTextLine
import com.liar.byzymz.bishop.tookit.ui.theme.*

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BaseSettingsEntry(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    title: String,
    description: String? = null,
    option: String? = null,
    disabled: Boolean = false,
    onClick: (() -> Unit)? = null,
    iconTint: Color = Color.Unspecified,
    shapes: ListItemShapes = settingsEntryShapes,
    trailingContent: @Composable () -> Unit
) {
    SegmentedListItem(
        onClick = { onClick?.invoke() },
        shapes = shapes,
        enabled = !disabled,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start  = 18.dp,
            end    = 14.dp,
            top    = 16.dp,
            bottom = 16.dp,
        ),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        ),
        leadingContent = icon?.let { imageVector ->
            {
                DynamicIconShapeContainer {
                    Icon(
                        imageVector        = imageVector,
                        contentDescription = null,
                        modifier           = Modifier.size(24.dp),
                        tint               = iconTint.takeIf { it != Color.Unspecified }
                                             ?: MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        content = {
            Column(
                modifier            = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text  = title,
                    color = if (disabled)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    else
                        MaterialTheme.colorScheme.onSurface,
                    style = AppTypography.labelLarge
                )

                description?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedTextLine(
                        text     = it,
                        color    = if (disabled)
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        style    = AppTypography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                option?.let {
                    Spacer(modifier = Modifier.height(4.dp))
                    AnimatedTextLine(
                        text     = it,
                        color    = if (disabled)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        else
                            MaterialTheme.colorScheme.primary,
                        style    = AppTypography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        supportingContent = null,
        trailingContent = { trailingContent() },
    )
}

@Composable
fun SettingsSwitchEntry(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    disabled: Boolean = false
) {
    BaseSettingsEntry(
        modifier    = modifier,
        icon        = icon,
        title       = title,
        description = description,
        disabled    = disabled,
        onClick     = if (!disabled) { { onCheckedChange(!checked) } } else null,
        trailingContent = {
            EnhancedSwitch(
                checked         = checked,
                enabled         = !disabled,
                onCheckedChange = if (disabled) null else onCheckedChange
            )
        }
    )
}

@Composable
fun SettingsMenuEntry(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    title: String,
    description: String? = null,
    options: List<MenuOption>,
    selectedOptionKey: String,
    onOptionChange: (String) -> Unit,
    disabled: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedOption = options.find { it.key == selectedOptionKey } ?: options.first()

    Box {
        BaseSettingsEntry(
            modifier    = modifier,
            icon        = icon,
            title       = title,
            description = description,
            option      = selectedOption.name,
            disabled    = disabled,
            onClick     = if (!disabled) { { expanded = !expanded } } else null,
            trailingContent = { }
        )

        DropdownMenu(
            expanded          = expanded && !disabled,
            onDismissRequest  = { expanded = false },
            offset            = DpOffset(x = 54.dp, y = 0.dp)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text  = option.name,
                            style = AppTypography.bodyLarge
                        )
                    },
                    onClick = {
                        onOptionChange(option.key)
                        expanded = false
                    },
                    modifier = if (option.key == selectedOptionKey)
                        Modifier.background(MaterialTheme.colorScheme.secondaryContainer)
                    else
                        Modifier,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsClickEntry(
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    title: String,
    description: String? = null,
    option: String? = null,
    onClick: () -> Unit
) {
    BaseSettingsEntry(
        modifier    = modifier,
        icon        = icon,
        title       = title,
        description = description,
        option      = option,
        onClick     = onClick,
        trailingContent = { }
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsInfoEntry(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    avatarUrl: String? = null,
    onClick: (() -> Unit)? = null
) {
    SegmentedListItem(
        onClick  = { onClick?.invoke() },
        shapes   = settingsEntryShapes,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start  = 18.dp,
            end    = 14.dp,
            top    = 12.dp,
            bottom = 12.dp,
        ),
        colors = ListItemDefaults.segmentedColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
        ),
        leadingContent = avatarUrl?.let { url ->
            {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(url)
                        .build(),
                    contentDescription = description,
                    contentScale       = ContentScale.Crop,
                    modifier           = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            CircleShape
                        )
                )
            }
        },
        content = {
            Column(
                modifier            = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text  = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = AppTypography.labelLarge
                )

                Spacer(modifier = Modifier.height(4.dp))

                AnimatedTextLine(
                    text     = description,
                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                    style    = AppTypography.bodyMedium,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        supportingContent = null,
    )
}

data class MenuOption(val key: String, val name: String)