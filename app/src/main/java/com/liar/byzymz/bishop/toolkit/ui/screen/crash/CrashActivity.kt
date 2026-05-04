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

@file:Suppress("AnimateAsStateLabel")

package com.liar.byzymz.bishop.tookit.ui.screen.crash

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.rounded.MobileScreenShare
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liar.byzymz.bishop.tookit.MainActivity
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.buttons.AppExtendedFab
import com.liar.byzymz.bishop.tookit.ui.component.buttons.AppFab
import com.liar.byzymz.bishop.tookit.ui.component.other.ShapeDefaults
import com.liar.byzymz.bishop.tookit.ui.component.other.container
import com.liar.byzymz.bishop.tookit.ui.component.toast.ToastHost
import com.liar.byzymz.bishop.tookit.ui.component.toast.rememberToastHostState
import com.liar.byzymz.bishop.tookit.ui.component.icons.Github
import com.liar.byzymz.bishop.tookit.ui.theme.*
import com.liar.byzymz.bishop.tookit.util.CrashHandler
import com.liar.byzymz.bishop.tookit.util.CrashInfo

class CrashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val crashInfo = CrashHandler.parseCrashInfo(
            intent.getStringExtra(CrashHandler.EXCEPTION_EXTRA) ?: "Unknown error"
        )

        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CrashViewModel(crashInfo) as T
        }

        setContent {
            ThemeManager {
                val vm: CrashViewModel = viewModel(factory = viewModelFactory)
                CrashScreen(
                    vm           = vm,
                    onRestartApp = {
                        startActivity(
                            Intent(this, MainActivity::class.java)
                                .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                                )
                        )
                        finish()
                    },
                    onCloseApp = { finish() }
                )
            }
        }
    }
}

@Composable
private fun CrashScreen(
    vm: CrashViewModel,
    onRestartApp: () -> Unit,
    onCloseApp: () -> Unit
) {
    val context        = LocalContext.current
    val toastHostState = rememberToastHostState()

    LaunchedEffect(vm) {
        vm.toastEvent.collect { event ->
            when (event) {
                is CrashViewModel.ToastEvent.Show -> {
                    val icon = when (event.iconToken) {
                        "copy"  -> Icons.Rounded.ContentCopy
                        else    -> Icons.Rounded.ErrorOutline
                    }
                    toastHostState.showToast(
                        message = context.getString(event.messageRes),
                        icon    = icon
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 96.dp)
                .navigationBarsPadding()
                .displayCutoutPadding(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CrashAttentionCard()
            Spacer(modifier = Modifier.height(24.dp))
            CrashActionButtons(
                onSendLog     = { vm.sendLog(context) },
                onContactMe   = { vm.contactMe(context) },
                onReportIssue = { vm.reportIssue(context) }
            )
            Spacer(modifier = Modifier.height(24.dp))
            CrashInfoCard(crashInfo = vm.crashInfo)
        }

        CrashBottomButtons(
            modifier     = Modifier.align(Alignment.BottomCenter),
            onCopy       = { vm.copyCrashInfo(context) },
            onRestartApp = onRestartApp
        )

        ToastHost(
            hostState = toastHostState,
            modifier  = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun CrashAttentionCard() {
    val contentColor = takeColorFromScheme { isNightMode ->
        if (isNightMode) onError.blend(onSurface, 0.75f)
        else             error.blend(onSurface, 0.6f)
    }

    Spacer(modifier = Modifier.height(16.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .container(
                shape         = ShapeDefaults.large,
                resultPadding = 16.dp
            ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector        = Icons.Rounded.BrokenImage,
            contentDescription = null,
            modifier           = Modifier
                .size(80.dp)
                .statusBarsPadding(),
            tint               = contentColor
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text       = stringResource(R.string.crash_title),
            fontWeight = FontWeight.Bold,
            textAlign  = TextAlign.Center,
            fontSize   = 22.sp,
            lineHeight = 26.sp,
            color      = contentColor
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text       = stringResource(R.string.crash_subtitle),
            textAlign  = TextAlign.Center,
            fontSize   = 16.sp,
            lineHeight = 20.sp,
            color      = contentColor
        )
    }
}

@Composable
private fun CrashActionButtons(
    onSendLog: () -> Unit,
    onContactMe: () -> Unit,
    onReportIssue: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionButton(
                modifier       = Modifier.weight(1f),
                onClick        = onContactMe,
                containerColor = Blue,
                contentColor   = White,
                icon           = { Icon(Icons.Rounded.Chat, contentDescription = null) },
                label          = stringResource(R.string.crash_btn_contact_me)
            )
            ActionButton(
                modifier       = Modifier.weight(1f),
                onClick        = onReportIssue,
                containerColor = Black,
                contentColor   = White,
                icon           = { Icon(Icons.Rounded.Github, contentDescription = null) },
                label          = stringResource(R.string.crash_btn_report_issue)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        ActionButton(
            modifier       = Modifier.fillMaxWidth(),
            onClick        = onSendLog,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor   = MaterialTheme.colorScheme.onPrimary,
            icon           = { Icon(Icons.AutoMirrored.Rounded.MobileScreenShare, contentDescription = null) },
            label          = stringResource(R.string.crash_btn_send_log)
        )
    }
}

@Composable
private fun ActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    icon: @Composable () -> Unit,
    label: String
) {
    ElevatedButton(
        onClick  = onClick,
        modifier = modifier.height(48.dp),
        colors   = ButtonDefaults.elevatedButtonColors(
            containerColor = containerColor,
            contentColor   = contentColor
        )
    ) {
        icon()
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, maxLines = 1)
    }
}

@Composable
private fun CrashInfoCard(crashInfo: CrashInfo) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape    = ShapeDefaults.extraLarge
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector        = Icons.Rounded.BugReport,
                    contentDescription = stringResource(R.string.crash_card_icon_desc),
                )
                Text(
                    text       = crashInfo.exceptionName,
                    fontWeight = FontWeight.Bold,
                    textAlign  = TextAlign.Start,
                    modifier   = Modifier
                        .padding(horizontal = 8.dp)
                        .weight(1f)
                )
                Icon(
                    imageVector        = if (expanded) Icons.Default.ExpandLess
                                        else           Icons.Default.ExpandMore,
                    contentDescription = if (expanded) stringResource(R.string.crash_card_collapse)
                                        else           stringResource(R.string.crash_card_expand)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column {
                    HorizontalDivider()
                    SelectionContainer {
                        Text(
                            text       = crashInfo.stackTrace,
                            fontFamily = FontFamily.Monospace,
                            fontSize   = 12.sp,
                            textAlign  = TextAlign.Start,
                            color      = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier   = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrashBottomButtons(
    modifier: Modifier,
    onCopy: () -> Unit,
    onRestartApp: () -> Unit
) {
    Row(
        modifier              = modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .displayCutoutPadding(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        AppExtendedFab(
            onClick        = onRestartApp,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
            icon           = { Icon(Icons.Rounded.RestartAlt, contentDescription = null) },
            text           = { Text(stringResource(R.string.crash_btn_restart)) }
        )
        AppFab(onClick = onCopy) {
            Icon(
                Icons.Rounded.ContentCopy,
                contentDescription = stringResource(R.string.crash_btn_copy)
            )
        }
    }
}