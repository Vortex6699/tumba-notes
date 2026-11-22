package com.example.ui.screens

import android.content.Intent
import android.content.Context
import android.content.ContextWrapper
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.core.view.WindowCompat
import com.example.data.model.AppSettings
import com.example.data.model.Attachment
import com.example.data.model.Folder
import com.example.data.model.Note
import com.example.data.model.NoteLink
import com.example.data.model.NoteRevision
import com.example.data.model.Tag
import com.example.ui.components.TumbaWysiwygEditor
import com.example.ui.components.TumbaWysiwygState
import com.example.ui.theme.LocalTumbaColors
import com.example.ui.theme.LocalTumbaStrings
import com.example.ui.theme.TumbaSerif
import com.example.utils.NoteColorHelper
import com.example.utils.TextFormatUtils
import java.io.File

@Composable
fun NoteEditorScreen(
    note: Note?,
    folders: List<Folder>,
    tags: List<Tag>,
    allNotes: List<Note> = emptyList(),
    noteTagIds: List<String>,
    attachments: List<Attachment> = emptyList(),
    revisions: List<NoteRevision> = emptyList(),
    incomingLinks: List<NoteLink> = emptyList(),
    outgoingLinks: List<NoteLink> = emptyList(),
    settings: AppSettings,
    saveStatus: String,
    onBack: () -> Unit,
    onSaveNote: (Note) -> Unit,
    onUpdateNoteTags: (String, List<String>) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onDuplicateNote: (Note) -> Unit,
    onArchiveNote: (String) -> Unit,
    onTrashNote: (String) -> Unit,
    onRestoreRevision: (NoteRevision) -> Unit = {},
    onAddAttachment: () -> Unit = {},
    onDeleteAttachment: (Attachment) -> Unit = {},
    onOpenLinkedNote: (String) -> Unit = {},
    onSetReminder: (String, Long) -> Unit = { _, _ -> },
    onClearReminder: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    if (note == null) {
        // The note can disappear while the editor is open (deleted from trash, wiped data,
        // failed restore). Never leave the user on a dead screen without a way back.
        BackHandler { onBack() }
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.bgMain),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(strings.noNoteSelected, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onBack) {
                    Text(strings.back, color = colors.accent)
                }
            }
        }
        return
    }

    var title by remember(note.id) { mutableStateOf(note.title) }
    var noteColor by remember(note.id, note.color) { mutableStateOf(note.color) }
    var selectedFolderId by remember(note.id, note.folderId) { mutableStateOf(note.folderId) }

    // Word / character counters follow the live editor buffer, not the last saved snapshot
    var liveWordCount by remember(note.id) { mutableStateOf(TextFormatUtils.getWordCount(note.content)) }
    var liveCharCount by remember(note.id) { mutableStateOf(TextFormatUtils.getCharCount(note.content)) }

    // Pure WYSIWYG editor state holder, recreated per note so content never bleeds across notes
    val wysiwygState = remember(note.id) { TumbaWysiwygState() }
    // Formatting only matters while writing, so the bar stays out of the way otherwise.
    var showFormatBar by remember(note.id) { mutableStateOf(false) }
    DisposableEffect(wysiwygState) {
        wysiwygState.onEditorActiveChanged = { active -> showFormatBar = active }
        onDispose { wysiwygState.onEditorActiveChanged = null }
    }

    // Dialog & popover states
    var showColorPicker by remember { mutableStateOf(false) }
    var showFolderMenu by remember { mutableStateOf(false) }
    var showTagDialog by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showRevisionsDialog by remember { mutableStateOf(false) }
    var showAttachmentsSheet by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    // Kept locally so an autosave fired before the note flow refreshes cannot drop the reminder.
    var reminderAt by remember(note.id, note.reminderAt) { mutableStateOf(note.reminderAt) }

    val primaryTextColorInt = remember(colors.textPrimary) {
        val c = colors.textPrimary
        android.graphics.Color.argb((c.alpha * 255).toInt(), (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
    }
    val accentColorInt = remember(colors.accent) {
        val c = colors.accent
        android.graphics.Color.argb((c.alpha * 255).toInt(), (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
    }
    val mutedColorInt = remember(colors.textMuted) {
        val c = colors.textMuted
        android.graphics.Color.argb((c.alpha * 255).toInt(), (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
    }
    val codeBgColorInt = android.graphics.Color.parseColor("#26282C")

    fun currentNoteState(): Note {
        // null means the editor view has not attached yet, so the stored content is still
        // authoritative. A blank string is a real value: the user may have emptied the note.
        val currentContent = wysiwygState.getContentOrNull() ?: note.content
        return note.copy(
            title = title,
            content = currentContent,
            folderId = selectedFolderId,
            color = noteColor,
            reminderAt = reminderAt
        )
    }

    // Flush save immediately before exiting
    fun saveAndExit() {
        onSaveNote(currentNoteState())
        onBack()
    }

    BackHandler {
        saveAndExit()
    }

    val currentFolder = folders.find { it.id == selectedFolderId }
    val assignedTags = remember(noteTagIds, tags) {
        noteTagIds.mapNotNull { tId -> tags.find { it.id == tId } }
    }

    val isLight = colors.isLight
    val noteSurfaceColor = remember(noteColor, isLight) {
        NoteColorHelper.getEffectiveNoteBg(noteColor, isLight, colors.bgCard)
    }
    val editorView = LocalView.current
    SideEffect {
        val window = editorView.context.findActivity()?.window
        if (window != null) {
            // On Android 15+ edge-to-edge makes statusBarColor transparent-only;
            // the decor background supplies the visible color behind the status icons.
            window.decorView.setBackgroundColor(noteSurfaceColor.toArgb())
            window.statusBarColor = noteSurfaceColor.toArgb()
            window.navigationBarColor = colors.bgSidebar.toArgb()
            val controller = WindowCompat.getInsetsController(window, editorView)
            controller.isAppearanceLightStatusBars = android.graphics.Color.luminance(noteSurfaceColor.toArgb()) > 0.5f
            controller.isAppearanceLightNavigationBars = colors.isLight
        }
    }
    DisposableEffect(editorView) {
        onDispose {
            editorView.context.findActivity()?.window?.let { window ->
                window.decorView.setBackgroundColor(colors.bgMain.toArgb())
                window.statusBarColor = colors.bgMain.toArgb()
                window.navigationBarColor = colors.bgSidebar.toArgb()
                val controller = WindowCompat.getInsetsController(window, editorView)
                controller.isAppearanceLightStatusBars = colors.isLight
                controller.isAppearanceLightNavigationBars = colors.isLight
            }
        }
    }
    val editorTextColor = remember(noteSurfaceColor) {
        NoteColorHelper.getTextColorForBackground(noteSurfaceColor)
    }
    val editorSecondaryTextColor = remember(noteSurfaceColor) {
        NoteColorHelper.getSecondaryTextColorForBackground(noteSurfaceColor)
    }

    val selectionColors = TextSelectionColors(
        handleColor = colors.accent,
        backgroundColor = colors.accent.copy(alpha = 0.35f)
    )

    CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(noteSurfaceColor)
                .imePadding()
        ) {
            // Minimalist Google Keep Style Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Back Button (guarantees immediate save & exit)
                IconButton(
                    onClick = { saveAndExit() },
                    modifier = Modifier.testTag("editor_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.back,
                        tint = editorTextColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Pin Button
                    IconButton(
                        onClick = { onTogglePin(note.id) },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("editor_pin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                        contentDescription = if (note.isPinned) strings.unpin else strings.pinToTop,
                            tint = if (note.isPinned) colors.accent else editorSecondaryTextColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // Favorite Star
                    IconButton(
                        onClick = { onToggleFavorite(note.id) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.Star,
                            contentDescription = strings.favorites,
                            tint = if (note.isFavorite) colors.accent else colors.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    // More Menu
                    Box {
                        IconButton(
                            onClick = { showMoreMenu = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = strings.moreActions,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            modifier = Modifier.background(colors.bgElevated)
                        ) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Palette, null, tint = colors.accent, modifier = Modifier.size(16.dp)) },
                                text = { Text(strings.noteColor, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = { showMoreMenu = false; showColorPicker = true }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.NotificationsNone, null, tint = colors.accent, modifier = Modifier.size(16.dp)) },
                                text = { Text(if (reminderAt == null) strings.reminderAdd else strings.reminderEdit, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = { showMoreMenu = false; showReminderDialog = true }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.History, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.historyRevisions, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    showRevisionsDialog = true
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.AttachFile, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                },
                                text = { Text("${strings.attachments} (${attachments.size})", fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    showAttachmentsSheet = true
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.Share, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.shareNoteText, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    val currentText = wysiwygState.getContent()
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "$title\n\n$currentText")
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, strings.shareNoteText))
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.ContentCopy, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.duplicateNote, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    onDuplicateNote(currentNoteState())
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.Archive, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.archiveNote, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    onSaveNote(currentNoteState())
                                    onArchiveNote(note.id)
                                }
                            )

                            HorizontalDivider(color = colors.borderColor)

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, null, tint = colors.danger, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.moveToTrash, fontSize = 12.sp, color = colors.danger) },
                                onClick = {
                                    showMoreMenu = false
                                    onSaveNote(currentNoteState())
                                    onTrashNote(note.id)
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.borderColor.copy(alpha = 0.4f), thickness = 0.5.dp)

            // Image Attachments Carousel at Top of Note (if any images attached)
            val imageAttachments = remember(attachments) {
                attachments.filter { it.mimeType.startsWith("image/") }
            }
            if (imageAttachments.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(imageAttachments, key = { it.id }) { att ->
                        Box(
                            modifier = Modifier
                                .size(width = 110.dp, height = 75.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(0.8.dp, colors.borderColor, RoundedCornerShape(8.dp))
                                .clickable { showAttachmentsSheet = true }
                        ) {
                            AsyncImage(
                                model = File(att.localPath),
                                contentDescription = att.fileName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Title Input Area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 10.dp)
            ) {
                BasicTextField(
                    value = title,
                    onValueChange = { newTitle ->
                        title = newTitle
                        onSaveNote(
                            note.copy(
                                title = newTitle,
                                content = wysiwygState.getContentOrNull() ?: note.content,
                                folderId = selectedFolderId,
                                color = noteColor
                            )
                        )
                    },
                    textStyle = TextStyle(
                        color = editorTextColor,
                        fontFamily = TumbaSerif,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 34.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    singleLine = false,
                    maxLines = 3,
                    decorationBox = { innerTextField ->
                        if (title.isEmpty()) {
                            Text(
                                text = strings.untitledPlaceholder,
                                style = TextStyle(
                                    color = editorSecondaryTextColor.copy(alpha = 0.55f),
                                    fontFamily = TumbaSerif,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 34.sp
                                )
                            )
                        }
                        innerTextField()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input")
                )
            }

            // Sub-header Badges: Folder selector & Tags
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Folder Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.bgElevated.copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, colors.borderColor),
                    modifier = Modifier.clickable { showFolderMenu = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.Folder,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentFolder?.name ?: strings.noFolder,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colors.textPrimary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Reminder chip: only show a reminder after one has been set.
                if (reminderAt?.let { it > System.currentTimeMillis() } == true) Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (reminderAt != null && reminderAt!! > System.currentTimeMillis()) {
                        colors.accentWarm.copy(alpha = 0.14f)
                    } else {
                        colors.bgElevated.copy(alpha = 0.8f)
                    },
                    border = androidx.compose.foundation.BorderStroke(
                        0.8.dp,
                        if (reminderAt != null && reminderAt!! > System.currentTimeMillis()) {
                            colors.accentWarm.copy(alpha = 0.4f)
                        } else {
                            colors.borderColor
                        }
                    ),
                    modifier = Modifier
                        .clickable { showReminderDialog = true }
                        .testTag("editor_reminder_chip")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = if (reminderAt != null) colors.accentWarm else colors.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = reminderAt?.let { TextFormatUtils.formatReminderDateTime(it) }.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Tags chips
                assignedTags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                    ) {
                        Text(
                            text = "#${tag.name}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Add / Edit Tag Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.bgElevated.copy(alpha = 0.8f),
                    modifier = Modifier.clickable { showTagDialog = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = strings.assignTags,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = colors.accent,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }


            HorizontalDivider(color = colors.borderColor.copy(alpha = 0.3f), thickness = 0.5.dp)

            // Pure WYSIWYG Editor Body: Directly shows bold, headers, checkboxes, lists & quotes!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 6.dp)
            ) {
                val fontSizeSp = when (settings.fontSize) {
                    "small" -> 14.5f
                    "large" -> 18.5f
                    else -> 16f
                }

                // Re-key on the note id so switching notes (e.g. following an internal link)
                // rebuilds the EditText instead of keeping the previous note's buffer.
                key(note.id) {
                    TumbaWysiwygEditor(
                        state = wysiwygState,
                        initialContent = note.content,
                        fontSize = fontSizeSp,
                        fontFamilyStyle = settings.editorFontFamily,
                        placeholderText = strings.editorPlaceholder,
                        overrideTextColor = editorTextColor,
                        overrideMutedColor = editorSecondaryTextColor,
                        onContentChanged = { updatedContent ->
                            liveWordCount = TextFormatUtils.getWordCount(updatedContent)
                            liveCharCount = TextFormatUtils.getCharCount(updatedContent)
                            onSaveNote(
                                note.copy(
                                    title = title,
                                    content = updatedContent,
                                    folderId = selectedFolderId,
                                    color = noteColor
                                )
                            )
                        },
                        onLinkTapped = { targetTitle ->
                            onOpenLinkedNote(targetTitle)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Formatting toolbar: visible only while the editor is in use
            AnimatedVisibility(
                visible = showFormatBar,
                enter = fadeIn(tween(180)) + expandVertically(tween(180)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
            ) {
            Column {
            HorizontalDivider(color = colors.borderColor.copy(alpha = 0.6f), thickness = 0.6.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bgSidebar)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Undo & Redo
                IconButton(onClick = { wysiwygState.undo() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undo, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = { wysiwygState.redo() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = strings.redo, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                Box(modifier = Modifier.width(1.dp).height(18.dp).background(colors.borderColor))

                // Bold (Instant visual bold)
                IconButton(onClick = { wysiwygState.toggleBold() }, modifier = Modifier.size(34.dp).testTag("toolbar_bold_button")) {
                    Icon(Icons.Default.FormatBold, contentDescription = strings.bold, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Italic (Instant visual italic)
                IconButton(onClick = { wysiwygState.toggleItalic() }, modifier = Modifier.size(34.dp).testTag("toolbar_italic_button")) {
                    Icon(Icons.Default.FormatItalic, contentDescription = strings.italic, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                IconButton(onClick = { wysiwygState.toggleUnderline() }, modifier = Modifier.size(34.dp).testTag("toolbar_underline_button")) {
                    Icon(Icons.Default.FormatUnderlined, contentDescription = strings.underline, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Strikethrough
                IconButton(onClick = { wysiwygState.toggleStrikethrough() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.FormatStrikethrough, contentDescription = strings.strikethrough, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                Box(modifier = Modifier.width(1.dp).height(18.dp).background(colors.borderColor))

                // Heading 1 (Instant visual large heading)
                EditorToolbarButton(label = "H1") { wysiwygState.applyHeading(1) }

                // Heading 2 (Instant visual medium heading)
                EditorToolbarButton(label = "H2") { wysiwygState.applyHeading(2) }

                Box(modifier = Modifier.width(1.dp).height(18.dp).background(colors.borderColor))

                // Interactive Checklist [ ] / ☐
                IconButton(onClick = { wysiwygState.toggleChecklist(mutedColorInt) }, modifier = Modifier.size(34.dp).testTag("toolbar_checklist_button")) {
                    Icon(Icons.Default.CheckBox, contentDescription = strings.checklist, tint = colors.accent, modifier = Modifier.size(17.dp))
                }

                // Bullet list •
                IconButton(onClick = { wysiwygState.insertBulletList(accentColorInt) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = strings.bulletList, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Numbered list 1.
                IconButton(onClick = { wysiwygState.insertNumberedList() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.FormatListNumbered, contentDescription = strings.numberedList, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Blockquote (Instant visual quote border)
                IconButton(onClick = { wysiwygState.insertQuote(accentColorInt) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.FormatQuote, contentDescription = strings.quote, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Inline / block Code
                IconButton(onClick = { wysiwygState.insertCodeBlock(codeBgColorInt) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Code, contentDescription = strings.code, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Divider line
                IconButton(onClick = { wysiwygState.insertDivider() }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.HorizontalRule, contentDescription = strings.divider, tint = colors.textSecondary, modifier = Modifier.size(17.dp))
                }

                // Attachment
                IconButton(onClick = onAddAttachment, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.AttachFile, contentDescription = strings.addAttachment, tint = colors.accent, modifier = Modifier.size(17.dp))
                }

                // Link / Internal Note Link
                IconButton(onClick = { showLinkDialog = true }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Link, contentDescription = strings.internalLink, tint = colors.accent, modifier = Modifier.size(17.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Autosave status
                Text(
                    text = if (saveStatus == "saving") strings.saving else strings.saved,
                    fontSize = 10.sp,
                    color = if (saveStatus == "saving") colors.accent else colors.textMuted
                )
            }
            }
            }

            // Sub-footer: words, chars, modified
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bgSidebar)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$liveWordCount ${strings.words}   $liveCharCount ${strings.chars}   ${TextFormatUtils.getReadingTime(liveWordCount, strings.minRead)}",
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
                Text(
                    text = "${strings.modified} ${TextFormatUtils.formatDate(note.updatedAt)}",
                    fontSize = 10.sp,
                    color = colors.textMuted
                )
            }
        }
    }

    if (showColorPicker) {
        AlertDialog(
            onDismissRequest = { showColorPicker = false },
            title = { Text(strings.noteColor, color = colors.textPrimary) },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    NoteColorHelper.getPalette(isLight).forEach { hex ->
                        val swatch = Color(android.graphics.Color.parseColor(hex))
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(swatch)
                                .border(if (noteColor.equals(hex, true)) 2.dp else 1.dp, if (noteColor.equals(hex, true)) colors.accent else colors.borderColor, CircleShape)
                                .clickable {
                                    noteColor = hex
                                    onSaveNote(currentNoteState())
                                    showColorPicker = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (noteColor.equals(hex, true)) Icon(Icons.Default.Check, null, tint = NoteColorHelper.getTextColorForBackground(swatch), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showColorPicker = false }) { Text(strings.done) } },
            containerColor = colors.bgElevated
        )
    }

    // Revisions Dialog
    RevisionHistoryDialog(
        isOpen = showRevisionsDialog,
        note = note,
        revisions = revisions,
        onDismiss = { showRevisionsDialog = false },
        onRestoreRevision = onRestoreRevision
    )

    // Attachments Sheet
    AttachmentsSheet(
        isOpen = showAttachmentsSheet,
        attachments = attachments,
        onDismiss = { showAttachmentsSheet = false },
        onAddAttachment = onAddAttachment,
        onDeleteAttachment = onDeleteAttachment
    )

    // Link Dialog (Allows linking to existing note or URL)
    if (showLinkDialog) {
        // Prefill from an existing link or from the current selection so editing is one tap.
        val existingLink = remember { wysiwygState.linkAtSelection() }
        val selectionText = remember { wysiwygState.selectedText() }
        var linkUrl by remember { mutableStateOf(existingLink?.second ?: "") }
        var linkText by remember { mutableStateOf(existingLink?.first ?: selectionText) }
        var linkError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text(strings.linkDialogTitle, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.linkMarkdownHint, fontSize = 10.5.sp, color = colors.textMuted)
                    if (selectionText.isNotBlank()) {
                        Text(
                            text = "«${selectionText.take(60)}»",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.accent
                        )
                    }
                    Text(strings.linkToNotePrompt, fontSize = 11.5.sp, color = colors.textSecondary)

                    // Quick list of other notes to link to
                    if (allNotes.isNotEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().height(140.dp).verticalScroll(rememberScrollState())) {
                            allNotes.filter { it.id != note.id }.take(8).forEach { otherNote ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val noteTitle = otherNote.title.ifBlank { strings.untitledNote }
                                            wysiwygState.insertLink(noteTitle, "note://$noteTitle", accentColorInt)
                                            showLinkDialog = false
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Link, contentDescription = null, tint = colors.accent, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(otherNote.title.ifBlank { strings.untitledNote }, color = colors.textPrimary, fontSize = 12.5.sp)
                                }
                            }
                        }
                        HorizontalDivider(color = colors.borderColor)
                    }

                    OutlinedTextField(
                        value = linkText,
                        onValueChange = { linkText = it },
                        placeholder = { Text(strings.linkLabelField, color = colors.textMuted, fontSize = 12.sp) },
                        isError = linkError && linkUrl.isBlank(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.bgElevated,
                            unfocusedContainerColor = colors.bgElevated,
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.borderColor,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    OutlinedTextField(
                        value = linkUrl,
                        onValueChange = { linkUrl = it; linkError = false },
                        placeholder = { Text(strings.linkUrlField, color = colors.textMuted, fontSize = 12.sp) },
                        isError = linkError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = colors.bgElevated,
                            unfocusedContainerColor = colors.bgElevated,
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.borderColor,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (linkUrl.isBlank()) {
                            linkError = true
                            return@Button
                        }
                        val finalUrl = wysiwygState.normalizeUrl(linkUrl)
                        val finalTitle = linkText.trim().ifBlank {
                            selectionText.ifBlank { existingLink?.first ?: finalUrl }
                        }
                        if (existingLink != null) {
                            val newLabel = linkText.trim().takeIf { it.isNotBlank() && it != existingLink.first }
                            wysiwygState.updateLinkAtSelection(finalUrl, newLabel, accentColorInt)
                        } else {
                            wysiwygState.insertLink(finalTitle, finalUrl, accentColorInt)
                        }
                        onSaveNote(currentNoteState())
                        showLinkDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.bgMain)
                ) {
                    Text(strings.linkApply)
                }
            },
            dismissButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (existingLink != null) {
                        TextButton(onClick = {
                            wysiwygState.removeLinkAtSelection()
                            onSaveNote(currentNoteState())
                            showLinkDialog = false
                        }) {
                            Text(strings.linkRemove, color = colors.danger, fontSize = 12.sp)
                        }
                    }
                    TextButton(onClick = { showLinkDialog = false }) {
                        Text(strings.cancel, color = colors.textSecondary)
                    }
                }
            },
            containerColor = colors.bgElevated
        )
    }

    // Reminder Dialog (offline AlarmManager reminder)
    ReminderDialog(
        isOpen = showReminderDialog,
        initialTime = reminderAt,
        onDismiss = { showReminderDialog = false },
        onConfirm = { time ->
            reminderAt = time
            showReminderDialog = false
            onSaveNote(currentNoteState())
            onSetReminder(note.id, time)
        },
        onRemove = {
            reminderAt = null
            showReminderDialog = false
            onSaveNote(currentNoteState())
            onClearReminder(note.id)
        }
    )

    // Folder Picker Dialog
    if (showFolderMenu) {
        AlertDialog(
            onDismissRequest = { showFolderMenu = false },
            title = { Text(strings.folders, color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = strings.noFolder,
                        color = colors.accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedFolderId = null
                                onSaveNote(currentNoteState())
                                showFolderMenu = false
                            }
                            .padding(vertical = 10.dp)
                    )
                    folders.forEach { f ->
                        Text(
                            text = f.name,
                            color = colors.textPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedFolderId = f.id
                                    onSaveNote(currentNoteState())
                                    showFolderMenu = false
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFolderMenu = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            },
            containerColor = colors.bgElevated
        )
    }

    // Tag assignment dialog
    if (showTagDialog) {
        var currentTags by remember { mutableStateOf(noteTagIds.toSet()) }
        AlertDialog(
            onDismissRequest = { showTagDialog = false },
            title = { Text(strings.assignTags, color = colors.textPrimary) },
            text = {
                if (tags.isEmpty()) {
                    Text(strings.noTagsYet, color = colors.textSecondary)
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        tags.forEach { t ->
                            val isChecked = currentTags.contains(t.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentTags = if (isChecked) currentTags - t.id else currentTags + t.id
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { chk ->
                                        currentTags = if (chk) currentTags + t.id else currentTags - t.id
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = colors.accent,
                                        uncheckedColor = colors.textSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("#${t.name}", color = colors.textPrimary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateNoteTags(note.id, currentTags.toList())
                        showTagDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.bgMain)
                ) {
                    Text(strings.done)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTagDialog = false }) {
                    Text(strings.cancel, color = colors.textSecondary)
                }
            },
            containerColor = colors.bgElevated
        )
    }
}

@Composable
fun EditorToolbarButton(
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalTumbaColors.current
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = colors.bgElevated,
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 11.sp
            )
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
