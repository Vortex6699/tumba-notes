package com.example.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.theme.local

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
import androidx.compose.material3.OutlinedButton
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
    var draftContent by remember(note.id) { mutableStateOf(note.content) }
    var readMode by remember(note.id) { mutableStateOf(false) }
    val density = LocalDensity.current
    val keyboard = WindowInsets.ime.getBottom(density) > 0
    val compactHeader = keyboard && (showSmallViewport() || density.fontScale > 1.25f)
    var noteColor by remember(note.id) { mutableStateOf(note.color) }
    var selectedFolderId by remember(note.id) { mutableStateOf(note.folderId) }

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
    val codeBgColorInt = android.graphics.Color.parseColor("#292929")

    fun currentNoteState(): Note {
        // null means the editor view has not attached yet, so the stored content is still
        // authoritative. A blank string is a real value: the user may have emptied the note.
        val currentContent = draftContent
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
        if (currentNoteState() != note) onSaveNote(currentNoteState())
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
    val noteSurfaceColor = NoteColorHelper.getEffectiveNoteBg(noteColor, isLight, colors.bgMain)
    val editorTextColor = colors.textPrimary
    val editorSecondaryTextColor = colors.textSecondary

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
        // Keep navigation and frequently used actions within reach.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = if (compactHeader) 0.dp else 6.dp),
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
                            .size(48.dp)
                            .testTag("editor_pin_button")
                    ) {
                        Icon(
                            imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (note.isPinned) strings.unpin else strings.pinToTop,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // Favorite Star
                    IconButton(
                        onClick = { onToggleFavorite(note.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (note.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = strings.favorites,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    // More Menu
                    Box {
                        IconButton(
                            onClick = { showMoreMenu = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = strings.moreActions,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            modifier = Modifier.background(colors.bgElevated)
                        ) {
                            Action(strings.assignTags, Icons.Outlined.LocalOffer) { showMoreMenu = false; showTagDialog = true }
                            Action(if (readMode) strings.editMode else strings.readingMode,
                                if (readMode) Icons.Outlined.Edit else Icons.AutoMirrored.Outlined.MenuBook) {
                                showMoreMenu = false
                                readMode = !readMode
                                wysiwygState.editText?.clearFocus()
                            }
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Palette, null, tint = colors.accent, modifier = Modifier.size(16.dp)) },
                                text = { Text(strings.noteColor, fontSize = 14.sp, color = colors.textPrimary) },
                                onClick = { showMoreMenu = false; showColorPicker = true }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.NotificationsNone, null, tint = colors.accent, modifier = Modifier.size(16.dp)) },
                                text = { Text(if (reminderAt == null) strings.reminderAdd else strings.reminderEdit, fontSize = 14.sp, color = colors.textPrimary) },
                                onClick = { showMoreMenu = false; showReminderDialog = true }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.History, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.historyRevisions, fontSize = 14.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    showRevisionsDialog = true
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.AttachFile, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                },
                                text = { Text("${strings.attachments} (${attachments.size})", fontSize = 14.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    showAttachmentsSheet = true
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.Share, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.shareNoteText, fontSize = 14.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    val currentText = draftContent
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
                                text = { Text(strings.duplicateNote, fontSize = 14.sp, color = colors.textPrimary) },
                                onClick = {
                                    showMoreMenu = false
                                    onDuplicateNote(currentNoteState())
                                }
                            )

                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Default.Archive, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                                },
                                text = { Text(strings.archiveNote, fontSize = 14.sp, color = colors.textPrimary) },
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


            // Image Attachments Carousel at Top of Note (if any images attached)
            val imageAttachments = remember(attachments) {
                attachments.filter { it.mimeType.startsWith("image/") }
            }
        if (imageAttachments.isNotEmpty() && !keyboard && !showSmallViewport()) {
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
        if (!compactHeader || !showFormatBar) Column(
                modifier = Modifier
                    .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = if (keyboard) 0.dp else 12.dp, bottom = 8.dp)
            ) {
                BasicTextField(
                    value = title,
                readOnly = readMode,
                onValueChange = { newTitle ->
                    title = newTitle
                    onSaveNote(currentNoteState())
                    },
                    textStyle = TextStyle(
                        color = editorTextColor,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp,
                        letterSpacing = (-0.3).sp
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    singleLine = false,
                maxLines = if (keyboard) 1 else 3,
                    decorationBox = { innerTextField ->
                        if (title.isEmpty()) {
                            Text(
                                text = strings.untitledPlaceholder,
                                style = TextStyle(
                                    color = editorSecondaryTextColor.copy(alpha = 0.55f),
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                                    fontSize = 27.sp,
                                    fontWeight = FontWeight.Bold,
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

        if (!keyboard) Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { showFolderMenu = true }, shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.heightIn(min = 48.dp), contentPadding = PaddingValues(horizontal = 6.dp)) {
                    Icon(Icons.Outlined.Folder, null, Modifier.size(20.dp))
                    Text(currentFolder?.name ?: strings.noFolder, Modifier.padding(horizontal = 6.dp).widthIn(max = 160.dp),
                        fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp))
                }
                assignedTags.forEachIndexed { index, tag ->
                    OutlinedButton(onClick = { onUpdateNoteTags(note.id, noteTagIds - tag.id) },
                        shape = RoundedCornerShape(10.dp), modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)) {
                        if (index == 0) Icon(Icons.Outlined.LocalOffer, null, Modifier.size(18.dp))
                        Text(tag.name, Modifier.padding(horizontal = 6.dp).widthIn(max = 160.dp),
                            fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Outlined.Close, strings.deleteTag, Modifier.size(16.dp))
                    }
                }
            }
            IconButton({ showTagDialog = true }) { Icon(Icons.Outlined.NewLabel, strings.assignTags) }
        }

            // Pure WYSIWYG Editor Body: Directly shows bold, headers, checkboxes, lists & quotes!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = if (keyboard) 4.dp else 18.dp, bottom = 4.dp)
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
                    readOnly = readMode,
                        fontFamilyStyle = settings.editorFontFamily,
                        placeholderText = strings.editorPlaceholder,
                        overrideTextColor = editorTextColor,
                        overrideMutedColor = editorSecondaryTextColor,
                        onContentChanged = { updatedContent ->
                            liveWordCount = TextFormatUtils.getWordCount(updatedContent)
                            liveCharCount = TextFormatUtils.getCharCount(updatedContent)
                        draftContent = updatedContent
                        onSaveNote(currentNoteState())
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
            visible = showFormatBar && !readMode,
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
                IconButton(onClick = { wysiwygState.undo() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = strings.undo, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }
                IconButton(onClick = { wysiwygState.redo() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = strings.redo, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                Box(modifier = Modifier.width(1.dp).height(18.dp).background(colors.borderColor))

                // Bold (Instant visual bold)
                IconButton(onClick = { wysiwygState.toggleBold() }, modifier = Modifier.size(48.dp).testTag("toolbar_bold_button")) {
                    Icon(Icons.Default.FormatBold, contentDescription = strings.bold, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Italic (Instant visual italic)
                IconButton(onClick = { wysiwygState.toggleItalic() }, modifier = Modifier.size(48.dp).testTag("toolbar_italic_button")) {
                    Icon(Icons.Default.FormatItalic, contentDescription = strings.italic, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                IconButton(onClick = { wysiwygState.toggleUnderline() }, modifier = Modifier.size(48.dp).testTag("toolbar_underline_button")) {
                    Icon(Icons.Default.FormatUnderlined, contentDescription = strings.underline, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Strikethrough
                IconButton(onClick = { wysiwygState.toggleStrikethrough() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.FormatStrikethrough, contentDescription = strings.strikethrough, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                Box(modifier = Modifier.width(1.dp).height(18.dp).background(colors.borderColor))

                // Heading 1 (Instant visual large heading)
                EditorToolbarButton(label = "H1") { wysiwygState.applyHeading(1) }

                // Heading 2 (Instant visual medium heading)
                EditorToolbarButton(label = "H2") { wysiwygState.applyHeading(2) }

                Box(modifier = Modifier.width(1.dp).height(18.dp).background(colors.borderColor))

                // Interactive Checklist [ ] / ☐
                IconButton(onClick = { wysiwygState.toggleChecklist(mutedColorInt) }, modifier = Modifier.size(48.dp).testTag("toolbar_checklist_button")) {
                    Icon(Icons.Default.CheckBox, contentDescription = strings.checklist, tint = colors.accent, modifier = Modifier.size(21.dp))
                }

                // Bullet list •
                IconButton(onClick = { wysiwygState.insertBulletList(accentColorInt) }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.AutoMirrored.Filled.FormatListBulleted, contentDescription = strings.bulletList, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Numbered list 1.
                IconButton(onClick = { wysiwygState.insertNumberedList() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.FormatListNumbered, contentDescription = strings.numberedList, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Blockquote (Instant visual quote border)
                IconButton(onClick = { wysiwygState.insertQuote(accentColorInt) }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.FormatQuote, contentDescription = strings.quote, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Inline / block Code
                IconButton(onClick = { wysiwygState.insertCodeBlock(codeBgColorInt) }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Code, contentDescription = strings.code, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Divider line
                IconButton(onClick = { wysiwygState.insertDivider() }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.HorizontalRule, contentDescription = strings.divider, tint = colors.textSecondary, modifier = Modifier.size(21.dp))
                }

                // Attachment
                IconButton(onClick = onAddAttachment, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.AttachFile, contentDescription = strings.addAttachment, tint = colors.accent, modifier = Modifier.size(21.dp))
                }

                // Link / Internal Note Link
                IconButton(onClick = { showLinkDialog = true }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Link, contentDescription = strings.internalLink, tint = colors.accent, modifier = Modifier.size(21.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

            }
            }
            }

        if (!compactHeader || saveStatus == "error") Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            if (saveStatus != "saved") Text(if (saveStatus == "error") strings.saveError else strings.saving,
                color = if (saveStatus == "error") colors.danger else colors.textSecondary)
            Text("$liveWordCount ${strings.words}", fontSize = 14.sp, color = colors.textSecondary)
            Text("$liveCharCount ${strings.chars}  ·  ${TextFormatUtils.getReadingTime(liveWordCount, strings.minRead)}",
                fontSize = 12.sp, color = colors.textMuted)
            Text("${strings.modified} ${TextFormatUtils.formatDate(note.updatedAt)}", fontSize = 12.sp, color = colors.textMuted)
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
                            modifier = Modifier.size(48.dp).clip(CircleShape).background(swatch)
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
        onRestoreRevision = { rev ->
            title = rev.title
            draftContent = rev.content
            wysiwygState.setContent(rev.content, primaryTextColorInt, accentColorInt, mutedColorInt, codeBgColorInt, density.density)
            liveWordCount = TextFormatUtils.getWordCount(rev.content)
            liveCharCount = TextFormatUtils.getCharCount(rev.content)
            onRestoreRevision(rev)
        }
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
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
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

    MoveFolderDialog(showFolderMenu, selectedFolderId, folders, { folderId ->
        selectedFolderId = folderId
        onSaveNote(currentNoteState())
        showFolderMenu = false
    }, { showFolderMenu = false })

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
                    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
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
    TextButton(onClick = onClick, modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp)) {
        Text(label, fontSize = 14.sp, color = colors.textPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun showSmallViewport(): Boolean =
    androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp < 650
