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

package com.liar.byzymz.bishop.tookit.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.NotificationManager.IMPORTANCE_DEFAULT
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.ProgressStyle
import com.liar.byzymz.bishop.tookit.R

object ProcessingNotificationManager {

    private lateinit var notificationManager: NotificationManager
    private lateinit var appContext: Context

    private const val CHANNEL_ID = "processing_live_updates_channel"
    const val LIVE_UPDATE_NOTIFICATION_ID = 5678 // 改为公开，让接收器可以访问
    const val ACTION_NOTIFICATION_COMPLETE = "com.liar.byzymz.bishop.tookit.NOTIFICATION_COMPLETE"

    fun initialize(context: Context) {
        appContext = context.applicationContext
        notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                appContext.getString(R.string.notif_channel_name),
                IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showProcessing(message: String? = null) {
        if (!::appContext.isInitialized) return

        val msg = message ?: appContext.getString(R.string.notif_processing_default_msg)
        val progressStyle = ProgressStyle().setProgressIndeterminate(true)

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(appContext.getString(R.string.notif_processing_title))
            .setContentText(msg)
            .setShortCriticalText(appContext.getString(R.string.notif_processing_capsule))
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setStyle(progressStyle)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        notificationManager.notify(LIVE_UPDATE_NOTIFICATION_ID, builder.build())
    }

    fun showComplete(
        successCount: Int = 0,
        failCount: Int = 0,
        isSuccess: Boolean = true
    ) {
        if (!::appContext.isInitialized) return

        val message = if (successCount > 0 || failCount > 0) {
            appContext.getString(R.string.notif_complete_counts, successCount, failCount)
        } else if (isSuccess) {
            appContext.getString(R.string.notif_complete_title)
        } else {
            appContext.getString(R.string.notif_fail_title)
        }

        val title = if (isSuccess)
            appContext.getString(R.string.notif_complete_title)
        else
            appContext.getString(R.string.notif_fail_title)

        val capsuleText = if (isSuccess)
            appContext.getString(R.string.notif_complete_capsule)
        else
            appContext.getString(R.string.notif_fail_capsule)

        val progressStyle = ProgressStyle()
            .setProgressIndeterminate(false)
            .setProgress(100)

        val intent = Intent(appContext, NotificationDismissReceiver::class.java).apply {
            action = ACTION_NOTIFICATION_COMPLETE
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            appContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setShortCriticalText(capsuleText)
            .setOngoing(true)
            .setRequestPromotedOngoing(true)
            .setAutoCancel(false)
            .setStyle(progressStyle)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .addAction(
                NotificationCompat.Action.Builder(
                    null,
                    appContext.getString(R.string.notif_action_ok),
                    completePendingIntent
                ).build()
            )

        notificationManager.notify(LIVE_UPDATE_NOTIFICATION_ID, builder.build())
    }

    fun cancel() {
        if (!::notificationManager.isInitialized) return
        notificationManager.cancel(LIVE_UPDATE_NOTIFICATION_ID)
    }

    fun release() {
    }
}
