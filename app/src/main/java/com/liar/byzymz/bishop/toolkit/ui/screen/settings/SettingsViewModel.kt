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

package com.liar.byzymz.bishop.tookit.ui.screen.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Contributor(
    val avatarUrl: String,
    val name: String,
    val link: String
)

data class SettingsUiState(
    val showLinkDialog: Boolean = false,
    val currentLink: String = "",
    val displayLink: String = ""
)

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    val contributors = listOf(
        Contributor(
            avatarUrl = "https://avatars.githubusercontent.com/u/163117507?v=4",
            name      = "BYZYMZ",
            link      = "https://github.com/1wc10086"
        ),
        Contributor(
            avatarUrl = "https://avatars.githubusercontent.com/u/21205962?v=4",
            name      = "crskycode",
            link      = "https://github.com/crskycode"
        )
    )

    val githubLink   = "https://github.com/1wc10086/Liar-Bishop-toolkit"
    val licenseLink  = "https://github.com/1wc10086/Liar-Bishop-toolkit/blob/main/LICENSE"

    fun requestOpenLink(link: String, display: String) {
        _uiState.update {
            it.copy(
                showLinkDialog = true,
                currentLink    = link,
                displayLink    = display
            )
        }
    }

    fun dismissLinkDialog() {
        _uiState.update { it.copy(showLinkDialog = false) }
    }
}
