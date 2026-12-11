package com.chronosflow.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronosflow.app.model.AccentStyle
import com.chronosflow.app.model.AppSettings
import com.chronosflow.app.model.ChronosState
import com.chronosflow.app.ui.theme.RoseHigh

@Composable
fun SettingsScreen(
    state: ChronosState,
    onUpdateSettings: (AppSettings) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onRestoreDemo: () -> Unit,
    onClearAll: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var statusMsg by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var showClearConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings & Data Vault", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            if (statusMsg.isNotEmpty()) {
                Text(statusMsg, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }

        // Theme & Preferences
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance & Experience", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Dark Mode", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Deep night UI for low eye strain", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.settings.darkMode,
                            onCheckedChange = { onUpdateSettings(state.settings.copy(darkMode = it)) }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Hindi / Hinglish Labels", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Show Hindi headings on dashboard", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.settings.hindiLabels,
                            onCheckedChange = { onUpdateSettings(state.settings.copy(hindiLabels = it)) }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Completion Sound Chimes", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Audio reward on finishing tasks", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.settings.soundChimes,
                            onCheckedChange = { onUpdateSettings(state.settings.copy(soundChimes = it)) }
                        )
                    }

                    Text("Accent Color", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        AccentStyle.entries.forEach { style ->
                            FilterChip(
                                selected = state.settings.accent == style,
                                onClick = { onUpdateSettings(state.settings.copy(accent = style)) },
                                label = { Text(style.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Data Backup Vault
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("JSON Backup & Restore Vault", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val exported = onExportJson()
                                clipboard.setText(AnnotatedString(exported))
                                statusMsg = "Backup JSON copied to clipboard!"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy Backup", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = { showImportDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Restore JSON", fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                onRestoreDemo()
                                statusMsg = "Demo Student Pro routine restored."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Demo Routine", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { showClearConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseHigh),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear Data", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Paste Backup JSON", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    placeholder = { Text("Paste exported JSON here...") },
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val ok = onImportJson(importText)
                    statusMsg = if (ok) "Backup restored successfully!" else "Invalid JSON format."
                    importText = ""
                    showImportDialog = false
                }) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear All Data?", fontWeight = FontWeight.Bold) },
            text = { Text("This will remove all tasks, habits, and focus logs. You can copy a backup first.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RoseHigh),
                    onClick = {
                        onClearAll()
                        statusMsg = "All data cleared."
                        showClearConfirm = false
                    }
                ) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
