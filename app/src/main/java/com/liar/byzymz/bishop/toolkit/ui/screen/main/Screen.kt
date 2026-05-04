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

import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.*
import com.liar.byzymz.bishop.tookit.ui.component.cards.*
import com.liar.byzymz.bishop.tookit.ui.component.dialogs.*
import kotlinx.coroutines.launch

interface Screen {
    @Composable
    fun Content(navController: NavController, hasBottomBar: Boolean)
}

interface BottomBarScreen : Screen
interface FeatureScreen : Screen

abstract class BaseScreen : Screen {
    abstract val titleRes: Int
    open val showBackButton: Boolean = false
    open val topBarType: LinTopAppBarType = LinTopAppBarType.Normal
    open val hasDrawer: Boolean = false
    
    @get:DrawableRes
    open val titleBarIconRes: Int? = null
    open val showTitleBarIcon: Boolean = false
    
    open val isDropdownTitle: Boolean = false
    open val dropdownItemResList: List<Int> = emptyList()
    open fun onDropdownItemClick(index: Int) {}
    open fun getDynamicTitleRes(): Int = titleRes
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    open fun getScrollBehavior(): TopAppBarScrollBehavior = 
        TopAppBarDefaults.pinnedScrollBehavior()
    
    @Composable
    open fun TopBarActions(): @Composable RowScope.() -> Unit = {}
    
    @Composable
    abstract fun ScreenContent(navController: NavController)
    
    @Composable
    open fun DrawerContent(navController: NavController, onCloseDrawer: () -> Unit) {}
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navController: NavController, hasBottomBar: Boolean) {
        val scrollBehavior = getScrollBehavior()
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        
        if (hasDrawer) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        DrawerContent(navController) {
                            scope.launch { drawerState.close() }
                        }
                    }
                }
            ) {
                ScaffoldContent(
                    navController = navController,
                    scrollBehavior = scrollBehavior,
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            }
        } else {
            ScaffoldContent(
                navController = navController,
                scrollBehavior = scrollBehavior,
                onMenuClick = null
            )
        }
    }
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun ScaffoldContent(
        navController: NavController,
        scrollBehavior: TopAppBarScrollBehavior,
        onMenuClick: (() -> Unit)?
    ) {
        val currentTitleRes = getDynamicTitleRes()
        val dropdownItems = dropdownItemResList.map { stringResource(id = it) }
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                LinTopAppBar(
                    title = { 
                        if (showTitleBarIcon && titleBarIconRes != null && !hasDrawer) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Image(painter = painterResource(id = titleBarIconRes!!), contentDescription = null, modifier = Modifier.size(32.dp).clip(CircleShape))
                                Text(text = stringResource(currentTitleRes)) // ★ 用动态标题
                            }
                        } else {
                            Text(text = stringResource(currentTitleRes)) // ★ 用动态标题
                        }
                    },
                    // ★ 3. 传参给我们刚才改过的 LinTopAppBar
                    isDropdown = isDropdownTitle,
                    dropdownItems = dropdownItems,
                    onDropdownItemClick = { onDropdownItemClick(it) },
                    
                    navigationIcon = if (showBackButton) {
                        { BackButton { navController.navigateBack() } }
                    } else if (hasDrawer && onMenuClick != null) {
                        {
                            IconButton(onClick = onMenuClick) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "dc"
                                )
                            }
                        }
                    } else {
                        {}
                    },
                    actions = TopBarActions(),
                    scrollBehavior = scrollBehavior,
                    type = topBarType,
                    colors = LinTopAppBarDefaults.colors(),
                    windowInsets = WindowInsets.statusBars
                )
            },
            contentWindowInsets = WindowInsets.ime
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                ScreenContent(navController)
            }
        }
    }
}

abstract class DynamicTitleScreen(
    private val initialTitleRes: Int,
    private val processingTitleRes: Int
) : BaseScreen(), FeatureScreen {
    
    final override val titleRes: Int get() = initialTitleRes
    override val showBackButton: Boolean = true
    override val topBarType: LinTopAppBarType = LinTopAppBarType.Large
    
    protected fun getInitialTitleRes() = initialTitleRes
    protected fun getProcessingTitleRes() = processingTitleRes
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun getScrollBehavior(): TopAppBarScrollBehavior = 
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    
    @Composable
    abstract fun ScreenContent(navController: NavController, onTitleStateChange: (Boolean) -> Unit)
    
    @Composable
    final override fun ScreenContent(navController: NavController) {
        ScreenContent(navController) { }
    }
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content(navController: NavController, hasBottomBar: Boolean) {
        val scrollBehavior = getScrollBehavior()
        var isProcessing by remember { mutableStateOf(false) }
        val currentTitleRes = if (isProcessing) processingTitleRes else initialTitleRes
        
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                LinTopAppBar(
                    title = { Text(text = stringResource(currentTitleRes)) },
                    navigationIcon = { BackButton { navController.navigateBack() } },
                    actions = TopBarActions(),
                    scrollBehavior = scrollBehavior,
                    type = topBarType,
                    colors = LinTopAppBarDefaults.colors(),
                    windowInsets = WindowInsets.statusBars
                )
            },
            contentWindowInsets = WindowInsets.ime
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                ScreenContent(navController) { newProcessingState ->
                    isProcessing = newProcessingState
                }
            }
        }
    }
}

abstract class BottomBarBaseScreen : BaseScreen(), BottomBarScreen

abstract class FeatureBaseScreen : BaseScreen(), FeatureScreen {
    override val showBackButton: Boolean = true
    override val topBarType: LinTopAppBarType = LinTopAppBarType.Large
    
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun getScrollBehavior(): TopAppBarScrollBehavior = 
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back)
        )
    }
}