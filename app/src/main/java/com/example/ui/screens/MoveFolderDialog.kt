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

@Composable
fun MoveFolderDialog(
    isOpen: Boolean, currentFolderId: String?, folders: List<Folder>,
    onSelectFolder: (String?) -> Unit, onClose: () -> Unit
) {
    if (!isOpen) return
    val s = LocalTumbaStrings.current
    val byId = remember(folders) { folders.associateBy { it.id } }
    AlertDialog(onDismissRequest = onClose, title = { Text(s.moveToFolder) }, text = {
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 400.dp)) {
            items(listOf<Folder?>(null) + folders) { folder ->
                Row(Modifier.fillMaxWidth().clickable { onSelectFolder(folder?.id) }.heightIn(min = 56.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Folder, null)
                    Column(Modifier.weight(1f)) {
                        Text(folder?.name ?: s.noFolder)
                        byId[folder?.parentId]?.let { Text(it.name, color = LocalTumbaColors.current.textSecondary) }
                    }
                    if (currentFolderId == folder?.id) Icon(Icons.Outlined.Check, null)
                }
            }
        }
    }, confirmButton = { TextButton(onClick = onClose) { Text(s.cancel) } })
}
