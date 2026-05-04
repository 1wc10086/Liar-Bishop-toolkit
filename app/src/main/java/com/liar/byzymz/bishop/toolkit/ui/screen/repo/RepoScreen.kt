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

package com.liar.byzymz.bishop.tookit.ui.screen.repo

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.liar.byzymz.bishop.tookit.ui.component.cards.LinCard
import com.liar.byzymz.bishop.tookit.ui.screen.main.Routes
import com.liar.byzymz.bishop.tookit.ui.screen.main.navigateToFeature

enum class ToolCategory {
    BISHOPTOOLKIT,
    OTHER
}

@Composable
fun RepoScreen(
    navController: NavController,
    selectedCategory: ToolCategory
) {
    AnimatedContent(
        targetState = selectedCategory,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        modifier = Modifier.fillMaxSize(),
        label = "CategoryTransition"
    ) { category ->
        ToolList(
            navController = navController,
            selectedCategory = category
        )
    }
}

@Composable
private fun ToolList(
    navController: NavController,
    selectedCategory: ToolCategory
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (selectedCategory == ToolCategory.BISHOPTOOLKIT) {
            item(key = "shell") {
                LinCard(
                    modifier = Modifier.animateItem(),
                    title = "Shell",
                    description = "Use the Shell to process files",
                    icon = Icons.Outlined.Terminal,
                    onClick = {
                        navController.navigateToFeature(Routes.Shellfiles)
                    }
                )
            }
        }
    }
}