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

package com.liar.byzymz.bishop.tookit.ui.component.toast

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.liar.byzymz.bishop.tookit.ui.theme.harmonizeWithPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@Composable
fun ToastHost(
    hostState: ToastHostState,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.BottomCenter
) {
    val currentToastData = hostState.currentToastData
    
    LaunchedEffect(currentToastData) {
        if (currentToastData != null) {
            delay(timeMillis = currentToastData.duration.time)
            currentToastData.dismiss()
        }
    }
    
    AnimatedContent(
        modifier = Modifier.zIndex(100f),
        targetState = currentToastData,
        transitionSpec = {
            fadeIn(tween(300)) + scaleIn(
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                transformOrigin = TransformOrigin(0.5f, 1f)
            ) + slideInVertically(
                spring(stiffness = Spring.StiffnessHigh)
            ) { it / 2 } togetherWith 
            fadeOut(tween(250)) + slideOutVertically(
                tween(500)
            ) { it / 2 } + scaleOut(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                transformOrigin = TransformOrigin(0.5f, 1f)
            )
        },
        label = "ToastAnimation"
    ) { toastData ->
        Box(modifier = modifier) {
            Box(modifier = Modifier.align(alignment)) {
                toastData?.let { Toast(it) }
            }
        }
    }
}

@Composable
private fun Toast(toastData: ToastData) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.inverseSurface.harmonizeWithPrimary(),
            contentColor = MaterialTheme.colorScheme.inverseOnSurface.harmonizeWithPrimary()
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .widthIn(max = screenWidth * 0.7f)
            .padding(
                bottom = 80.dp,
                start = 12.dp,
                end = 12.dp
            )
            .alpha(0.95f),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            toastData.icon?.let {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = toastData.message,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(end = if (toastData.icon != null) 5.dp else 0.dp)
            )
        }
    }
}

class ToastHostState {
    private val mutex = Mutex()
    
    var currentToastData by mutableStateOf<ToastData?>(null)
        private set
    
    suspend fun showToast(
        message: String,
        icon: ImageVector? = null,
        duration: ToastDuration = ToastDuration.SHORT
    ) {
        mutex.withLock {
            try {
                suspendCancellableCoroutine<Unit> { continuation ->
                    currentToastData = ToastData(
                        message = message,
                        icon = icon,
                        duration = duration,
                        dismiss = {
                            if (continuation.isActive) {
                                continuation.resume(Unit)
                            }
                        }
                    )
                }
            } finally {
                currentToastData = null
            }
        }
    }
}

data class ToastData(
    val message: String,
    val icon: ImageVector?,
    val duration: ToastDuration,
    val dismiss: () -> Unit
)

enum class ToastDuration(val time: Long) {
    SHORT(3500L),
    LONG(6500L)
}

@Composable
fun rememberToastHostState(): ToastHostState {
    return remember { ToastHostState() }
}