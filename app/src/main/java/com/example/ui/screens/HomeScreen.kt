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

import androidx.compose.ui.draw.clip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun TopRow(title: String, onMenu: () -> Unit, actions: @Composable RowScope.() -> Unit) {
    val s = LocalTumbaStrings.current
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onMenu, modifier = Modifier.testTag("home_menu_button")) {
            Icon(Icons.Outlined.Menu, s.local("Меню", "Menu", "Меню"), Modifier.size(26.dp))
        }
        Text(title, Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 22.sp,
            lineHeight = 26.sp, fontWeight = FontWeight.Black, maxLines = 2, overflow = TextOverflow.Ellipsis)
        actions()
    }
}

@Composable
internal fun SectionRow(title: String, actions: @Composable RowScope.() -> Unit = {}) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
        actions()
    }
}

@Composable
internal fun EmptyHint(text: String, action: String? = null, onClick: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp).border(1.dp, LocalTumbaColors.current.border,
        RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text, color = LocalTumbaColors.current.textSecondary)
        if (action != null && onClick != null) OutlinedButton(onClick, Modifier.heightIn(min = 48.dp)) { Text(action) }
    }
}

@Composable
internal fun BoxScope.NewNoteButton(onClick: () -> Unit) {
    FloatingActionButton(onClick, Modifier.align(Alignment.BottomEnd).padding(16.dp).size(56.dp)
        .testTag("home_fab_new_note"), shape = CircleShape, containerColor = LocalTumbaColors.current.accent,
        contentColor = LocalTumbaColors.current.bgMain,
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp)) {
        Icon(Icons.Outlined.Add, LocalTumbaStrings.current.newNote, Modifier.size(32.dp))
    }
}

@Composable
internal fun Action(label: String, icon: ImageVector, danger: Boolean = false, onClick: () -> Unit) {
    val tint = if (danger) LocalTumbaColors.current.danger else LocalTumbaColors.current.textPrimary
    DropdownMenuItem(text = { Text(label, color = tint) }, leadingIcon = { Icon(icon, null, tint = tint) },
        onClick = onClick)
}

@Composable
internal fun NoteRow(note: Note, onSelect: () -> Unit, details: String = "", compact: Boolean = false,
                     card: Boolean = false, actions: @Composable (() -> Unit) -> Unit) {
    val s = LocalTumbaStrings.current
    val c = LocalTumbaColors.current
    var expanded by remember(note.id) { mutableStateOf(false) }
    val date = remember(note.updatedAt, s) {
        SimpleDateFormat("d MMM", Locale.forLanguageTag(s.local("uk", "en", "ru"))).format(Date(note.updatedAt))
    }
    val preview = remember(note.content) { TextFormatUtils.toPreviewText(note.content.take(600), 2) }
    val shape = RoundedCornerShape(18.dp)
    val bg = com.example.utils.NoteColorHelper.getEffectiveNoteBg(note.color, c.isLight, c.bgCard)
    Column(if (card) Modifier.clip(shape).background(bg).border(1.dp,c.border,shape) else Modifier) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onSelect)
            .padding(start = if (card) 12.dp else 2.dp, top = if (compact) 4.dp else 8.dp, bottom = if (compact) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            if (!card) {
                Icon(Icons.Outlined.Description, null, Modifier.size(27.dp))
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned) Icon(Icons.Filled.PushPin, s.pinned, Modifier.size(16.dp))
                    if (note.isFavorite) Icon(Icons.Filled.Star, s.favorites, Modifier.size(16.dp))
                    if (note.reminderAt != null) Icon(Icons.Outlined.Notifications, s.reminders, Modifier.size(16.dp))
                    Text(note.title.ifBlank { s.untitledNote }, Modifier.weight(1f), maxLines = if (card) 2 else 1,
                        overflow = TextOverflow.Ellipsis, fontSize = 17.sp, lineHeight = 21.sp, fontWeight = FontWeight.Bold)
                }
                if (preview.isNotBlank() && !card) Text(preview, color = c.textSecondary,
                    fontSize = 14.sp, lineHeight = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!card && details.isNotBlank() && !compact) Text(details, color = c.textSecondary,
                    fontSize = 12.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box {
                Column(Modifier.widthIn(min = 48.dp, max = 84.dp).heightIn(min = 48.dp)
                    .clickable { expanded = true }.testTag("home_note_menu_${note.id}"),
                    horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
                    if (!card) Text(date, fontSize = 13.sp, lineHeight = 18.sp, color = c.textSecondary)
                    Icon(Icons.Outlined.MoreHoriz, s.moreActions, Modifier.size(22.dp), tint = c.textSecondary)
                }
                DropdownMenu(expanded, { expanded = false }) { actions { expanded = false } }
            }
        }
        if (card) Column(Modifier.fillMaxWidth().clickable(onClick = onSelect).padding(12.dp, 0.dp, 12.dp, 12.dp)) {
            if (preview.isNotBlank()) Text(preview, maxLines = if (compact) 1 else 3, overflow = TextOverflow.Ellipsis)
            if (details.isNotBlank()) Text(details, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(date, color = c.textSecondary, fontSize = 13.sp)
        } else HorizontalDivider(color = c.border)
    }
}

