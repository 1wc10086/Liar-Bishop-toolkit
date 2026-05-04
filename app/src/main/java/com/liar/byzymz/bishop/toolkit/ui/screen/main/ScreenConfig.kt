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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.outlined.*
import androidx.navigation.NavController
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.icons.*

object Routes {
    // 底部导航栏路由
    //const val Home = "home"
    const val Repo = "repo"
    const val Settings = "settings"
    
    // 功能界面路由
    const val Empty = "empty"  // 空路由，用于初始状态
    
    //
    const val Shellfiles = "shellfiles"
}

data class NavigatorItem(
    val route: String,
    val title: Int,
    val tooltip: Int,
    val selectedIcon: Any,
    val unselectedIcon: Any
)

object NavigationConfig {
    val bottomNavItems = listOf(
        /*NavigatorItem(
            route = Routes.Home,
            title = R.string.home,
            tooltip = R.string.home,
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),*/
        NavigatorItem(
            route = Routes.Repo,
            title = R.string.explore,
            tooltip = R.string.explore,
            selectedIcon = Icons.Rounded.ServiceToolbox,
            unselectedIcon = Icons.Outlined.ServiceToolbox
        ),
        NavigatorItem(
            route = Routes.Settings,
            title = R.string.settings,
            tooltip = R.string.settings,
            selectedIcon = Icons.Filled.Settings,
            unselectedIcon = Icons.Outlined.Settings
        )
    )
}

fun NavController.navigateToFeature(route: String) {
    if (currentBackStackEntry?.destination?.route == route) {
        return
    }
    
    this.navigate(route) {
        launchSingleTop = true
        popUpTo(Routes.Empty) {
            inclusive = false
        }
    }
}

fun NavController.navigateBack() {
    this.navigateUp()
}

fun NavController.isInFeatureScreen(): Boolean {
    val currentRoute = currentBackStackEntry?.destination?.route
    return currentRoute != null && currentRoute != Routes.Empty && currentRoute in getFeatureRoutes()
}

object ScreenRouter {
    fun getRouteByScreenName(screenName: String): String? = when (screenName.lowercase()) {
        //"home" -> Routes.Home
        "repo", "repo" -> Routes.Repo
        "settings" -> Routes.Settings
        
        "shellfiles", "shellfiles" -> Routes.Shellfiles
        else -> null
    }
    
    fun generateDeepLink(route: String): String {
        return "kuraystools://screen/$route"
    }
    
    fun getAllRoutes(): List<String> = listOf(
        //Routes.Home,
        Routes.Repo,
        Routes.Settings,
        Routes.Shellfiles
    )
    
    fun getBottomNavRoutes(): List<String> = listOf(
        //Routes.Home,
        Routes.Repo,
        Routes.Settings
    )
}

private fun getFeatureRoutes(): List<String> = listOf(
    Routes.Shellfiles
)