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

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.zIndex
import androidx.navigation.compose.*
import com.liar.byzymz.bishop.tookit.ui.theme.Transitions

@Composable
fun MainScreen() {
    val featureNavController = rememberNavController()
    val featureNavBackStackEntry by featureNavController.currentBackStackEntryAsState()

    val isInFeatureScreen by remember {
        derivedStateOf {
            featureNavBackStackEntry?.destination?.route.let { route ->
                route != Routes.Empty && route != null
            }
        }
    }

    CompositionLocalProvider(LocalFeatureNavController provides featureNavController) {
        Box(
    modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)
) {
    MainContent()

    if (isInFeatureScreen) {
    BackHandler {
        featureNavController.navigateUp()
    }
}

    FeatureNavigation(featureNavController)
}
    }
}

@Composable
private fun MainContent() {
    var selectedRoute by rememberSaveable { mutableStateOf(Routes.Repo) }
    val featureNavController = LocalFeatureNavController.current

    val configuration = LocalConfiguration.current
    val useNavigationRail = configuration.screenWidthDp >= 600

    fun onNavigate(route: String) {
        if (selectedRoute == route) {
            featureNavController.popBackStack(Routes.Empty, inclusive = false)
        } else {
            selectedRoute = route
        }
    }

    Scaffold(
        bottomBar = {
            if (!useNavigationRail) {
                MainNavigationBar(
                    selectedRoute = selectedRoute,
                    onNavigate = ::onNavigate
                )
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavigationRail) {
                MainNavigationRail(
                    selectedRoute = selectedRoute,
                    onNavigate = ::onNavigate
                )
            }

            TabScreensContainer(
                selectedRoute = selectedRoute,
                featureNavController = featureNavController,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun MainNavigationBar(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        tonalElevation = 5.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationConfig.bottomNavItems.forEach { tab ->
            val isSelected = selectedRoute == tab.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(tab.route) },
                icon = { TabIcon(tab = tab, selected = isSelected) },
                label = { Text(stringResource(id = tab.title)) },
                alwaysShowLabel = false
            )
        }
    }
}

@Composable
private fun MainNavigationRail(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    NavigationRail(modifier = Modifier.fillMaxHeight()) {
        Spacer(modifier = Modifier.height(16.dp))
        NavigationConfig.bottomNavItems.forEach { tab ->
            val isSelected = selectedRoute == tab.route
            NavigationRailItem(
                selected = isSelected,
                onClick = { onNavigate(tab.route) },
                icon = { TabIcon(tab = tab, selected = isSelected) },
                label = { Text(stringResource(id = tab.title)) }
            )
        }
    }
}

@Composable
private fun TabIcon(tab: NavigatorItem, selected: Boolean) {
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    when (icon) {
        is ImageVector -> Icon(
            imageVector = icon,
            contentDescription = stringResource(id = tab.tooltip)
        )
        is Int -> Icon(
            painter = painterResource(id = icon),
            contentDescription = stringResource(id = tab.tooltip)
        )
    }
}

@Composable
private fun TabScreensContainer(
    selectedRoute: String,
    featureNavController: NavHostController,
    modifier: Modifier = Modifier
) {
    val repoContent = remember {
        movableContentOf {
            Screens.Repo.Content(navController = featureNavController, hasBottomBar = true)
        }
    }
    val settingsContent = remember {
        movableContentOf {
            Screens.Settings.Content(navController = featureNavController, hasBottomBar = true)
        }
    }

    Box(modifier = modifier) {
        TabSlot(visible = selectedRoute == Routes.Repo)     { repoContent() }
        TabSlot(visible = selectedRoute == Routes.Settings) { settingsContent() }
    }
}

@Composable
private fun TabSlot(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "tab_fade"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(if (visible) 1f else 0f)
            .graphicsLayer { this.alpha = alpha }
    ) {
        content()
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun FeatureNavigation(navController: NavHostController) {
    key(navController) {
        NavHost(
            navController = navController,
            startDestination = Routes.Empty,
            enterTransition = { Transitions.SlidingTransitionIn },
            exitTransition = { Transitions.SlidingTransitionOut },
            popExitTransition = { Transitions.BackSlidingTransitionOut },
            popEnterTransition = { Transitions.BackSlidingTransitionIn }
        ) {
            composable(route = Routes.Empty) { /* 空路由 */ }

            featureComposable(Routes.Shellfiles)             { Screens.Shellfiles.Content(it, false) }
        }
    }
}

private fun NavGraphBuilder.featureComposable(
    route: String,
    content: @Composable (NavHostController) -> Unit
) {
    composable(route = route) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface)
        ) {
            content(LocalFeatureNavController.current)
        }
    }
}

val LocalFeatureNavController = compositionLocalOf<NavHostController> {
    error("No FeatureNavController provided")
}