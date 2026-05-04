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

import android.content.Context
import android.content.Intent
import android.util.Log
import kotlin.system.exitProcess

data class CrashInfo(
    val exceptionName: String,
    val stackTrace: String
) {
    val textToSend: String get() = "$exceptionName\n\n$stackTrace"
}

interface CrashHandler {

    companion object {
        const val EXCEPTION_EXTRA = "crash_info"

        fun getCrashInfoAsExtra(throwable: Throwable): String {
            val exceptionName = throwable::class.java.simpleName
            val stackTrace = Log.getStackTraceString(throwable)
            return "$exceptionName\n$stackTrace"
        }

        fun parseCrashInfo(raw: String): CrashInfo {
            val lines = raw.lines()
            val exceptionName = lines.firstOrNull()?.trim() ?: "UnknownException"
            val stackTrace = lines.drop(1).joinToString("\n").trim()
            return CrashInfo(exceptionName = exceptionName, stackTrace = stackTrace)
        }
    }
}

private class GlobalExceptionHandler(
    private val applicationContext: Context,
    private val defaultHandler: Thread.UncaughtExceptionHandler?,
    private val activityToBeLaunched: Class<*>
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(p0: Thread, p1: Throwable) {
        runCatching {
            val intent = Intent(applicationContext, activityToBeLaunched)
                .putExtra(
                    CrashHandler.EXCEPTION_EXTRA,
                    CrashHandler.getCrashInfoAsExtra(p1)
                )
                .addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                )

            Thread {
                applicationContext.startActivity(intent)
            }.start()

            Thread.sleep(500)
            exitProcess(0)
        }.getOrElse {
            it.printStackTrace()
            defaultHandler?.uncaughtException(p0, p1)
        }
    }

    companion object {
        fun initialize(
            applicationContext: Context,
            activityToBeLaunched: Class<*>
        ) {
            Thread.setDefaultUncaughtExceptionHandler(
                GlobalExceptionHandler(
                    applicationContext = applicationContext,
                    defaultHandler = Thread.getDefaultUncaughtExceptionHandler(),
                    activityToBeLaunched = activityToBeLaunched
                )
            )
        }
    }
}

fun Context.applyGlobalExceptionHandler(
    activityToBeLaunched: Class<*>
) = GlobalExceptionHandler.initialize(
    applicationContext = applicationContext,
    activityToBeLaunched = activityToBeLaunched
)
