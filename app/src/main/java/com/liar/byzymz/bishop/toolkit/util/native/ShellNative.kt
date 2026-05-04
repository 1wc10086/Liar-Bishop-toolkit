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

package com.liar.byzymz.bishop.tookit.util.native

import android.content.res.AssetManager
import com.liar.byzymz.bishop.tookit.ui.screen.create.shell.model.FunctionMatch
import com.liar.byzymz.bishop.tookit.ui.screen.create.shell.model.ParamInfo

object ShellNative {
    init {
        System.loadLibrary("kernel")
    }

    external fun loadConfig(assetManager: AssetManager): Boolean

    @Throws(RuntimeException::class)
    external fun matchFunctions(filePath: String): Array<FunctionMatch>?

    external fun executeFunction(funcName: String, params: Array<String>): String
    
    external fun executeBatchFunction(
        funcName: String, 
        inputFolder: String, 
        outputFolder: String, 
        extraParams: Array<String>
    ): String

    external fun getRegisteredPlugins(): Array<String>
    external fun getAllFunctions():      Array<FunctionMatch>
    external fun getInputExtension(funcName: String):     String
    external fun getOutputExtension(funcName: String):    String
    external fun generateOutputFileName(funcName: String, inputFileName: String): String

    data class ExecResult(val code: Int, val time: Double, val output: String) {
        val isSuccess get() = code == 0
    }

    data class BatchExecResult(val code: Int, val time: Double, val successCount: Int, val failCount: Int) {
        val isSuccess get() = code == 0 && successCount > 0
    }

    fun parseExecResult(raw: String): ExecResult {
        val parts = raw.split(":", limit = 3)
        return ExecResult(
            code   = parts.getOrNull(0)?.toIntOrNull() ?: 3,
            time   = parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0,
            output = parts.getOrElse(2) { "" }
        )
    }

    fun parseBatchExecResult(raw: String): BatchExecResult {
        val parts = raw.split(":")
        return BatchExecResult(
            code         = parts.getOrNull(0)?.toIntOrNull() ?: 3,
            time         = parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0,
            successCount = parts.getOrNull(2)?.toIntOrNull() ?: 0,
            failCount    = parts.getOrNull(3)?.toIntOrNull() ?: 0
        )
    }
}