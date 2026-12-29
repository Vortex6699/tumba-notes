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
import com.example.utils.NoteColorHelper

internal fun folderOrder(sort: String, counts: Map<String?, Int>): Comparator<Folder> {
    val first = compareByDescending<Folder> { it.isPinned }
    val order = when (sort) {
        "count" -> first.thenByDescending { counts[it.id] ?: 0 }
        "newest" -> first.thenByDescending { it.createdAt }
        else -> first
    }
    return order.thenBy { it.name.lowercase() }.thenBy { it.id }
}

@Composable
internal fun FolderSort(order: String, onChange: (String) -> Unit) {
    val s = LocalTumbaStrings.current
    var menu by remember { mutableStateOf(false) }
    Box {
        IconButton({ menu = true }) { Icon(Icons.AutoMirrored.Outlined.Sort, s.local("Сортувати папки", "Sort folders", "Сортировать папки")) }
        DropdownMenu(menu, { menu = false }) {
            for ((key, label) in listOf("name" to s.sortTitleAz, "newest" to s.sortCreatedNewest,
                "count" to s.local("За кількістю нотаток", "By note count", "По количеству заметок"))) {
                DropdownMenuItem(text = { Text(label) }, trailingIcon = {
                    if (order == key) Icon(Icons.Outlined.Check, null)
                }, onClick = { menu = false; onChange(key) })
            }
        }
    }
}

