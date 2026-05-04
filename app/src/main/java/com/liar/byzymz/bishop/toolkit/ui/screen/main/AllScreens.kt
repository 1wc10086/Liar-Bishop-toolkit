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

package com.liar.byzymz.bishop.tookit.ui.screen.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.twotone.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.liar.byzymz.bishop.tookit.ui.screen.repo.ToolCategory
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.LinTopAppBarType
import com.liar.byzymz.bishop.tookit.ui.component.icons.*
import com.liar.byzymz.bishop.tookit.ui.component.cards.*
import com.liar.byzymz.bishop.tookit.ui.screen.repo.RepoScreen as RepoScreenContent
import com.liar.byzymz.bishop.tookit.ui.screen.settings.SettingsScreen as SettingsScreenContent
import com.liar.byzymz.bishop.tookit.ui.screen.create.shell.ShellfilesScreen as ShellfilesScreenContent

class RepoScreen : BottomBarBaseScreen() {
    override val titleRes: Int = R.string.app_name
    override val topBarType: LinTopAppBarType = LinTopAppBarType.Medium
    
    private var selectedCategory by mutableStateOf(ToolCategory.BISHOPTOOLKIT)

    override val isDropdownTitle: Boolean = true
    override val dropdownItemResList: List<Int> = listOf(
        R.string.category_bishoptool
    )
    
    override fun getDynamicTitleRes(): Int = when (selectedCategory) {
    ToolCategory.BISHOPTOOLKIT -> R.string.category_bishoptool
    else -> R.string.app_name  // fallback
}
    
    override fun onDropdownItemClick(index: Int) {
        selectedCategory = ToolCategory.entries[index] 
    }
    
    @Composable
    override fun ScreenContent(navController: NavController) {
        RepoScreenContent(
            navController = navController,
            selectedCategory = selectedCategory
        )
    }
}

class SettingsScreen : BottomBarBaseScreen() {
    override val titleRes: Int = R.string.settings
    
    @Composable
    override fun ScreenContent(navController: NavController) {
        SettingsScreenContent(onClose = {})
    }
}

class ShellfilesScreen : FeatureBaseScreen() {
    override val titleRes: Int = R.string.shellfiles
    override val topBarType: LinTopAppBarType = LinTopAppBarType.Normal
    
    @Composable
    override fun ScreenContent(navController: NavController) {
        ShellfilesScreenContent()
    }
}

object Screens {
    val Repo by lazy { RepoScreen() }
    val Settings by lazy { SettingsScreen() }
    val Shellfiles by lazy { ShellfilesScreen() }
}