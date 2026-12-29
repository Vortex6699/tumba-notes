package com.example.ui.components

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

@Composable
fun TumbaNavigationDrawer(
    currentSection: ViewSection, notes: List<Note>, folders: List<Folder>,
    onSelectSection: (ViewSection) -> Unit, onNewNote: () -> Unit,
    onOpenSearch: () -> Unit, onOpenSettings: () -> Unit, onOpenProfile: () -> Unit,
    onCloseDrawer: () -> Unit, modifier: Modifier = Modifier
) {
    val s = LocalTumbaStrings.current
    val c = LocalTumbaColors.current
    val active = notes.filterNot { it.inTrash || it.isArchived }
    fun choose(section: ViewSection) { onCloseDrawer(); onSelectSection(section) }
    ModalDrawerSheet(modifier.widthIn(max = 340.dp), drawerContainerColor = c.bgCard) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TumbaBrandLockup(Modifier.padding(vertical = 16.dp), logSize = 40.dp)
            Button({ onCloseDrawer(); onNewNote() }, Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("drawer_new_note_button")) {
                Icon(Icons.Outlined.Add, null)
                Spacer(Modifier.width(8.dp))
                Text(s.newNote)
            }
            Spacer(Modifier.height(8.dp))
            @Composable fun link(label: String, icon: ImageVector, section: ViewSection? = null, count: Int? = null,
                                 action: (() -> Unit)? = null) {
                NavigationDrawerItem(label = { Text(label) }, icon = { Icon(icon, null) },
                    badge = { if (count != null) Text(count.toString()) }, selected = section == currentSection,
                    onClick = { if (section != null) choose(section) else { onCloseDrawer(); action?.invoke() } })
            }
            link(s.home, Icons.Outlined.Home, ViewSection.HOME)
            link(s.allNotes, Icons.Outlined.Description, ViewSection.ALL, active.size)
            link(s.foldersAndTags, Icons.Outlined.Folder, ViewSection.FOLDERS, folders.size)
            link(s.favorites, Icons.Outlined.StarBorder, ViewSection.FAVORITES, active.count { it.isFavorite })
            link(s.pinned, Icons.Outlined.PushPin, ViewSection.PINNED, active.count { it.isPinned })
            link(s.reminders, Icons.Outlined.Notifications, ViewSection.REMINDERS,
                notes.count { !it.inTrash && (it.reminderAt ?: 0) > System.currentTimeMillis() })
            link(s.archive, Icons.Outlined.Archive, ViewSection.ARCHIVE, notes.count { it.isArchived && !it.inTrash })
            link(s.trash, Icons.Outlined.Delete, ViewSection.TRASH, notes.count { it.inTrash })
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            link(s.quickSearch, Icons.Outlined.Search, action = onOpenSearch)
            link(s.profile, Icons.Outlined.AccountCircle, action = onOpenProfile)
            link(s.settings, Icons.Outlined.Settings, action = onOpenSettings)
        }
    }
}
