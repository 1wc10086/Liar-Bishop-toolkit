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

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.liar.byzymz.bishop.tookit.ui.screen.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.liar.byzymz.bishop.tookit.BuildConfig
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.*
import com.liar.byzymz.bishop.tookit.ui.component.dialogs.ExternalLinkDialog
import com.liar.byzymz.bishop.tookit.ui.component.text.SettingsCategoryTitle

@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    vm: SettingsViewModel = viewModel() 
) {
    val context = LocalContext.current
    val uiState by vm.uiState.collectAsStateWithLifecycle() 

    fun openLink(link: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
        } catch (e: Exception) { 
            e.printStackTrace() 
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "icon_anim")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue  = 360f,
        animationSpec = infiniteRepeatable(
            animation  = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    val iconScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue  = 1.08f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    LazyColumn(
        modifier       = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Spacer(
                        modifier = Modifier
                            .requiredSize(120.dp)
                            .graphicsLayer { rotationZ = angle }
                            .scale(iconScale)
                            .clip(MaterialShapes.Cookie9Sided.toShape())
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                    AsyncImage(
                        model              = R.drawable.ic_launcher,
                        contentDescription = null,
                        modifier           = Modifier.size(60.dp)
                    )
                }

                Text(
                    text       = stringResource(R.string.app_name),
                    style      = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    fontStyle  = FontStyle.Italic,
                    color      = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text  = BuildConfig.VERSION_NAME,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    val licenseDisplayName = stringResource(R.string.chip_title_license)
                    AppHandlesChip(
                        icon           = Icons.Outlined.Code,
                        title          = stringResource(R.string.github),
                        description    = stringResource(R.string.chip_desc_repository),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor   = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick        = { vm.requestOpenLink(vm.githubLink, "GitHub") } 
                    )
                    AppHandlesChip(
                        icon           = Icons.Outlined.Gavel,
                        title          = licenseDisplayName,
                        description    = stringResource(R.string.chip_desc_license),
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor   = MaterialTheme.colorScheme.onErrorContainer,
                        onClick        = { vm.requestOpenLink(vm.licenseLink, licenseDisplayName) } 
                    )
                }
            }
        }

        item { SettingsCategoryTitle(text = stringResource(R.string.contributors)) }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color    = MaterialTheme.colorScheme.surface
            ) {
                SettingsGroup {
                    item {
                        val contributor = vm.contributors[0] 
                        SettingsInfoEntry(
                            title       = stringResource(R.string.contributor_byzymz_name),
                            description = stringResource(R.string.contributor_byzymz_desc),
                            avatarUrl   = contributor.avatarUrl,
                            onClick     = {
                                vm.requestOpenLink(contributor.link, contributor.name)
                            }
                        )
                    }
                }
            }
        }

        item { SettingsCategoryTitle(text = stringResource(R.string.acknowledgements)) }
        
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color    = MaterialTheme.colorScheme.surface
            ) {
                SettingsGroup {
                    item {
                        val contributor = vm.contributors[1] 
                        SettingsInfoEntry(
                            title       = stringResource(R.string.developer_test_a_name),
                            description = stringResource(R.string.developer_test_a_desc),
                            avatarUrl   = contributor.avatarUrl,
                            onClick     = {
                                vm.requestOpenLink(contributor.link, contributor.name)
                            }
                        )
                    }
                }
            }
        }

        item { SettingsCategoryTitle(text = stringResource(R.string.more)) }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color    = MaterialTheme.colorScheme.surface
            ) {
                SettingsGroup {
                    item {
                        SettingsClickEntry(
                            icon        = Icons.Outlined.AdminPanelSettings,
                            title       = stringResource(R.string.permission_required),
                            description = stringResource(R.string.permission_required_desc),
                            onClick     = {
                                try {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        )
                                    )
                                } catch (e: Exception) {
                                    try {
                                        context.startActivity(
                                            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                        )
                                    } catch (ex: Exception) { ex.printStackTrace() }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    ExternalLinkDialog(
        visible   = uiState.showLinkDialog,
        link      = uiState.displayLink,
        onDismiss = { vm.dismissLinkDialog() },
        onConfirm = {
            openLink(uiState.currentLink)
            vm.dismissLinkDialog()
        }
    )
}

@Composable
private fun AppHandlesChip(
    modifier       : Modifier    = Modifier,
    icon           : ImageVector,
    title          : String,
    description    : String,
    containerColor : Color       = MaterialTheme.colorScheme.primaryContainer,
    contentColor   : Color       = MaterialTheme.colorScheme.onPrimaryContainer,
    onClick        : () -> Unit  = {}
) {
    FilledTonalButton(
        modifier = modifier,
        shapes   = ButtonDefaults.shapes(),
        colors   = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor   = contentColor
        ),
        onClick  = onClick
    ) {
        Icon(
            imageVector        = icon,
            contentDescription = null,
            tint               = contentColor,
            modifier           = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text       = title,
                style      = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color      = contentColor
            )
            Text(
                text  = description,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.80f)
            )
        }
    }
}
