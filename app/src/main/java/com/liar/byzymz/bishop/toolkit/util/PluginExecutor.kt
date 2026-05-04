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

import com.liar.byzymz.bishop.tookit.util.native.ShellNative
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object PluginExecutor {

    class ParamsBuilder {
        private val params = mutableListOf<String>()

        fun path(key: String, value: String) { params += "$key:$value" }
        fun bool(key: String, value: Boolean) { params += "$key:$value" }
        fun str(key: String, value: String)  { if (value.isNotEmpty()) params += "$key:$value" }
        fun int(key: String, value: Int)     { params += "$key:$value" }
        fun raw(key: String, value: String)  { params += "$key:$value" }

        internal fun build(): Array<String> = params.toTypedArray()
    }

    suspend fun run(
        pluginId: String,
        block: ParamsBuilder.() -> Unit
    ): ShellNative.ExecResult = withContext(Dispatchers.IO) {
        val params = ParamsBuilder().apply(block).build()
        val raw    = ShellNative.executeFunction(pluginId, params)
        ShellNative.parseExecResult(raw)
    }

    fun runSync(
        pluginId: String,
        block: ParamsBuilder.() -> Unit
    ): ShellNative.ExecResult {
        val params = ParamsBuilder().apply(block).build()
        val raw    = ShellNative.executeFunction(pluginId, params)
        return ShellNative.parseExecResult(raw)
    }
}