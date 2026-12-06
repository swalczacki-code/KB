package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.viewmodel.HardStyleViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupSettingsSheet(
    viewModel: HardStyleViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pasteJsonText by remember { mutableStateOf("") }
    var showPasteBox by remember { mutableStateOf(false) }
    var localFeedback by remember { mutableStateOf<String?>(null) }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                localFeedback = "Zapisano plik backupu JSON pomyślnie."
            }.onFailure { err ->
                localFeedback = "Nie udało się zapisać pliku: ${err.message}"
            }
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.onSuccess { content ->
                if (!content.isNullOrBlank()) {
                    viewModel.importBackupJson(content) { _, msg ->
                        localFeedback = msg
                    }
                } else {
                    localFeedback = "Wybrany plik jest pusty."
                }
            }.onFailure { err ->
                localFeedback = "Błąd odczytu pliku: ${err.message}"
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = GraphiteCard,
        contentColor = TextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = GraphiteBorderBright) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("USTAWIENIA I BACKUP DANYCH", style = MaterialTheme.typography.labelSmall, color = WorkAmber)
                    Text("Eksport / Import JSON", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Zamknij", tint = TextSecondary)
                }
            }

            Text(
                text = "Wszystkie wykonane sesje, modyfikacje ciężarów i serii, własne plany, baza ćwiczeń, presety timerów i rekordy PR zapisują się automatycznie lokalnie. Użyj poniższych przycisków, aby przenieść historię na nowy telefon.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            if (localFeedback != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RestTealContainer)
                        .border(1.dp, RestTeal, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = RestTeal)
                    Text(localFeedback.orEmpty(), style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                }
            }

            BigGymButton(
                text = "EKSPORTUJ DANE DO PLIKU (JSON)",
                onClick = {
                    viewModel.exportBackupJson { json ->
                        pendingExportJson = json
                        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(Date())
                        createDocLauncher.launch("hardstyle_kb_backup_$stamp.json")
                    }
                },
                containerColor = WorkAmber,
                contentColor = TextOnAccent,
                modifier = Modifier.testTag("export_json_button"),
                icon = { Icon(Icons.Default.FileUpload, contentDescription = null) }
            )

            BigGymButton(
                text = "IMPORTUJ BACKUP Z PLIKU (JSON)",
                onClick = {
                    openDocLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                },
                containerColor = RestTeal,
                contentColor = TextOnAccent,
                modifier = Modifier.testTag("import_json_button"),
                icon = { Icon(Icons.Default.FileDownload, contentDescription = null) }
            )

            HorizontalDivider(color = GraphiteBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.exportBackupJson { json ->
                            clipboard.setText(AnnotatedString(json))
                            localFeedback = "Skopiowano pełny backup JSON do schowka."
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("copy_json_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WorkAmberBright)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Kopiuj JSON", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { showPasteBox = !showPasteBox },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CalisthenicsBlue)
                ) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Wklej JSON", fontWeight = FontWeight.Bold)
                }
            }

            if (showPasteBox) {
                OutlinedTextField(
                    value = pasteJsonText,
                    onValueChange = { pasteJsonText = it },
                    label = { Text("Wklej zawartość backupu JSON") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                BigGymButton(
                    text = "PRZYWRÓĆ Z WKLEJONEGO JSON",
                    enabled = pasteJsonText.isNotBlank(),
                    onClick = {
                        viewModel.importBackupJson(pasteJsonText) { ok, msg ->
                            localFeedback = msg
                            if (ok) {
                                pasteJsonText = ""
                                showPasteBox = false
                            }
                        }
                    },
                    containerColor = CalisthenicsBlue,
                    contentColor = TextOnAccent
                )
            }
        }
    }
}
