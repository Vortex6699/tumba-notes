package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Folder
import com.example.data.model.Note
import com.example.data.model.Tag
import com.example.ui.theme.LocalTumbaColors
import com.example.ui.theme.LocalTumbaStrings
import com.example.ui.theme.TumbaSans
import com.example.ui.theme.TumbaSerif
import com.example.utils.TextFormatUtils
import java.io.File

/**
 * Home — a calm, first-class list of your writing.
 *
 * No cards, no gradients, no counters: a quiet header, thin dividers and a
 * single amber dot per note so colour still reads without shouting.
 */
@Composable
fun HomeScreen(
    notes: List<Note>,
    folders: List<Folder>,
    tags: List<Tag>,
    noteTagsMap: Map<String, List<String>>,
    profileNickname: String,
    profileAvatarPath: String?,
    onSelectNote: (String) -> Unit,
    onSelectFolder: (String) -> Unit,
    onOpenFolders: () -> Unit,
    onOpenAllNotes: () -> Unit,
    onNewNote: () -> Unit,
    onNewFolder: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onArchiveNote: (String) -> Unit,
    onTrashNote: (String) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    reminderCount: Int = 0,
    onOpenReminders: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    val activeNotes = remember(notes) {
        notes
            .filter { !it.inTrash && !it.isArchived }
            .sortedWith(compareByDescending<Note> { it.isPinned }.thenByDescending { it.updatedAt })
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgMain)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeTopBar(
                profileNickname = profileNickname,
                profileAvatarPath = profileAvatarPath,
                onOpenProfile = onOpenProfile,
                onOpenSearch = onOpenSearch,
                onOpenDrawer = onOpenDrawer
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 110.dp)
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 22.dp, end = 14.dp, top = 14.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = strings.home,
                            fontFamily = TumbaSerif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 30.sp,
                            letterSpacing = (-0.4).sp,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.viewAll,
                            fontFamily = TumbaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = colors.accent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onOpenAllNotes)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }

                if (activeNotes.isEmpty()) {
                    item(key = "empty") {
                        EmptyNotes(onNewNote = onNewNote)
                    }
                } else {
                    itemsIndexed(activeNotes, key = { _, note -> note.id }) { index, note ->
                        NoteRow(
                            note = note,
                            onOpen = { onSelectNote(note.id) },
                            onTogglePin = { onTogglePin(note.id) },
                            onArchive = { onArchiveNote(note.id) },
                            onTrash = { onTrashNote(note.id) }
                        )
                        if (index != activeNotes.lastIndex) {
                            HorizontalDivider(
                                color = colors.borderColor.copy(alpha = 0.5f),
                                thickness = 0.6.dp,
                                modifier = Modifier.padding(start = 44.dp, end = 22.dp)
                            )
                        }
                    }
                }
            }
        }

        NewNoteFab(onClick = onNewNote)
    }
}

@Composable
private fun HomeTopBar(
    profileNickname: String,
    profileAvatarPath: String?,
    onOpenProfile: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onOpenDrawer,
            modifier = Modifier
                .size(40.dp)
                .testTag("home_menu_button")
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "Menu",
                tint = colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = "TUMBA",
            fontFamily = TumbaSans,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            letterSpacing = 3.sp,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )

        IconButton(
            onClick = onOpenSearch,
            modifier = Modifier
                .size(38.dp)
                .testTag("home_search_button")
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = strings.quickSearch,
                tint = colors.textSecondary,
                modifier = Modifier.size(19.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(colors.bgElevated)
                .clickable(onClick = onOpenProfile)
                .testTag("home_avatar_button"),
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
                Text(
                    text = profileNickname.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "T",
                    fontFamily = TumbaSans,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun NoteRow(
    note: Note,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onArchive: () -> Unit,
    onTrash: () -> Unit
) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current
    var showMenu by remember { mutableStateOf(false) }

    val preview = remember(note.content) { TextFormatUtils.toPreviewText(note.content, 2) }
    val dotColor = remember(note.color, colors.isLight) {
        val parsed = runCatching { Color(android.graphics.Color.parseColor(note.color)) }.getOrNull()
        if (parsed == null || note.color.equals("#202124", true) || note.color.equals("#FFFFFF", true)) {
            colors.accent
        } else {
            parsed
        }
    }
    val reminderArmed = (note.reminderAt ?: 0L) > System.currentTimeMillis()

    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed) 0.55f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "note-row-alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(interactionSource = interaction, indication = null, onClick = onOpen)
            .padding(start = 22.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp, end = 14.dp)
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor.copy(alpha = alpha))
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        tint = colors.textMuted,
                        modifier = Modifier
                            .size(12.dp)
                            .padding(end = 4.dp)
                    )
                }
                Text(
                    text = note.title.ifBlank { strings.untitledNote },
                    fontFamily = TumbaSerif,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.5.sp,
                    lineHeight = 22.sp,
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (preview.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = preview,
                    fontFamily = TumbaSans,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(7.dp))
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
                    fontSize = 11.sp,
                    color = colors.textMuted
                )
            }
        }

        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("home_note_menu_${note.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Options",
                    tint = colors.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.background(colors.bgElevated)
            ) {
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(Icons.Default.PushPin, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                    },
                    text = {
                        Text(
                            text = if (note.isPinned) strings.unpin else strings.pinToTop,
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
                    leadingIcon = {
                        Icon(Icons.Default.Archive, null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                    },
                    text = {
                        Text(
                            text = strings.archiveNote,
                            fontFamily = TumbaSans,
                            fontSize = 12.5.sp,
                            color = colors.textPrimary
                        )
                    },
                    onClick = {
                        onArchive()
                        showMenu = false
                    }
                )
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(Icons.Default.Delete, null, tint = colors.danger, modifier = Modifier.size(16.dp))
                    },
                    text = {
                        Text(
                            text = strings.moveToTrash,
                            fontFamily = TumbaSans,
                            fontSize = 12.5.sp,
                            color = colors.danger
                        )
                    },
                    onClick = {
                        onTrash()
                        showMenu = false
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyNotes(onNewNote: () -> Unit) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 26.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            tint = colors.textMuted.copy(alpha = 0.6f),
            modifier = Modifier.size(30.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = strings.noNotesYet,
            fontFamily = TumbaSerif,
            fontSize = 18.sp,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = strings.tapToCreateFirstNote,
            fontFamily = TumbaSans,
            fontSize = 13.sp,
            color = colors.textMuted
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(colors.accent)
                .clickable(onClick = onNewNote)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = colors.bgMain,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = strings.createNote,
                fontFamily = TumbaSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = colors.bgMain
            )
        }
    }
}

@Composable
private fun NewNoteFab(onClick: () -> Unit) {
    val colors = LocalTumbaColors.current
    val strings = LocalTumbaStrings.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "fab"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(22.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(colors.accent)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick
                )
                .testTag("home_fab_new_note"),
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
