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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = WindowInsets.statusBars,
    colors: TopAppBarColors = LinTopAppBarDefaults.colors(),
    scrollBehavior: TopAppBarScrollBehavior? = null,
    type: LinTopAppBarType = LinTopAppBarType.Normal,
    shadowElevation: androidx.compose.ui.unit.Dp = 4.dp,
    isDropdown: Boolean = false,
    dropdownItems: List<String> = emptyList(),
    onDropdownItemClick: (Int) -> Unit = {}
) {
    val dropDownTitle: @Composable () -> Unit = {
        if (isDropdown) {
            var expanded by remember { mutableStateOf(false) }
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expanded = true }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    title()
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Expand menu",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    dropdownItems.forEachIndexed { index, item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                onDropdownItemClick(index)
                                expanded = false
                            }
                        )
                    }
                }
            }
        } else {
            title()
        }
    }
    
    when (type) {
        LinTopAppBarType.Center -> {
            CenterAlignedTopAppBar(
                title = dropDownTitle,
                modifier = modifier.shadow(elevation = shadowElevation, shape = RoundedCornerShape(0.dp)),
                navigationIcon = navigationIcon, actions = actions, windowInsets = windowInsets, colors = colors, scrollBehavior = scrollBehavior
            )
        }
        LinTopAppBarType.Normal -> {
            TopAppBar(
                title = dropDownTitle,
                modifier = modifier.shadow(elevation = shadowElevation, shape = RoundedCornerShape(0.dp)),
                navigationIcon = navigationIcon, actions = actions, windowInsets = windowInsets, colors = colors, scrollBehavior = scrollBehavior
            )
        }
        LinTopAppBarType.Medium -> {
            MediumTopAppBar(
                title = dropDownTitle,
                modifier = modifier.shadow(elevation = shadowElevation, shape = RoundedCornerShape(0.dp)),
                navigationIcon = navigationIcon, actions = actions, windowInsets = windowInsets, colors = colors, scrollBehavior = scrollBehavior
            )
        }
        LinTopAppBarType.Large -> {
            LargeTopAppBar(
                title = dropDownTitle,
                modifier = modifier.shadow(elevation = shadowElevation, shape = RoundedCornerShape(0.dp)),
                navigationIcon = navigationIcon, actions = actions, windowInsets = windowInsets, colors = colors, scrollBehavior = scrollBehavior
            )
        }
    }
}

enum class LinTopAppBarType {
    Center, Normal, Medium, Large
}

object LinTopAppBarDefaults {

    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
        scrolledContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
        navigationIconContentColor: Color = MaterialTheme.colorScheme.onSurface,
        titleContentColor: Color = MaterialTheme.colorScheme.onSurface,
        actionIconContentColor: Color = MaterialTheme.colorScheme.onSurface,
    ): TopAppBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = containerColor,
        scrolledContainerColor = scrolledContainerColor,
        navigationIconContentColor = navigationIconContentColor,
        titleContentColor = titleContentColor,
        actionIconContentColor = actionIconContentColor
    )
}