@Composable
fun HomeScreen(
    notes: List<Note>, folders: List<Folder>, folderSort: String,
    onSelectNote: (String) -> Unit, onSelectFolder: (String) -> Unit,
    onOpenFolders: () -> Unit, onOpenAllNotes: () -> Unit,
    onNewNote: () -> Unit, onNewFolder: () -> Unit,
    onEditFolder: (Folder) -> Unit, onDeleteFolder: (Folder) -> Unit, onPinFolder: (Folder) -> Unit,
    onSortFolders: (String) -> Unit, onMove: (String, String?) -> Unit,
    onToggleFavorite: (String) -> Unit, onTogglePin: (String) -> Unit,
    onArchiveNote: (String) -> Unit, onTrashNote: (String) -> Unit,
    onOpenSearch: () -> Unit, onOpenDrawer: () -> Unit
) {
    val s = LocalTumbaStrings.current
    val active = remember(notes) { notes.filterNot { it.inTrash || it.isArchived }.sortedByDescending { it.updatedAt } }
    val counts = remember(active) { active.groupingBy { it.folderId }.eachCount() }
    val shortlist = remember(folders, folderSort, counts) {
        folders.sortedWith(folderOrder(folderSort, counts)).take(4)
    }
    var moving by remember { mutableStateOf<Note?>(null) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cols = if (maxWidth < 340.dp || LocalDensity.current.fontScale > 1.35f) 1 else 2
        val rows = shortlist.take(cols * 2).chunked(cols)
        Column {
            TopRow("TUMBA NOTES", onOpenDrawer) {
                IconButton(onOpenSearch, Modifier.testTag("home_search_button")) {
                    Icon(Icons.Outlined.Search, s.quickSearch, Modifier.size(28.dp))
                }
            }
            LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 96.dp)) {
                item {
                    SectionRow(s.folders) {
                        IconButton(onOpenFolders) { Icon(Icons.Outlined.ChevronRight, s.foldersAndTags) }
                        FolderSort(folderSort, onSortFolders)
                        IconButton(onNewFolder, Modifier.testTag("home_add_folder")) { Icon(Icons.Outlined.Add, s.newFolder) }
                    }
                }
                if (rows.isEmpty()) item { EmptyHint(s.noFoldersYet, s.newFolder, onNewFolder) }
                items(rows) { row ->
                    Row(Modifier.padding(vertical = 5.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (f in row) {
                            FolderTile(f, counts[f.id] ?: 0, Modifier.weight(1f).fillMaxHeight(),
                                { onSelectFolder(f.id) }, { onEditFolder(f) }, { onDeleteFolder(f) }, { onPinFolder(f) })
                        }
                        if (row.size < cols) Spacer(Modifier.weight(1f))
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
                val (pinned, latest) = active.partition { it.isPinned }
                for ((title, group) in listOf(s.pinned to pinned, s.recentNotes to latest)) {
                    if (group.isEmpty() && (title == s.pinned || active.isNotEmpty())) continue
                    item {
                        SectionRow(title) {
                            if (title == s.recentNotes) IconButton(onOpenAllNotes) { Icon(Icons.Outlined.ChevronRight, s.allNotes) }
                        }
                    }
                    if (group.isEmpty() && active.isEmpty()) item { EmptyHint(s.noNotesYet, s.newNote, onNewNote) }
                    items(group, key = { "note-" + it.id }) { n ->
                        NoteRow(n, { onSelectNote(n.id) }) { close ->
                            Action(if (n.isPinned) s.unpin else s.pinToTop, Icons.Outlined.PushPin) { close(); onTogglePin(n.id) }
                            Action(if (n.isFavorite) s.local("Прибрати з обраного","Remove favorite","Убрать из избранного") else s.favorites,
                                Icons.Outlined.StarBorder) { close(); onToggleFavorite(n.id) }
                            Action(s.moveToFolder, Icons.Outlined.Folder) { close(); moving = n }
                            Action(s.archiveNote, Icons.Outlined.Archive) { close(); onArchiveNote(n.id) }
                            Action(s.moveToTrash, Icons.Outlined.Delete, true) { close(); onTrashNote(n.id) }
                        }
                    }
                }
            }
        }
        NewNoteButton(onNewNote)
    }
    moving?.let { n -> MoveFolderDialog(true, n.folderId, folders, { onMove(n.id, it); moving = null }, { moving = null }) }
}
