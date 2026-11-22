package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.example.utils.NoteColorHelper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Folder
import com.example.data.model.Note
import com.example.data.model.Tag
import com.example.data.model.ViewSection
import com.example.ui.theme.LocalTumbaColors
import com.example.ui.theme.LocalTumbaStrings
import com.example.ui.theme.TumbaSans
import com.example.ui.theme.TumbaSerif
import com.example.utils.TextFormatUtils
import java.io.File

// Google Keep style graphite tones
val NOTE_GRAPHITE_COLORS = listOf(
    "#202124", // Default Dark Graphite
    "#262A33", // Slate Blue Tint
    "#232F2A", // Forest Pine
    "#33242A", // Muted Wine
    "#332B21", // Warm Bronze
    "#292535", // Deep Iris
    "#203033", // Dark Teal
    "#2A2B2E"  // Charcoal Titanium
)

@Composable
fun NoteListScreen(
    currentSection: ViewSection,
    selectedFolder: Folder?,
    selectedTag: Tag?,
    notes: List<Note>,
    folders: List<Folder>,
    tags: List<Tag>,
    noteTagsMap: Map<String, List<String>>,
    activeNoteId: String?,
    isCompactMode: Boolean,
    isGridView: Boolean,
    profileNickname: String,
    profileAvatarPath: String?,
    onSelectNote: (String) -> Unit,
    onNewNote: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onUpdateNoteColor: (noteId: String, color: String) -> Unit,
    onMoveNoteToFolder: (noteId: String, folderId: String?) -> Unit,
    onDuplicateNote: (Note) -> Unit,
    onArchiveNote: (String) -> Unit,
    onUnarchiveNote: (String) -> Unit,
    onTrashNote: (String) -> Unit,
    onRestoreNote: (String) -> Unit,
    onPermanentDeleteNote: (Note) -> Unit,
    onEmptyTrash: () -> Unit,
    onToggleGridView: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    defaultSort: String = "updated-desc",
    onChangeDefaultSort: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var sortBy by remember(defaultSort) { mutableStateOf(defaultSort) }
    var showSortMenu by remember { mutableStateOf(false) }

    // Applies the chosen order and remembers it as the profile default
    fun applySort(order: String) {
        sortBy = order
        onChangeDefaultSort(order)
        showSortMenu = false
    }

    // Dialog state for moving note to folder
    var noteToMoveFolder by remember { mutableStateOf<Note?>(null) }

    val folderMap = remember(folders) { folders.associateBy { it.id } }
    val tagMap = remember(tags) { tags.associateBy { it.id } }

    val isTrashSection = currentSection == ViewSection.TRASH
    val isArchiveSection = currentSection == ViewSection.ARCHIVE

    // Title and Subtitle based on active view
    val activeNoteCount = remember(notes) { notes.count { !it.inTrash && !it.isArchived } }
    val (title, subtitle) = remember(currentSection, selectedFolder, selectedTag, strings, activeNoteCount) {
        when {
            selectedFolder != null -> selectedFolder.name to (selectedFolder.description.ifBlank { strings.folders })
            selectedTag != null -> "#${selectedTag.name}" to strings.tags
            currentSection == ViewSection.ARCHIVE -> strings.archive to strings.metricPreserved
            currentSection == ViewSection.TRASH -> strings.trash to strings.metricInBin
            else -> strings.allNotes to "$activeNoteCount ${strings.notesCountSuffix}"
        }
    }

    // Base filtering
    val baseFilteredNotes = remember(notes, currentSection, selectedFolder, selectedTag, noteTagsMap) {
        notes.filter { note ->
            when {
                isTrashSection -> note.inTrash
                note.inTrash -> false
                isArchiveSection -> note.isArchived
                note.isArchived -> false
                selectedFolder != null -> note.folderId == selectedFolder.id
                selectedTag != null -> (noteTagsMap[note.id] ?: emptyList()).contains(selectedTag.id)
                else -> true
            }
        }
    }

    // Search and sort
    val searchFilteredNotes = remember(baseFilteredNotes, searchQuery, sortBy) {
        val q = searchQuery.trim().lowercase()
        val list = if (q.isBlank()) {
            baseFilteredNotes
        } else {
            baseFilteredNotes.filter { n ->
                n.title.lowercase().contains(q) || n.content.lowercase().contains(q)
            }
        }

        list.sortedWith { a, b ->
            if (!isTrashSection && !isArchiveSection) {
                if (a.isPinned && !b.isPinned) return@sortedWith -1
                if (!a.isPinned && b.isPinned) return@sortedWith 1
            }
            when (sortBy) {
                "updated-asc" -> a.updatedAt.compareTo(b.updatedAt)
                "created-desc" -> b.createdAt.compareTo(a.createdAt)
                "title-asc" -> a.title.compareTo(b.title, ignoreCase = true)
                else -> b.updatedAt.compareTo(a.updatedAt)
            }
        }
    }

    val (pinnedNotes, regularNotes) = remember(searchFilteredNotes, isTrashSection, isArchiveSection) {
        if (isTrashSection || isArchiveSection) {
            emptyList<Note>() to searchFilteredNotes
        } else {
            searchFilteredNotes.partition { it.isPinned }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgMain)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: Navigation Drawer, Title, Grid/List toggle, User Avatar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bgSidebar)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("notes_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                fontSize = 10.sp,
                                color = colors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // User Avatar Button
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.bgElevated)
                            .border(1.dp, colors.accent.copy(alpha = 0.6f), CircleShape)
                            .clickable(onClick = onOpenProfile)
                            .testTag("user_avatar_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        val avatarFile = profileAvatarPath?.let { File(it) }
                        if (avatarFile != null && avatarFile.exists()) {
                            AsyncImage(
                                model = avatarFile,
                                contentDescription = "Profile Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            val initial = profileNickname.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "U"
                            Text(
                                text = initial,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.borderColor, thickness = 0.8.dp)

            // Modern Google Keep-Style Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bgSidebar)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.bgElevated)
                        .border(1.dp, colors.borderColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = colors.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(colors.accent),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = strings.filterNotes,
                                    fontSize = 12.5.sp,
                                    color = colors.textMuted
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("filter_notes_input")
                    )

                    // Clear button when query is present
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Advanced Search Modal Button
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("top_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Advanced Search",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Sort menu button
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("sort_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Sort,
                                contentDescription = "Sort",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false },
                            modifier = Modifier.background(colors.bgElevated)
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.sortModifiedNewest, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = { applySort("updated-desc") }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.sortModifiedOldest, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = { applySort("updated-asc") }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.sortCreatedNewest, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = { applySort("created-desc") }
                            )
                            DropdownMenuItem(
                                text = { Text(strings.sortTitleAz, fontSize = 12.sp, color = colors.textPrimary) },
                                onClick = { applySort("title-asc") }
                            )
                        }
                    }
                }
            }

            // Active Search Filter indicator row
            if (searchQuery.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.bgSidebar)
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${searchFilteredNotes.size} ${strings.resultsSuffix}",
                        fontSize = 11.sp,
                        color = colors.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = strings.clearHistory,
                        fontSize = 11.sp,
                        color = colors.accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { searchQuery = "" }
                    )
                }
            }

            // Trash actions: permanent deletion lives here so it is reachable from the UI
            if (isTrashSection && baseFilteredNotes.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.bgSidebar)
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.emptyTrash,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.danger,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onEmptyTrash)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("empty_trash_button")
                    )
                }
            }

            HorizontalDivider(color = colors.borderColor, thickness = 0.8.dp)

            // Content: Empty State, OR Grid / List of Notes
            if (searchFilteredNotes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = colors.textMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.noNotesFound,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.textSecondary
                        )
                        Text(
                            text = if (searchQuery.isNotBlank()) strings.tryAnotherKeyword else strings.tapToCreateFirstNote,
                            fontSize = 12.sp,
                            color = colors.textMuted,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        if (!isTrashSection && searchQuery.isBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onNewNote,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.accent,
                                    contentColor = colors.bgMain
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("create_first_note_button")
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.createNote, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // 1-Column List View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 90.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    if (pinnedNotes.isNotEmpty()) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.pinned,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.textMuted,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                        items(pinnedNotes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                isCompactMode = isCompactMode,
                                isTrashSection = isTrashSection,
                                folder = note.folderId?.let { folderMap[it] },
                                tags = (noteTagsMap[note.id] ?: emptyList()).mapNotNull { tagMap[it] },
                                onSelectNote = { onSelectNote(note.id) },
                                onToggleFavorite = { onToggleFavorite(note.id) },
                                onTogglePin = { onTogglePin(note.id) },
                                onSelectColor = { c -> onUpdateNoteColor(note.id, c) },
                                onOpenMoveFolder = { noteToMoveFolder = note },
                                onDuplicateNote = { onDuplicateNote(note) },
                                onArchiveNote = { onArchiveNote(note.id) },
                                onUnarchiveNote = { onUnarchiveNote(note.id) },
                                onTrashNote = { onTrashNote(note.id) },
                                onRestoreNote = { onRestoreNote(note.id) },
                                onPermanentDeleteNote = { onPermanentDeleteNote(note) }
                            )
                        }
                    }

                    if (regularNotes.isNotEmpty()) {
                        if (pinnedNotes.isNotEmpty()) {
                            item {
                                Text(
                                    text = strings.allNotesUpper,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.textMuted,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                                )
                            }
                        }
                        items(regularNotes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                isCompactMode = isCompactMode,
                                isTrashSection = isTrashSection,
                                folder = note.folderId?.let { folderMap[it] },
                                tags = (noteTagsMap[note.id] ?: emptyList()).mapNotNull { tagMap[it] },
                                onSelectNote = { onSelectNote(note.id) },
                                onToggleFavorite = { onToggleFavorite(note.id) },
                                onTogglePin = { onTogglePin(note.id) },
                                onSelectColor = { c -> onUpdateNoteColor(note.id, c) },
                                onOpenMoveFolder = { noteToMoveFolder = note },
                                onDuplicateNote = { onDuplicateNote(note) },
                                onArchiveNote = { onArchiveNote(note.id) },
                                onUnarchiveNote = { onUnarchiveNote(note.id) },
                                onTrashNote = { onTrashNote(note.id) },
                                onRestoreNote = { onRestoreNote(note.id) },
                                onPermanentDeleteNote = { onPermanentDeleteNote(note) }
                            )
                        }
                    }
                }
            }
        }

        // Flat, single-tone action button
        if (!isTrashSection) {
            val fabShape = RoundedCornerShape(18.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(22.dp)
                    .size(56.dp)
                    .clip(fabShape)
                    .background(colors.accent)
                    .clickable(onClick = onNewNote)
                    .testTag("notes_fab_new_note"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = strings.newNote,
                    tint = colors.bgMain,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }

    // Move to Folder Dialog
    MoveFolderDialog(
        isOpen = noteToMoveFolder != null,
        currentFolderId = noteToMoveFolder?.folderId,
        folders = folders,
        onSelectFolder = { fId ->
            noteToMoveFolder?.let { n ->
                onMoveNoteToFolder(n.id, fId)
            }
            noteToMoveFolder = null
        },
        onClose = { noteToMoveFolder = null }
    )
}

@Composable
private fun NoteCard(
    note: Note,
    isCompactMode: Boolean,
    isTrashSection: Boolean,
    folder: Folder?,
    tags: List<Tag>,
    onSelectNote: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePin: () -> Unit,
    onSelectColor: (String) -> Unit,
    onOpenMoveFolder: () -> Unit,
    onDuplicateNote: () -> Unit,
    onArchiveNote: () -> Unit,
    onUnarchiveNote: () -> Unit,
    onTrashNote: () -> Unit,
    onRestoreNote: () -> Unit,
    onPermanentDeleteNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    var showMenu by remember { mutableStateOf(false) }

    val preview = remember(note.content) {
        TextFormatUtils.toPreviewText(note.content, if (isCompactMode) 1 else 2)
    }
    val dotColor = remember(note.color) {
        val parsed = runCatching { Color(android.graphics.Color.parseColor(note.color)) }.getOrNull()
        if (parsed == null || note.color.equals("#202124", true) || note.color.equals("#FFFFFF", true)) {
            colors.accent
        } else {
            parsed
        }
    }
    val reminderArmed = (note.reminderAt ?: 0L) > System.currentTimeMillis()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectNote)
            .padding(start = 12.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp, end = 12.dp)
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(11.dp)
                            .padding(end = 4.dp)
                    )
                }
                Text(
                    text = note.title.ifBlank { strings.untitledNote },
                    fontFamily = TumbaSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    lineHeight = 21.sp,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (preview.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = preview,
                    fontFamily = TumbaSans,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = colors.textSecondary,
                    maxLines = if (isCompactMode) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (reminderArmed) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = TextFormatUtils.formatDate(note.updatedAt),
                    fontFamily = TumbaSans,
                    fontSize = 10.5.sp,
                    color = colors.textMuted
                )
                if (folder != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "·",
                        fontFamily = TumbaSans,
                        fontSize = 10.5.sp,
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = folder.name,
                        fontFamily = TumbaSans,
                        fontSize = 10.5.sp,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                tags.firstOrNull()?.let { tag ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "·",
                        fontFamily = TumbaSans,
                        fontSize = 10.5.sp,
                        color = colors.textMuted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "#${tag.name}",
                        fontFamily = TumbaSans,
                        fontSize = 10.5.sp,
                        color = colors.textMuted,
                        maxLines = 1
                    )
                }
            }
        }

        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier
                    .size(34.dp)
                    .testTag("note_menu_${note.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Options",
                    tint = colors.textMuted,
                    modifier = Modifier.size(17.dp)
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.background(colors.bgElevated)
            ) {
                if (isTrashSection) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.Restore, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp)) },
                        text = { Text(strings.restoreNote, fontFamily = TumbaSans, fontSize = 12.5.sp, color = colors.textPrimary) },
                        onClick = {
                            onRestoreNote()
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.DeleteForever, null, tint = colors.danger, modifier = Modifier.size(16.dp)) },
                        text = { Text(strings.deleteForever, fontFamily = TumbaSans, fontSize = 12.5.sp, color = colors.danger) },
                        onClick = {
                            onPermanentDeleteNote()
                            showMenu = false
                        }
                    )
                } else {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.PushPin, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp)) },
                        text = {
                            Text(
                                if (note.isPinned) strings.unpin else strings.pinToTop,
                                fontFamily = TumbaSans,
                                fontSize = 12.5.sp,
                                color = colors.textPrimary
                            )
                        },
                        onClick = {
                            onTogglePin()
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.DriveFileMove, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp)) },
                        text = { Text(strings.moveToFolder, fontFamily = TumbaSans, fontSize = 12.5.sp, color = colors.textPrimary) },
                        onClick = {
                            onOpenMoveFolder()
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.ContentCopy, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp)) },
                        text = { Text(strings.duplicate, fontFamily = TumbaSans, fontSize = 12.5.sp, color = colors.textPrimary) },
                        onClick = {
                            onDuplicateNote()
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.Archive, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp)) },
                        text = {
                            Text(
                                if (note.isArchived) strings.unarchive else strings.archiveNote,
                                fontFamily = TumbaSans,
                                fontSize = 12.5.sp,
                                color = colors.textPrimary
                            )
                        },
                        onClick = {
                            if (note.isArchived) onUnarchiveNote() else onArchiveNote()
                            showMenu = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Default.Delete, null, tint = colors.danger, modifier = Modifier.size(16.dp)) },
                        text = { Text(strings.moveToTrash, fontFamily = TumbaSans, fontSize = 12.5.sp, color = colors.danger) },
                        onClick = {
                            onTrashNote()
                            showMenu = false
                        }
                    )
                }

                // Note colour: a single quiet row of dots replaces the old palette dialog.
                val palette = NoteColorHelper.getPalette(colors.isLight)
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            palette.take(6).forEach { hex ->
                                val selected = note.color.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(colors.bgElevated))
                                        .border(
                                            width = if (selected) 2.dp else 0.8.dp,
                                            color = if (selected) colors.accent else colors.borderColor,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onSelectColor(hex)
                                            showMenu = false
                                        }
                                )
                            }
                        }
                    },
                    onClick = {}
                )
            }
        }
    }
}
