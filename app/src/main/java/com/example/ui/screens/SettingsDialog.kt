package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.example.utils.TextFormatUtils

import androidx.activity.compose.BackHandler
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.BuildConfig
import com.example.data.repository.RestoreMode
import com.example.ui.components.TumbaBrandLockup
import com.example.ui.viewmodel.BackupState

@Composable
fun SettingsDialog(
    isOpen: Boolean, settings: AppSettings, totalNotesCount: Int, totalFoldersCount: Int,
    onUpdateSetting: (String, String) -> Unit, onExportSaf: () -> Unit, onImportSaf: () -> Unit,
    onSendJson: (Boolean) -> Unit, onPaste: (String) -> Unit, onRecovery: (() -> Unit)?,
    onClearAllData: () -> Unit, onClose: () -> Unit
) {
    if (!isOpen) return
    val s = LocalTumbaStrings.current
    val c = LocalTumbaColors.current
    var paste by remember { mutableStateOf(false) }
    var showTools by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = c.bgMain) {
            Column(Modifier.safeDrawingPadding().imePadding().padding(horizontal = 16.dp)) {
                Row(Modifier.heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(s.settingsTitle, Modifier.weight(1f), fontSize = 24.sp, fontWeight = FontWeight.Black)
                    IconButton(onClose) { Icon(Icons.Outlined.Close, s.back) }
                }
                Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsPanel(s.backup) {
                        Text(s.local("Копія містить текст і вкладення у відкритому вигляді. Зберігайте файл у безпечному місці.",
                            "The backup includes readable notes and attachments. Keep the file private.",
                            "Копия содержит текст и вложения в открытом виде. Храните файл в безопасном месте."),
                            color = c.textSecondary, style = MaterialTheme.typography.bodyMedium)
                        Button(onExportSaf, Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("backup_export")) {
                            Icon(Icons.Outlined.FileDownload, null)
                            Spacer(Modifier.width(8.dp))
                            Text(s.exportSafButton)
                        }
                        OutlinedButton(onImportSaf, Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("backup_import")) {
                            Icon(Icons.Outlined.Restore, null)
                            Spacer(Modifier.width(8.dp))
                            Text(s.importSafButton)
                        }
                        if (onRecovery != null) TextButton(onRecovery) {
                            Text(s.local("Копія до останнього відновлення", "Before the last restore", "Копия до последнего восстановления"))
                        }
                        TextButton({ showTools = !showTools }) {
                            Text(s.local("Інші дії з JSON", "More JSON options", "Другие действия с JSON"))
                            Icon(if (showTools) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
                        }
                        if (showTools) {
                            TextButton({ onSendJson(true) }) { Text(s.copyJson) }
                            TextButton({ onSendJson(false) }) { Text(s.shareFile) }
                            TextButton({ paste = true }) { Text(s.local("Вставити JSON", "Paste JSON", "Вставить JSON")) }
                        }
                    }
                    SettingsPanel(s.appearance) {
                        Choices(s.appearance, settings.theme, listOf("dark" to s.themeDark,"light" to s.themeLight)) { onUpdateSetting("theme", it) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(s.compactModeTitle, Modifier.weight(1f))
                            Switch(settings.compactMode, { onUpdateSetting("compactMode", it.toString()) },
                                colors = SwitchDefaults.colors(
                                    uncheckedThumbColor = c.textSecondary,
                                    uncheckedBorderColor = c.textSecondary,
                                    uncheckedTrackColor = c.bgElevated
                                ))
                        }
                        Choices(s.language, settings.language, listOf("uk" to "Українська", "en" to "English", "ru" to "Русский")) { onUpdateSetting("language", it) }
                    }
                    SettingsPanel(s.editor) {
                        Choices(s.editorTypography, settings.editorFontFamily,
                            listOf("sans" to s.fontSans, "serif" to s.fontSerif, "mono" to s.fontMono)) { onUpdateSetting("editorFontFamily", it) }
                        Choices(s.fontSize, settings.fontSize, listOf("small" to "14.5 sp", "medium" to "16 sp", "large" to "18.5 sp")) {
                            onUpdateSetting("fontSize", it)
                        }
                        Choices(s.autosaveInterval, settings.autosaveIntervalMs.toString(),
                            listOf("400" to "0.4 s", "800" to "0.8 s", "1500" to "1.5 s")) { onUpdateSetting("autosaveIntervalMs", it) }
                    }
                    SettingsPanel(s.storage) {
                        Text(s.noteCount(totalNotesCount) + " · " + s.folders + " " + totalFoldersCount)
                        TextButton(onClearAllData) {
                            Icon(Icons.Outlined.DeleteForever, null, tint = c.danger)
                            Spacer(Modifier.width(8.dp))
                            Text(s.clearAllData, color = c.danger)
                        }
                    }
                    TumbaBrandLockup(subtitle = "Monochrome Update  ·  " + BuildConfig.VERSION_NAME)
                }
            }
        }
    }
    if (paste) {
        var json by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { paste = false }, title = { Text(s.importRestoreBackup) },
            text = { OutlinedTextField(json, { json = it }, placeholder = { Text(s.pasteJsonPlaceholder) }, maxLines = 6) },
            confirmButton = { Button({ onPaste(json); paste = false }, enabled = json.isNotBlank()) { Text(s.confirm) } },
            dismissButton = { TextButton({ paste = false }) { Text(s.cancel) } })
    }
}

