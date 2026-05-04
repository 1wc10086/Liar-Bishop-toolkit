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

package com.liar.byzymz.bishop.tookit.ui.screen.crash

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.util.CrashInfo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class CrashViewModel(
    val crashInfo: CrashInfo
) : ViewModel() {

    companion object {
        private const val QQ_URL     = ""
        private const val GITHUB_URL = "https://github.com/1wc10086/Liar/issues/new"
    }

    sealed interface ToastEvent {
        data class Show(val messageRes: Int, val iconToken: String) : ToastEvent
    }

    private val _toastEvent = MutableSharedFlow<ToastEvent>()
    val toastEvent = _toastEvent.asSharedFlow()

    fun copyCrashInfo(context: Context) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText(
                context.getString(R.string.crash_log_label),
                crashInfo.textToSend
            )
        )
        viewModelScope.launch {
            _toastEvent.emit(ToastEvent.Show(R.string.crash_toast_copied, "copy"))
        }
    }

    fun sendLog(context: Context) {
        try {
            val logDir  = java.io.File(context.cacheDir, "crash_logs").also { it.mkdirs() }
            val logFile = java.io.File(logDir, context.getString(R.string.crash_share_filename))
            logFile.writeText(crashInfo.textToSend)

            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                logFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.crash_share_title))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(
                Intent.createChooser(shareIntent, context.getString(R.string.crash_share_title))
            )
        } catch (e: Exception) {
            viewModelScope.launch {
                _toastEvent.emit(ToastEvent.Show(R.string.crash_toast_send_failed, "error"))
            }
        }
    }

    fun contactMe(context: Context) {
        try {
            context.startActivity(Intent().apply { data = Uri.parse(QQ_URL) })
        } catch (e: Exception) {
            viewModelScope.launch {
                _toastEvent.emit(ToastEvent.Show(R.string.crash_toast_qq_not_found, "error"))
            }
        }
    }

    fun reportIssue(context: Context) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
    }
}