@Composable
internal fun FolderTile(f: Folder, count: Int, modifier: Modifier, open: () -> Unit,
                        edit: () -> Unit, delete: () -> Unit, pin: () -> Unit, child: (() -> Unit)? = null) {
    val c = LocalTumbaColors.current
    val s = LocalTumbaStrings.current
    var menu by remember(f.id) { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    Box(modifier.clip(shape).background(c.bgCard).border(1.dp, c.border, shape).clickable(onClick = open)) {
        Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 12.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(FOLDER_ICON_MAP[f.icon] ?: Icons.Outlined.Folder, null, Modifier.size(26.dp),
                    tint = NoteColorHelper.label(f.color, c.textPrimary))
                if (f.isPinned) Icon(Icons.Filled.PushPin, s.pinned, Modifier.size(18.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(f.name, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 21.sp,
                maxLines = if (child == null) 1 else 2, overflow = TextOverflow.Ellipsis)
            Text(s.noteCount(count), color = c.textSecondary, fontSize = 14.sp, lineHeight = 19.sp)
            if (child != null && f.description.isNotBlank()) Text(f.description,
                maxLines = 2, overflow = TextOverflow.Ellipsis, color = c.textSecondary)
        }
        Box(Modifier.align(Alignment.TopEnd)) {
            IconButton({ menu = true }) { Icon(Icons.Outlined.MoreVert, s.moreActions, tint = c.textSecondary) }
            DropdownMenu(menu, { menu = false }) {
                Action(if (f.isPinned) s.unpin else s.pinToTop, Icons.Outlined.PushPin) { menu = false; pin() }
                Action(s.editFolder, Icons.Outlined.Edit) { menu = false; edit() }
                if (child != null) Action(s.newSubfolder, Icons.Outlined.CreateNewFolder) { menu = false; child() }
                Action(s.deleteFolder, Icons.Outlined.Delete, true) { menu = false; delete() }
            }
        }
    }
}

@Composable
fun FoldersScreen(
    folders: List<Folder>,
    tags: List<Tag>,
    notes: List<Note>,
    noteTagsMap: Map<String, List<String>>,
    onSelectFolder: (String) -> Unit,
    onSelectTag: (String) -> Unit,
    onNewFolder: (parentId: String?) -> Unit,
    onEditFolder: (Folder) -> Unit,
    onDeleteFolder: (Folder) -> Unit,
    onNewTag: () -> Unit,
    onEditTag: (Tag) -> Unit,
    onDeleteTag: (Tag) -> Unit,
    onOpenDrawer: () -> Unit,
    folderSort: String, onSort: (String) -> Unit, onPin: (Folder) -> Unit,
    onUnfiled: () -> Unit, modifier: Modifier = Modifier
) {
    val s = LocalTumbaStrings.current
    val c = LocalTumbaColors.current
    val active = remember(notes) { notes.filterNot { it.inTrash || it.isArchived } }
    val counts = remember(active) { active.groupingBy { it.folderId }.eachCount() }
    val tagCounts = remember(active, noteTagsMap) { active.flatMap { noteTagsMap[it.id].orEmpty() }.groupingBy { it }.eachCount() }
    val children = remember(folders, folderSort, counts) {
        folders.sortedWith(folderOrder(folderSort, counts)).groupBy { it.parentId }
    }
    var collapsed by remember { mutableStateOf(emptySet<String>()) }
    val visible = remember(children, collapsed) {
        val rows = mutableListOf<Pair<Folder, Int>>()
        fun visit(parent: String?, level: Int) {
            for (f in children[parent].orEmpty()) {
                rows.add(f to level)
                if (f.id !in collapsed) visit(f.id, level + 1)
            }
        }
        visit(null, 0)
        rows
    }
    Column(modifier.fillMaxSize()) {
        TopRow(s.foldersAndTags, onOpenDrawer) { FolderSort(folderSort, onSort) }
        LazyColumn(contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 32.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { SectionRow(s.folders) { IconButton({ onNewFolder(null) }) { Icon(Icons.Outlined.Add, s.newFolder) } } }
            item {
                Row(Modifier.fillMaxWidth().clickable(onClick = onUnfiled).heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Outlined.FolderOff, null)
                    Text(s.noFolder, Modifier.weight(1f))
                    Text(s.noteCount(counts[null] ?: 0), color = c.textSecondary)
                }
            }
            if (visible.isEmpty()) item { EmptyHint(s.noFoldersYet, s.newFolder) { onNewFolder(null) } }
            items(visible, key = { "f-" + it.first.id }) { (f, level) ->
                Row(Modifier.padding(start = (level.coerceAtMost(4) * 12).dp), verticalAlignment = Alignment.CenterVertically) {
                    if (children.containsKey(f.id)) {
                        IconButton({ collapsed = if (f.id in collapsed) collapsed - f.id else collapsed + f.id }) {
                            Icon(if (f.id in collapsed) Icons.Outlined.ChevronRight else Icons.Outlined.ExpandMore, s.folders)
                        }
                    }
                    FolderTile(f, counts[f.id] ?: 0, Modifier.weight(1f), { onSelectFolder(f.id) },
                        { onEditFolder(f) }, { onDeleteFolder(f) }, { onPin(f) }, { onNewFolder(f.id) })
                }
            }
            item { SectionRow(s.tags) { IconButton(onNewTag) { Icon(Icons.Outlined.Add, s.newTag) } } }
            if (tags.isEmpty()) item { EmptyHint(s.noTagsYet, s.newTag, onNewTag) }
            items(tags, key = { "tag-" + it.id }) { tag ->
                var menu by remember { mutableStateOf(false) }
                Row(Modifier.fillMaxWidth().clickable { onSelectTag(tag.id) }.heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Outlined.LocalOffer, null, tint = NoteColorHelper.label(tag.color, c.textPrimary))
                    Text(tag.name, Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text((tagCounts[tag.id] ?: 0).toString(), color = c.textSecondary)
                    Box {
                        IconButton({ menu = true }) { Icon(Icons.Outlined.MoreVert, s.moreActions) }
                        DropdownMenu(menu, { menu = false }) {
                            Action(s.editTag, Icons.Outlined.Edit) { menu = false; onEditTag(tag) }
                            Action(s.deleteTag, Icons.Outlined.Delete, true) { menu = false; onDeleteTag(tag) }
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
}