@Composable
private fun SettingsPanel(title: String, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalTumbaColors.current
    Surface(shape = RoundedCornerShape(20.dp), color = c.bgCard, border = BorderStroke(1.dp, c.border)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun Choices(title: String, current: String, entries: List<Pair<String,String>>, pick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(Modifier.fillMaxWidth().clickable { open = true }.heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = LocalTumbaColors.current.textSecondary, fontSize = 13.sp)
                Text((entries.find { it.first == current } ?: entries.first()).second, fontWeight = FontWeight.Medium)
            }
            Icon(Icons.Outlined.ExpandMore, null)
        }
        DropdownMenu(open, { open = false }) {
            entries.forEach { (key, label) ->
                DropdownMenuItem(text = { Text(label) }, trailingIcon = { if (current == key) Icon(Icons.Outlined.Check, null) },
                    onClick = { open = false; pick(key) })
            }
        }
    }
}

@Composable
fun BackupDialog(state: BackupState, onRestore: (RestoreMode) -> Unit, onDismiss: () -> Unit) {
    val s = LocalTumbaStrings.current
    val c = LocalTumbaColors.current
    when (state) {
        BackupState.Idle -> Unit
        BackupState.Busy -> AlertDialog(onDismissRequest = {}, confirmButton = {},
            title = { Text(s.backup) }, text = { LinearProgressIndicator(Modifier.fillMaxWidth()) })
        is BackupState.Result -> AlertDialog(onDismissRequest = onDismiss, title = { Text(s.backup) },
            icon = { Icon(if (state.error) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle, null,
                tint = if (state.error) c.danger else c.accent) },
            text = { Text(state.message) }, confirmButton = { Button(onDismiss) { Text(s.done) } })
        is BackupState.Preview -> {
            var replace by remember(state) { mutableStateOf(false) }
            if (replace) {
                ConfirmDialog(true, s.replaceDatabase, s.replaceDatabaseWarning, s.replaceDatabase, true,
                    { onRestore(RestoreMode.REPLACE) }, { replace = false })
                return
            }
            val data = state.plan.source
            AlertDialog(onDismissRequest = onDismiss,
                title = { Text(s.local("Вміст копії", "Backup preview", "Содержимое копии")) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("JSON " + data.version, color = c.textSecondary)
                        listOf(s.notes to data.notes.size, s.folders to data.folders.size, s.tags to data.tags.size,
                            s.attachments to data.attachments.size, s.local("Конфлікти","Conflicts","Конфликты") to state.plan.conflicts
                        ).forEach { (label, value) ->
                            Row(Modifier.fillMaxWidth()) { Text(label, Modifier.weight(1f)); Text(value.toString(), fontWeight = FontWeight.Bold) }
                        }
                        HorizontalDivider()
                        Text(s.local("Під час об’єднання збережемо місцеві версії й налаштування. Нових нотаток",
                            "Merge keeps local versions and settings. New notes",
                            "При объединении сохранятся местные версии и настройки. Новых заметок") + " " + state.plan.additions.notes.size)
                        if (state.plan.conflictingNotes.isNotEmpty()) Text(state.plan.conflictingNotes.take(10).joinToString("\n") { "• " + it.ifBlank { s.untitledNote } })
                        Text(s.local("Перед записом застосунок перевірить локальну копію поточних даних.",
                            "The app will verify a local safety copy before writing.",
                            "Приложение проверит локальную копию текущих данных перед записью."), color = c.textSecondary)
                        Button({ onRestore(RestoreMode.MERGE) }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(s.mergeWithExisting) }
                        OutlinedButton({ replace = true }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(s.replaceDatabase, color = c.danger) }
                    }
                }, confirmButton = { TextButton(onDismiss) { Text(s.cancel) } })
        }
    }
}
