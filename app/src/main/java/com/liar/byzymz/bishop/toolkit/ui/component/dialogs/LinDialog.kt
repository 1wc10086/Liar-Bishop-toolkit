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

package com.liar.byzymz.bishop.tookit.ui.component.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.cards.*
import com.liar.byzymz.bishop.tookit.ui.theme.*


@Composable
fun ReusableDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    icon: ImageVector? = null,
    title: String? = null,
    content: @Composable () -> Unit,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null
) {
    if (visible) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            icon = icon?.let {
                { Icon(imageVector = it, contentDescription = null) }
            },
            title = title?.let {
        {
            Text(
                text = it,
                style = AppTypography.titleLarge
            )
        }
    },
            text = content,
            confirmButton = confirmButton ?: {},
            dismissButton = dismissButton
        )
    }
}

@Composable
fun StandardDialog(
    visible: Boolean,
    onClose: () -> Unit,
    icon: ImageVector? = null,
    title: String? = null,
    content: @Composable () -> Unit,
    confirmButtonText: String = stringResource(R.string.confirm),
    dismissButtonText: String = stringResource(R.string.cancel),
    onConfirm: () -> Unit = onClose,
    showDismissButton: Boolean = true
) {
    ReusableDialog(
        visible = visible,
        onDismissRequest = onClose,
        icon = icon,
        title = title,
        content = content,
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.height(40.dp),
                shapes = ButtonDefaults.shapes()
            ) {
                Text(
                    text = confirmButtonText,
                    fontWeight = FontWeight.Medium,
                    style = AppTypography.labelMedium
                )
            }
        },
        dismissButton = if (showDismissButton) {
            {
                TextButton(
                    onClick = onClose,
                    modifier = Modifier.height(40.dp)
                ) {
                    Text(
                        text = dismissButtonText,
                        fontWeight = FontWeight.Medium,
                        style = AppTypography.labelMedium
                    )
                }
            }
        } else null
    )
}

@Composable
fun ErrorDialog(
    visible: Boolean,
    message: String,
    onClose: () -> Unit
) {
    StandardDialog(
        visible = visible,
        onClose = onClose,
        icon = Icons.Outlined.Error,
        title = stringResource(R.string.error),
        content = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        showDismissButton = false
    )
}

@Composable
fun SuccessDialog(
    visible: Boolean,
    message: String,
    onClose: () -> Unit,
    title: String = stringResource(R.string.completed)
) {
    val isSuccess = message.contains(stringResource(R.string.success)) || message.contains(stringResource(R.string.completed))
    StandardDialog(
        visible = visible,
        onClose = onClose,
        icon = if (isSuccess) Icons.Outlined.CheckCircle else Icons.Outlined.Error,
        title = title,
        content = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        showDismissButton = false
    )
}

@Composable
fun ProcessingDialog(
    visible: Boolean,
    progress: Float,
    currentFile: String = "",
    title: String = stringResource(R.string.processing),
    showCancel: Boolean = true,
    onCancel: () -> Unit = {}
) {
    ReusableDialog(
        visible = visible,
        onDismissRequest = { },
        icon = Icons.Rounded.Transform,
        title = title,
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (currentFile.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.current_file, currentFile),
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                LinearWavyProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.progress_percent, (progress * 100).toInt()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = if (showCancel) {
            {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.height(40.dp),
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        fontWeight = FontWeight.Medium,
                        style = AppTypography.labelMedium
                    )
                }
            }
        } else null
    )
}


//______

@Composable
fun AlertDialogSample(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    content: @Composable (() -> Unit)? = null,
    confirmButtonText: String? = null,
    dismissButtonText: String? = null,
    neutralButtonText: String? = null,
    onConfirm: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    onNeutral: (() -> Unit)? = null,
    showConfirmButton: Boolean = true,
    showDismissButton: Boolean = true,
    showNeutralButton: Boolean = false
) {
    if (visible) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = title?.let { { Text(text = it) } },
            text = content,
            confirmButton = {
                if (showConfirmButton && confirmButtonText != null && onConfirm != null) {
                    TextButton(
                        onClick = onConfirm,
                        modifier = Modifier.height(40.dp),
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Text(text = confirmButtonText)
                    }
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (showNeutralButton && neutralButtonText != null && onNeutral != null) {
                        TextButton(
                            onClick = onNeutral,
                            modifier = Modifier.height(40.dp),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(text = neutralButtonText)
                        }
                    }
                    if (showDismissButton && dismissButtonText != null && onDismiss != null) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.height(40.dp),
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(text = dismissButtonText)
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun ProcessingDialogSample(
    visible: Boolean,
    message: String = stringResource(R.string.shell_processing),
    title: String = stringResource(R.string.processing)
) {
    AlertDialogSample(
        visible = visible,
        onDismissRequest = { },
        title = title,
        content = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator()
                Text(message)
            }
        },
        showConfirmButton = false,
        showDismissButton = false
    )
}

@Composable
fun ExternalLinkDialog(
    visible: Boolean,
    link: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialogSample(
        visible = visible,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.external_link),
        content = { Text(text = link) },
        confirmButtonText = stringResource(R.string.go_to),
        dismissButtonText = stringResource(R.string.cancel),
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}