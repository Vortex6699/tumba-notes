package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Folder
import com.example.data.model.Note
import com.example.data.model.ViewSection
import com.example.ui.theme.LocalTumbaColors
import com.example.ui.theme.LocalTumbaStrings
import com.example.ui.theme.TumbaSans

/**
 * TUMBA NOTES 1.2.3 — quiet navigation.
 *
 * Four destinations only: Home, All notes, Folders and Settings. Settings is an
 * ordinary list item instead of a pinned footer, and every decorative gradient,
 * monospace caption and duplicate folder/tag shortcut has been removed.
 */
@Composable
fun TumbaNavigationDrawer(
    currentSection: ViewSection,
    notes: List<Note>,
    folders: List<Folder>,
    onSelectSection: (ViewSection) -> Unit,
    onNewNote: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    val activeNotes = notes.filter { !it.inTrash && !it.isArchived }
    val archiveCount = notes.count { it.isArchived && !it.inTrash }
    val trashCount = notes.count { it.inTrash }
    val reminderCount = notes.count { !it.inTrash && (it.reminderAt ?: 0L) > System.currentTimeMillis() }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(colors.bgSidebar)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Brand
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TumbaBrandLockup(logSize = 34.dp, modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                    onCloseDrawer()
                    onOpenSearch()
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = strings.quickSearch,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // New note — the only filled action in the drawer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.accent)
                .clickable {
                    onNewNote()
                    onCloseDrawer()
                }
                .testTag("drawer_new_note_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = strings.newNote,
                tint = colors.bgMain,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = strings.newNote,
                fontFamily = TumbaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = colors.bgMain
            )
        }

        HorizontalDivider(color = colors.borderColor.copy(alpha = 0.5f), thickness = 0.7.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            DrawerNavItem(
                label = strings.home,
                icon = Icons.Default.Home,
                isSelected = currentSection == ViewSection.HOME,
                onClick = {
                    onSelectSection(ViewSection.HOME)
                    onCloseDrawer()
                }
            )
            DrawerNavItem(
                label = strings.allNotes,
                icon = Icons.Default.Description,
                count = activeNotes.size,
                isSelected = currentSection == ViewSection.ALL,
                onClick = {
                    onSelectSection(ViewSection.ALL)
                    onCloseDrawer()
                }
            )
            DrawerNavItem(
                label = strings.folders,
                icon = Icons.Default.Folder,
                count = folders.size,
                isSelected = currentSection == ViewSection.FOLDERS,
                onClick = {
                    onSelectSection(ViewSection.FOLDERS)
                    onCloseDrawer()
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.borderColor.copy(alpha = 0.4f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Existing note collections stay reachable; they are not primary destinations.
            DrawerNavItem(
                label = strings.reminders,
                icon = Icons.Default.NotificationsNone,
                count = reminderCount.takeIf { it > 0 },
                isSelected = currentSection == ViewSection.REMINDERS,
                onClick = {
                    onSelectSection(ViewSection.REMINDERS)
                    onCloseDrawer()
                }
            )
            DrawerNavItem(
                label = strings.archive,
                icon = Icons.Default.Archive,
                count = archiveCount.takeIf { it > 0 },
                isSelected = currentSection == ViewSection.ARCHIVE,
                onClick = {
                    onSelectSection(ViewSection.ARCHIVE)
                    onCloseDrawer()
                }
            )
            DrawerNavItem(
                label = strings.trash,
                icon = Icons.Default.Delete,
                count = trashCount.takeIf { it > 0 },
                isSelected = currentSection == ViewSection.TRASH,
                onClick = {
                    onSelectSection(ViewSection.TRASH)
                    onCloseDrawer()
                }
            )

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.borderColor.copy(alpha = 0.4f), thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(10.dp))

            DrawerNavItem(
                label = strings.settings,
                icon = Icons.Default.Settings,
                isSelected = false,
                onClick = {
                    onCloseDrawer()
                    onOpenSettings()
                }
            )
        }
    }
}

@Composable
private fun DrawerNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null
) {
    val colors = LocalTumbaColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) colors.accent.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) colors.accent else colors.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                fontFamily = TumbaSans,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) colors.textPrimary else colors.textSecondary
            )
        }
        if (count != null) {
            Text(
                text = "$count",
                fontFamily = TumbaSans,
                fontSize = 11.sp,
                color = colors.textMuted
            )
        }
    }
}
