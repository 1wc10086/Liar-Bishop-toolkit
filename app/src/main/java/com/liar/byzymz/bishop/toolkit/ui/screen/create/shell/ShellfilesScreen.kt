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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liar.byzymz.bishop.tookit.R
import com.liar.byzymz.bishop.tookit.ui.component.dialogs.*

@Composable
fun ShellfilesScreen() {
    val context = LocalContext.current
    val viewModel: ShellfilesViewModel = viewModel(
        factory = remember {
            object : androidx.lifecycle.ViewModelProvider.Factory {
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return ShellfilesViewModel(context) as T
                }
            }
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            com.liar.byzymz.bishop.tookit.util.native.ShellNative.loadConfig(context.assets)
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElevatedButton(
                onClick = { viewModel.selectFunction() },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.shell_select_func))
            }
            
            ElevatedButton(
                onClick = { viewModel.runFunction() },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.shell_run_func))
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        AnimatedVisibility(visible = uiState.selectedFunction != null) {
            Column {
                Text(
                    text = uiState.selectedFunction?.funcName ?: "",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        
        AnimatedVisibility(visible = uiState.selectedFunction == null) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        TextField(
                            value = uiState.inputPath,
                            onValueChange = { viewModel.updateInputPath(it) },
                            label = { Text(stringResource(R.string.shell_input_path)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }
        }
        
        AnimatedVisibility(visible = uiState.selectedFunction != null) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                uiState.selectedFunction?.params?.forEachIndexed { index, paramInfo ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = paramInfo.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            when (paramInfo.type) {
                                "Path" -> {
                                    val defaultValue = uiState.paramValues[paramInfo.name] ?: ""
                                    
                                    TextField(
                                        value = defaultValue,
                                        onValueChange = { newValue ->
                                            viewModel.updateParamValue(paramInfo.name, newValue)
                                        },
                                        label = { Text(stringResource(R.string.shell_param_path)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                }
                                
                                "Bool" -> {
                                    val currentValue = uiState.paramValues[paramInfo.name]?.toBoolean() 
                                        ?: paramInfo.defaultValue.toBooleanStrictOrNull() 
                                        ?: false
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (!currentValue) {
                                            FilledTonalButton(
                                                onClick = { 
                                                    viewModel.updateParamValue(paramInfo.name, "false")
                                                },
                                                shapes = ButtonDefaults.shapes(),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(stringResource(R.string.shell_param_no))
                                            }
                                        } else {
                                            TextButton(
                                                onClick = { 
                                                    viewModel.updateParamValue(paramInfo.name, "false")
                                                },
                                                shapes = ButtonDefaults.shapes(),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(stringResource(R.string.shell_param_no))
                                            }
                                        }
                                        if (currentValue) {
                                            FilledTonalButton(
                                                onClick = { 
                                                    viewModel.updateParamValue(paramInfo.name, "true")
                                                },
                                                shapes = ButtonDefaults.shapes(),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(stringResource(R.string.shell_param_yes))
                                            }
                                        } else {
                                            TextButton(
                                                onClick = { 
                                                    viewModel.updateParamValue(paramInfo.name, "true")
                                                },
                                                shapes = ButtonDefaults.shapes(),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(stringResource(R.string.shell_param_yes))
                                            }
                                        }
                                    }
                                }
                                "List" -> {
                                    val options = paramInfo.defaultValue.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                    val currentValue = uiState.paramValues[paramInfo.name] ?: options.firstOrNull() ?: ""
                                    var expanded by remember { mutableStateOf(false) }

                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        TextField(
                                            value = currentValue,
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text(paramInfo.name) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { expanded = true },
                                            enabled = false,
                                            colors = androidx.compose.material3.ExposedDropdownMenuDefaults.textFieldColors(
                                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                                disabledIndicatorColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                            ),
                                            trailingIcon = {
                                                IconButton(onClick = { expanded = !expanded }) {
                                                    Icon(
                                                        imageVector = if (expanded) 
                                                            androidx.compose.material.icons.Icons.Filled.KeyboardArrowUp 
                                                        else 
                                                            androidx.compose.material.icons.Icons.Filled.KeyboardArrowDown,
                                                        contentDescription = null
                                                    )
                                                }
                                            }
                                        )

                                        DropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false },
                                            modifier = Modifier.fillMaxWidth(0.9f)
                                        ) {
                                            options.forEach { option ->
                                                val isSelected = option == currentValue
                                                DropdownMenuItem(
                                                    text = { Text(option) },
                                                    onClick = {
                                                        viewModel.updateParamValue(paramInfo.name, option)
                                                        expanded = false
                                                    },
                                                    modifier = if (isSelected) {
                                                        Modifier.background(MaterialTheme.colorScheme.secondaryContainer)
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                                "Int" -> {
                                    TextField(
                                        value = uiState.paramValues[paramInfo.name] ?: paramInfo.defaultValue,
                                        onValueChange = { newValue ->
                                            if (newValue.isEmpty() || newValue.all { it.isDigit() || it == '-' }) {
                                                viewModel.updateParamValue(paramInfo.name, newValue)
                                            }
                                        },
                                        label = { Text(stringResource(R.string.shell_param_number)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )
                                }
                                
                                "Str" -> {
                                    TextField(
                                        value = uiState.paramValues[paramInfo.name] ?: paramInfo.defaultValue,
                                        onValueChange = { newValue ->
                                            viewModel.updateParamValue(paramInfo.name, newValue)
                                        },
                                        label = { Text(stringResource(R.string.shell_param_string)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
    
    AlertDialogSample(
        visible = uiState.showFunctionDialog,
        onDismissRequest = { viewModel.dismissFunctionDialog() },
        title = stringResource(R.string.shell_dialog_select_function),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                uiState.functionMatches.forEach { match ->
                    TextButton(
                        onClick = { viewModel.onFunctionSelected(match) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = match.funcName,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = stringResource(R.string.shell_param_count, match.params.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider()
                }
            }
        },
        dismissButtonText = stringResource(R.string.cancel),
        onDismiss = { viewModel.dismissFunctionDialog() },
        showConfirmButton = false
    )
    
    ProcessingDialogSample(
        visible = uiState.isProcessing,
        message = stringResource(R.string.shell_processing)
    )
    
    AlertDialogSample(
        visible = uiState.showResultDialog,
        onDismissRequest = { viewModel.dismissResultDialog() },
        title = if (uiState.isSuccess) {
            stringResource(R.string.shell_result_success)
        } else {
            stringResource(R.string.shell_result_error)
        },
        content = { Text(uiState.resultMessage) },
        confirmButtonText = stringResource(R.string.confirm),
        onConfirm = { viewModel.dismissResultDialog() },
        showDismissButton = false
    )
}