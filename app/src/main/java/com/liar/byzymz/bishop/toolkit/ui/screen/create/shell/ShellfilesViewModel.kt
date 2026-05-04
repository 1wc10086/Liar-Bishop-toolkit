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

package com.liar.byzymz.bishop.tookit.ui.screen.create.shell

import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.util.ProcessingNotificationManager
import com.liar.byzymz.bishop.tookit.util.native.ShellNative
import com.liar.byzymz.bishop.tookit.ui.screen.create.shell.model.FunctionMatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class ShellUiState(
    val inputPath:         String              = "",
    val selectedFunction:  FunctionMatch?      = null,
    val functionMatches:   List<FunctionMatch> = emptyList(),
    val paramValues:       Map<String, String> = emptyMap(),
    val isFolder:          Boolean             = false,
    val showFunctionDialog: Boolean            = false,
    val showResultDialog:   Boolean            = false,
    val resultMessage:      String             = "",
    val isProcessing:       Boolean            = false,
    val isSuccess:          Boolean            = false
)

class ShellfilesViewModel(private val context: Context) : ViewModel() {

    private val _state = MutableStateFlow(ShellUiState())
    val uiState: StateFlow<ShellUiState> = _state.asStateFlow()

    companion object {
        private const val DST_FOLDER = ".dst"
    }

        init {
        ProcessingNotificationManager.initialize(context)
    }

    fun updateInputPath(path: String) {
        _state.value = _state.value.copy(inputPath = path)
    }

    fun selectFunction() {
        viewModelScope.launch {
            val path = _state.value.inputPath.trim()
            if (path.isEmpty()) { showError(context.getString(R.string.shell_error_path_empty)); return@launch }

            val file = File(path)
            if (!file.exists()) { showError(context.getString(R.string.shell_error_file_not_exist)); return@launch }

            _state.value = _state.value.copy(isProcessing = true)
            val isFolder = file.isDirectory

            try {
                val matches: List<FunctionMatch> = withContext(Dispatchers.IO) {
                    if (isFolder) {
                        ShellNative.getAllFunctions().map { m ->
                            FunctionMatch("[*] ${m.funcName}", path, m.params)
                        }
                    } else {
                        ShellNative.matchFunctions(path)?.toList() ?: emptyList()
                    }
                }
                _state.value = _state.value.copy(
                    isProcessing       = false,
                    isFolder           = isFolder,
                    functionMatches    = matches,
                    showFunctionDialog = matches.isNotEmpty()
                )
                if (matches.isEmpty()) showError(context.getString(R.string.shell_error_no_match))
            } catch (e: RuntimeException) {
                _state.value = _state.value.copy(isProcessing = false)
                showError(errorMessage(e.message?.toIntOrNull() ?: -1))
            } catch (e: Exception) {
                _state.value = _state.value.copy(isProcessing = false)
                showError(e.message ?: context.getString(R.string.shell_error_unknown))
            }
        }
    }

    fun onFunctionSelected(match: FunctionMatch) {
        val cleanName  = match.funcName.removePrefix("[*] ")
        val cleanMatch = FunctionMatch(cleanName, match.suggestedOutputPath, match.params)
        val path       = _state.value.inputPath
        val isFolder   = _state.value.isFolder

        val initParams = buildMap {
            cleanMatch.params.forEachIndexed { idx, param ->
                put(param.name, when (param.type) {
                    "Path" -> if (idx == 0) path
                              else if (isFolder) File(path, DST_FOLDER).absolutePath
                              else cleanMatch.suggestedOutputPath
                    "Bool" -> param.defaultValue.ifEmpty { "false" }
                    "List" -> param.defaultValue.split(",").firstOrNull()?.trim() ?: "" 
                else   -> param.defaultValue
                })
            }
        }
        _state.value = _state.value.copy(
            selectedFunction   = cleanMatch,
            paramValues        = initParams,
            showFunctionDialog = false
        )
    }

    fun updateParamValue(key: String, value: String) {
        _state.value = _state.value.copy(paramValues = _state.value.paramValues + (key to value))
    }

    fun runFunction() {
        val func = _state.value.selectedFunction ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true)
            ProcessingNotificationManager.showProcessing()
            try {
                if (_state.value.isFolder && File(_state.value.inputPath).isDirectory) {
                    runBatch(func)
                } else {
                    runSingle(func)
                }
            } catch (e: Exception) {
                ProcessingNotificationManager.showComplete(isSuccess = false)
                showErrorAndReset(context.getString(R.string.shell_error_process_failed, e.message ?: ""))
            }
        }
    }

    private suspend fun runSingle(func: FunctionMatch) {
        val paramValues = _state.value.paramValues
        
        val paramsArray = func.params.map { param ->
            "${param.name}:${paramValues[param.name] ?: param.defaultValue}"
        }.toTypedArray()

        val rawResult = withContext(Dispatchers.IO) {
            ShellNative.executeFunction(func.funcName, paramsArray)
        }
        val result = ShellNative.parseExecResult(rawResult)

        ProcessingNotificationManager.showComplete(isSuccess = result.isSuccess)
        _state.value = _state.value.copy(
            isProcessing     = false,
            showResultDialog = true,
            isSuccess        = result.isSuccess,
            resultMessage    = if (result.isSuccess)
                context.getString(R.string.shell_success_with_time, result.time)
            else errorMessage(result.code),
            selectedFunction = null,
            paramValues      = emptyMap()
        )
    }

    private suspend fun runBatch(func: FunctionMatch) {
        val folder       = _state.value.inputPath
        val outputFolder = File(folder, DST_FOLDER).absolutePath
        val paramValues  = _state.value.paramValues

        val extraParams = func.params.drop(2).map { param ->
            "${param.name}:${paramValues[param.name] ?: param.defaultValue}"
        }.toTypedArray()

        val rawResult = withContext(Dispatchers.IO) {
            ShellNative.executeBatchFunction(func.funcName, folder, outputFolder, extraParams)
        }
        
        val result = ShellNative.parseBatchExecResult(rawResult)
        
        ProcessingNotificationManager.showComplete(result.successCount, result.failCount, result.isSuccess)
        _state.value = _state.value.copy(
            isProcessing     = false,
            showResultDialog = true,
            isSuccess        = result.isSuccess,
            resultMessage    = if (result.isSuccess) 
    "${context.getString(R.string.shell_batch_result, result.successCount, result.failCount)}\n${context.getString(R.string.shell_time_cost, result.time)}"
else errorMessage(result.code),
            selectedFunction = null,
            paramValues      = emptyMap()
        )
    }

    fun dismissFunctionDialog() { _state.value = _state.value.copy(showFunctionDialog = false) }
    fun dismissResultDialog()   { _state.value = _state.value.copy(showResultDialog   = false) }

    private fun showError(msg: String) {
        _state.value = _state.value.copy(
            isProcessing = false, showResultDialog = true,
            resultMessage = msg, isSuccess = false)
    }

    private fun showErrorAndReset(msg: String) {
        _state.value = _state.value.copy(
            isProcessing = false, showResultDialog = true,
            resultMessage = msg, isSuccess = false,
            selectedFunction = null, paramValues = emptyMap())
    }

    private fun errorMessage(code: Int) = when (code) {
        1    -> context.getString(R.string.shell_error_file_not_exist)
        2    -> context.getString(R.string.shell_error_function_not_found)
        3    -> context.getString(R.string.shell_error_execution_failed)
        else -> context.getString(R.string.shell_error_unknown)
    }

        override fun onCleared() {
        super.onCleared()
        ProcessingNotificationManager.cancel()
    }
}