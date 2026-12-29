package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.automirrored.outlined.ViewList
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
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.ui.draw.clip
import com.example.utils.NoteColorHelper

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
    val s = LocalTumbaStrings.current
    val c = LocalTumbaColors.current
    var query by remember(currentSection, selectedFolder?.id, selectedTag?.id) { mutableStateOf("") }
    var sortOpen by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf<Note?>(null) }
    var coloring by remember { mutableStateOf<Note?>(null) }
    val trash = currentSection == ViewSection.TRASH
    val title = selectedFolder?.name ?: selectedTag?.let { "#${it.name}" } ?: when (currentSection) {
        ViewSection.ARCHIVE -> s.archive
        ViewSection.TRASH -> s.trash
        ViewSection.FAVORITES -> s.favorites
        ViewSection.PINNED -> s.pinned
        ViewSection.UNFILED -> s.noFolder
        else -> s.allNotes
    }
    val folderNames = remember(folders) { folders.associate { it.id to it.name } }
    val tagNames = remember(tags) { tags.associate { it.id to "#${it.name}" } }
    fun info(n: Note) = (listOfNotNull(folderNames[n.folderId]) +
        noteTagsMap[n.id].orEmpty().mapNotNull { tagNames[it] }).joinToString(" · ")
    val filtered = remember(notes, currentSection, selectedFolder, selectedTag, noteTagsMap, query, defaultSort, tags, folders) {
        val eligible = notes.filter { n ->
            when {
                trash -> n.inTrash
                n.inTrash -> false
                currentSection == ViewSection.ARCHIVE -> n.isArchived
                n.isArchived -> false
                currentSection == ViewSection.FAVORITES -> n.isFavorite
                currentSection == ViewSection.PINNED -> n.isPinned
                currentSection == ViewSection.UNFILED -> n.folderId == null
                selectedFolder != null -> n.folderId == selectedFolder.id
                selectedTag != null -> selectedTag.id in noteTagsMap[n.id].orEmpty()
                else -> true
            } && (query.isBlank() || n.title.contains(query,true) || n.content.contains(query,true) || info(n).contains(query,true))
        }
        val sorted = when (defaultSort) {
            "updated-asc" -> eligible.sortedBy { it.updatedAt }
            "created-desc" -> eligible.sortedByDescending { it.createdAt }
            "title-asc" -> eligible.sortedBy { it.title.lowercase() }
            else -> eligible.sortedByDescending { it.updatedAt }
        }
        sorted.sortedByDescending { it.isPinned }
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val grid = isGridView && maxWidth >= 340.dp && LocalDensity.current.fontScale < 1.4f
        Column {
            TopRow(title, onOpenDrawer) {
                IconButton(onOpenSearch) { Icon(Icons.Outlined.Search, s.quickSearch) }
                IconButton(onToggleGridView) { Icon(if (isGridView) Icons.AutoMirrored.Outlined.ViewList else Icons.Outlined.GridView,
                    if (isGridView) s.listView else s.gridView) }
            }
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(query, { query = it }, Modifier.weight(1f).testTag("filter_notes_input"),
                    placeholder = { Text(s.filterNotes, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    singleLine = true, shape = CircleShape, trailingIcon = {
                        if (query.isNotEmpty()) IconButton({ query = "" }) { Icon(Icons.Outlined.Close, s.clear) }
                    })
                Box {
                    IconButton({ sortOpen = true }) { Icon(Icons.AutoMirrored.Outlined.Sort, s.sortTitleAz) }
                    DropdownMenu(sortOpen, { sortOpen = false }) {
                        listOf("updated-desc" to s.sortModifiedNewest, "updated-asc" to s.sortModifiedOldest,
                            "created-desc" to s.sortCreatedNewest, "title-asc" to s.sortTitleAz).forEach { (id, label) ->
                            DropdownMenuItem(text = { Text(label) }, trailingIcon = {
                                if (defaultSort == id) Icon(Icons.Outlined.Check, null)
                            }, onClick = { sortOpen = false; onChangeDefaultSort(id) })
                        }
                    }
                }
            }
            LazyVerticalGrid(if (grid) GridCells.Adaptive(150.dp) else GridCells.Fixed(1),
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(if (grid) 10.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(s.noteCount(filtered.size), Modifier.weight(1f).padding(vertical = 8.dp), color = c.textSecondary)
                        if (trash && notes.any { it.inTrash }) TextButton(onClick = onEmptyTrash) { Text(s.emptyTrash, color = c.danger) }
                    }
                }
                if (filtered.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                    EmptyHint(if (query.isBlank()) s.noNotesYet else s.noNotesFound)
                }
                items(filtered, key = { it.id }) { n ->
                    NoteRow(n, { onSelectNote(n.id) }, info(n), isCompactMode, grid) { close ->
                        if (trash) {
                            Action(s.restoreNote, Icons.Outlined.Restore) { close(); onRestoreNote(n.id) }
                            Action(s.deleteForever, Icons.Outlined.DeleteForever, true) { close(); onPermanentDeleteNote(n) }
                        } else {
                            Action(if (n.isPinned) s.unpin else s.pinToTop, Icons.Outlined.PushPin) { close(); onTogglePin(n.id) }
                            Action(s.favorites, if (n.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder) { close(); onToggleFavorite(n.id) }
                            Action(s.moveToFolder, Icons.Outlined.Folder) { close(); moving = n }
                            Action(s.duplicateNote, Icons.Outlined.ContentCopy) { close(); onDuplicateNote(n) }
                            Action(s.noteColor, Icons.Outlined.Palette) { close(); coloring = n }
                            Action(if (n.isArchived) s.unarchive else s.archiveNote, Icons.Outlined.Archive) {
                                close()
                                if (n.isArchived) onUnarchiveNote(n.id) else onArchiveNote(n.id)
                            }
                            Action(s.moveToTrash, Icons.Outlined.Delete, true) { close(); onTrashNote(n.id) }
                        }
                    }
                }
            }
        }
        if (!trash) NewNoteButton(onNewNote)
    }
    moving?.let { n -> MoveFolderDialog(true, n.folderId, folders, { onMoveNoteToFolder(n.id, it); moving = null }, { moving = null }) }
    coloring?.let { n ->
        AlertDialog(onDismissRequest = { coloring = null }, title = { Text(s.noteColor) }, text = {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NoteColorHelper.getPalette(c.isLight).forEach { hex ->
                    val tone = Color(android.graphics.Color.parseColor(hex))
                    Box(Modifier.size(48.dp).clip(CircleShape).background(tone).border(1.dp, c.textSecondary, CircleShape)
                        .clickable(onClickLabel = hex) { onUpdateNoteColor(n.id,hex); coloring = null }, contentAlignment = Alignment.Center) {
                        if (hex == n.color) Icon(Icons.Outlined.Check, null)
                    }
                }
            }
        }, confirmButton = { TextButton({ coloring = null }) { Text(s.cancel) } })
    }
}
