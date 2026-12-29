package com.example.utils

import com.example.data.model.AppSettings
import com.example.data.model.Attachment
import com.example.data.model.BackupData
import com.example.data.model.Folder
import com.example.data.model.JournalEntry
import com.example.data.model.Note
import com.example.data.model.NoteLink
import com.example.data.model.NoteRevision
import com.example.data.model.NoteTemplate
import com.example.data.model.Tag
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

object TextFormatUtils {

    private val internalLinkRegex = Regex("\\[\\[([^\\]]+)\\]\\]")

    fun extractInternalLinks(content: String): List<String> {
        return internalLinkRegex.findAll(content)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()
    }

    fun getWordCount(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        return trimmed.split("\\s+".toRegex()).filter { it.isNotEmpty() }.size
    }

    fun getCharCount(text: String): Int {
        return text.length
    }

    private val previewLinePrefix = Regex("^(#{1,6}\\s+|[-*•]\\s+|>\\s+|\\d+\\.\\s+|\\[\\s?[xX]?\\s?\\]\\s*|☐\\s*|☑\\s*)")
    private val wikiLinkRegex = Regex("\\[\\[([^\\]]+)\\]\\]")
    private val markdownLinkRegex = Regex("\\[([^\\]]+)\\]\\([^)]*\\)")

    /**
     * Human-readable snippet for note cards: strips markdown markers and fenced code so the
     * preview reads like the note body instead of raw syntax.
     */
    fun toPreviewText(content: String, maxLines: Int = 4): String {
        if (content.isBlank()) return ""
        return content.lineSequence()
            .map { it.trim() }
            .filter { line ->
                line.isNotEmpty() &&
                    !line.startsWith("```") &&
                    line != "---" &&
                    !line.startsWith("―――")
            }
            .map { line ->
                var text = line.replace(previewLinePrefix, "")
                text = wikiLinkRegex.replace(text) { match -> match.groupValues[1] }
                text = markdownLinkRegex.replace(text) { match -> match.groupValues[1] }
                text.replace("**", "")
                    .replace("~~", "")
                    .replace("`", "")
                    .trim()
            }
            .filter { it.isNotEmpty() }
            .take(maxLines)
            .joinToString(" ")
            .trim()
    }

    fun getReadingTime(words: Int, minuteLabel: String = "хв читання"): String {
        if (words <= 0) return "0 $minuteLabel"
        val minutes = ceil(words / 200.0).toInt().coerceAtLeast(1)
        return "$minutes $minuteLabel"
    }

    fun formatDate(timestamp: Long): String {
        if (timestamp == 0L) return ""
        val now = System.currentTimeMillis()

        val date = Date(timestamp)
        val nowCal = java.util.Calendar.getInstance()
        val dateCal = java.util.Calendar.getInstance().apply { time = date }

        val isToday = nowCal.get(java.util.Calendar.YEAR) == dateCal.get(java.util.Calendar.YEAR) &&
                nowCal.get(java.util.Calendar.DAY_OF_YEAR) == dateCal.get(java.util.Calendar.DAY_OF_YEAR)

        if (isToday) {
            val format = SimpleDateFormat("HH:mm", Locale.getDefault())
            return format.format(date)
        }

        val isSameYear = nowCal.get(java.util.Calendar.YEAR) == dateCal.get(java.util.Calendar.YEAR)
        val format = if (isSameYear) {
            SimpleDateFormat("MMM d", Locale.getDefault())
        } else {
            SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        }
        return format.format(date)
    }

    fun formatFullDateTime(timestamp: Long): String {
        if (timestamp == 0L) return ""
        val format = SimpleDateFormat("MMM d, yyyy, HH:mm", Locale.getDefault())
        return format.format(Date(timestamp))
    }

    /** "Сьогодні, 18:30" / "Завтра, 09:00" / "12 груд., 18:30" */
    fun formatReminderDateTime(timestamp: Long): String {
        if (timestamp <= 0L) return ""
        val date = Date(timestamp)
        val cal = java.util.Calendar.getInstance().apply { time = date }
        val today = java.util.Calendar.getInstance()
        val tomorrow = (today.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_YEAR, 1) }
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
        val sameDay = { other: java.util.Calendar ->
            cal.get(java.util.Calendar.YEAR) == other.get(java.util.Calendar.YEAR) &&
                cal.get(java.util.Calendar.DAY_OF_YEAR) == other.get(java.util.Calendar.DAY_OF_YEAR)
        }
        val prefix = when {
            sameDay(today) -> "Сьогодні"
            sameDay(tomorrow) -> "Завтра"
            cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) ->
                SimpleDateFormat("d MMM", Locale.getDefault()).format(date)
            else -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(date)
        }
        return "$prefix, $time"
    }

    /** Compact countdown such as "через 2 год" or "5 хв тому". */
    fun relativeReminderTime(timestamp: Long): String {
        if (timestamp <= 0L) return ""
        val diff = timestamp - System.currentTimeMillis()
        val past = diff < 0
        val minutes = kotlin.math.abs(diff) / 60000L
        val text = when {
            minutes < 1 -> "зараз"
            minutes < 60 -> "$minutes хв"
            minutes < 60 * 24 -> "${minutes / 60} год"
            minutes < 60 * 24 * 7 -> "${minutes / (60 * 24)} дн"
            else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
        }
        return if (minutes < 1) text else if (past) "$text тому" else "через $text"
    }

    fun formatDateKey(timestamp: Long): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return format.format(Date(timestamp))
    }

    fun formatDisplayDate(dateKey: String): String {
        return try {
            val formatInput = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = formatInput.parse(dateKey) ?: return dateKey
            val formatOutput = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
            formatOutput.format(date)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt().coerceIn(0, units.size - 1)
        val value = bytes / Math.pow(1024.0, digitGroups.toDouble())
        return String.format(Locale.US, "%.1f %s", value, units[digitGroups])
    }

    fun exportAsMarkdown(note: Note, folderName: String?, tagNames: List<String>): String {
        val sb = StringBuilder()
        sb.append("---\n")
        sb.append("title: \"${note.title}\"\n")
        if (!folderName.isNullOrEmpty()) {
            sb.append("folder: \"$folderName\"\n")
        }
        if (tagNames.isNotEmpty()) {
            sb.append("tags: [${tagNames.joinToString(", ") { "\"$it\"" }}]\n")
        }
        sb.append("created: \"${formatFullDateTime(note.createdAt)}\"\n")
        sb.append("updated: \"${formatFullDateTime(note.updatedAt)}\"\n")
        sb.append("---\n\n")
        sb.append("# ${note.title}\n\n")
        sb.append(note.content)
        return sb.toString()
    }

    fun exportAsPlainText(note: Note, folderName: String?, tagNames: List<String>): String {
        val sb = StringBuilder()
        sb.append(note.title).append("\n")
        sb.append("=".repeat(note.title.length.coerceAtLeast(8))).append("\n\n")
        if (!folderName.isNullOrEmpty()) {
            sb.append("Folder: $folderName\n")
        }
        if (tagNames.isNotEmpty()) {
            sb.append("Tags: ${tagNames.joinToString(", ")}\n")
        }
        sb.append("Modified: ${formatFullDateTime(note.updatedAt)}\n\n")
        sb.append("-".repeat(40)).append("\n\n")
        sb.append(note.content)
        return sb.toString()
    }

    fun toggleChecklistLine(content: String, lineIndex: Int): String {
        val lines = content.lines().toMutableList()
        var currentCheckboxCount = 0
        for (i in lines.indices) {
            val line = lines[i]
            if (line.trimStart().startsWith("[ ]") || line.trimStart().startsWith("[x]")) {
                if (currentCheckboxCount == lineIndex) {
                    val isChecked = line.trimStart().startsWith("[x]")
                    val indent = line.takeWhile { it.isWhitespace() }
                    val rest = if (isChecked) {
                        line.trimStart().removePrefix("[x]")
                    } else {
                        line.trimStart().removePrefix("[ ]")
                    }
                    lines[i] = if (isChecked) "$indent[ ]$rest" else "$indent[x]$rest"
                    break
                }
                currentCheckboxCount++
            }
        }
        return lines.joinToString("\n")
    }

    data class DiffLine(val text: String, val type: DiffType)
    enum class DiffType { SAME, ADDED, REMOVED }

    fun computeSimpleDiff(oldText: String, newText: String): List<DiffLine> {
        val oldLines = oldText.lines()
        val newLines = newText.lines()
        val result = mutableListOf<DiffLine>()

        var i = 0
        var j = 0
        while (i < oldLines.size || j < newLines.size) {
            if (i < oldLines.size && j < newLines.size && oldLines[i] == newLines[j]) {
                result.add(DiffLine(oldLines[i], DiffType.SAME))
                i++
                j++
            } else if (j < newLines.size && (i >= oldLines.size || !oldLines.contains(newLines[j]))) {
                result.add(DiffLine(newLines[j], DiffType.ADDED))
                j++
            } else if (i < oldLines.size) {
                result.add(DiffLine(oldLines[i], DiffType.REMOVED))
                i++
            } else {
                j++
            }
        }
        return result
    }

    fun backupToJson(backup: BackupData): String {
        val root = JSONObject()
        root.put("version", backup.version)
        root.put("timestamp", backup.timestamp)

        // Notes
        val notesArray = JSONArray()
        for (note in backup.notes) {
            val nObj = JSONObject()
            nObj.put("id", note.id)
            nObj.put("title", note.title)
            nObj.put("content", note.content)
            nObj.put("folderId", note.folderId ?: JSONObject.NULL)
            nObj.put("isFavorite", note.isFavorite)
            nObj.put("isPinned", note.isPinned)
            nObj.put("isArchived", note.isArchived)
            nObj.put("inTrash", note.inTrash)
            nObj.put("trashedAt", note.trashedAt ?: JSONObject.NULL)
            nObj.put("createdAt", note.createdAt)
            nObj.put("updatedAt", note.updatedAt)
            nObj.put("color", note.color)
            nObj.put("reminderAt", note.reminderAt ?: JSONObject.NULL)
            notesArray.put(nObj)
        }
        root.put("notes", notesArray)

        // Folders
        val foldersArray = JSONArray()
        for (folder in backup.folders) {
            val fObj = JSONObject()
            fObj.put("id", folder.id)
            fObj.put("name", folder.name)
            fObj.put("parentId", folder.parentId ?: JSONObject.NULL)
            fObj.put("color", folder.color)
            fObj.put("icon", folder.icon)
            fObj.put("description", folder.description)
            fObj.put("createdAt", folder.createdAt)
            fObj.put("isPinned", folder.isPinned)
            foldersArray.put(fObj)
        }
        root.put("folders", foldersArray)

        // Tags
        val tagsArray = JSONArray()
        for (tag in backup.tags) {
            val tObj = JSONObject()
            tObj.put("id", tag.id)
            tObj.put("name", tag.name)
            tObj.put("color", tag.color)
            tagsArray.put(tObj)
        }
        root.put("tags", tagsArray)

        // NoteTags
        val noteTagsArray = JSONArray()
        for (pair in backup.noteTags) {
            val ntObj = JSONObject()
            ntObj.put("noteId", pair.first)
            ntObj.put("tagId", pair.second)
            noteTagsArray.put(ntObj)
        }
        root.put("noteTags", noteTagsArray)

        // Settings
        val sObj = JSONObject()
        sObj.put("theme", backup.settings.theme)
        sObj.put("accent", backup.settings.accent)
        sObj.put("compactMode", backup.settings.compactMode)
        sObj.put("isGridView", backup.settings.isGridView)
        sObj.put("fontSize", backup.settings.fontSize)
        sObj.put("defaultSort", backup.settings.defaultSort)
        sObj.put("autosaveIntervalMs", backup.settings.autosaveIntervalMs)
        sObj.put("editorFontFamily", backup.settings.editorFontFamily)
        sObj.put("language", backup.settings.language)
        sObj.put("historyRetentionCount", backup.settings.historyRetentionCount)
        sObj.put("defaultTemplateId", backup.settings.defaultTemplateId ?: JSONObject.NULL)
        sObj.put("folderSort", backup.settings.folderSort)
        root.put("settings", sObj)

        // Templates
        val templatesArray = JSONArray()
        for (tpl in backup.templates) {
            val tObj = JSONObject()
            tObj.put("id", tpl.id)
            tObj.put("title", tpl.title)
            tObj.put("description", tpl.description)
            tObj.put("icon", tpl.icon)
            tObj.put("content", tpl.content)
            tObj.put("category", tpl.category)
            tObj.put("isDefault", tpl.isDefault)
            tObj.put("isBuiltIn", tpl.isBuiltIn)
            tObj.put("createdAt", tpl.createdAt)
            templatesArray.put(tObj)
        }
        root.put("templates", templatesArray)

        // Note Revisions
        val revisionsArray = JSONArray()
        for (rev in backup.noteRevisions) {
            val rObj = JSONObject()
            rObj.put("id", rev.id)
            rObj.put("noteId", rev.noteId)
            rObj.put("title", rev.title)
            rObj.put("content", rev.content)
            rObj.put("createdAt", rev.createdAt)
            rObj.put("revisionLabel", rev.revisionLabel)
            revisionsArray.put(rObj)
        }
        root.put("noteRevisions", revisionsArray)

        // Links
        val linksArray = JSONArray()
        for (link in backup.links) {
            val lObj = JSONObject()
            lObj.put("id", link.id)
            lObj.put("sourceNoteId", link.sourceNoteId)
            lObj.put("targetNoteId", link.targetNoteId)
            lObj.put("createdAt", link.createdAt)
            linksArray.put(lObj)
        }
        root.put("links", linksArray)

        // Attachments
        val attachmentsArray = JSONArray()
        for (att in backup.attachments) {
            val aObj = JSONObject()
            aObj.put("id", att.id)
            aObj.put("noteId", att.noteId)
            aObj.put("fileName", att.fileName)
            aObj.put("mimeType", att.mimeType)
            aObj.put("data", backup.attachmentData.getValue(att.id))
            aObj.put("fileSize", att.fileSize)
            aObj.put("createdAt", att.createdAt)
            attachmentsArray.put(aObj)
        }
        root.put("attachments", attachmentsArray)

        // Journal Entries
        val journalArray = JSONArray()
        for (entry in backup.journalEntries) {
            val jObj = JSONObject()
            jObj.put("dateKey", entry.dateKey)
            jObj.put("noteId", entry.noteId)
            jObj.put("createdAt", entry.createdAt)
            jObj.put("updatedAt", entry.updatedAt)
            journalArray.put(jObj)
        }
        root.put("journalEntries", journalArray)

        return root.toString()
    }

    fun parseBackupJson(jsonString: String): BackupData = decode(JSONObject(jsonString))

    internal fun decode(root: JSONObject): BackupData {
        fun JSONObject.str(key: String) = get(key) as String
        fun JSONObject.bool(key: String) = get(key) as Boolean
        fun JSONObject.number(key: String): Long {
            val v = get(key)
            require(v is Long || v is Int)
            return (v as Number).toLong().also { require(it >= 0) }
        }
        fun JSONObject.optional(key: String) = if (isNull(key)) null else str(key)
        fun JSONObject.date(key: String) = if (isNull(key)) null else number(key)
        val version = root.str("version")
        require(version in setOf("1.0.0", "2.0.0", "3.0.0"))
        val v3 = version == "3.0.0"
        fun rows(key: String, legacyOptional: Boolean = false): List<JSONObject> {
            if (legacyOptional && version == "1.0.0" && !root.has(key)) return emptyList()
            val arr = root.getJSONArray(key)
            require(arr.length() <= 50000)
            return List(arr.length()) { arr.getJSONObject(it) }
        }
        val s = root.getJSONObject("settings")
        fun setting(key: String, default: String) = if (s.has(key)) s.str(key) else default
        val settings = AppSettings(
            theme = setting("theme", "dark"), accent = setting("accent", "silver"),
            compactMode = s.has("compactMode") && s.bool("compactMode"),
            isGridView = !s.has("isGridView") || s.bool("isGridView"),
            fontSize = setting("fontSize", "medium"), defaultSort = setting("defaultSort", "updated-desc"),
            autosaveIntervalMs = if (s.has("autosaveIntervalMs")) s.number("autosaveIntervalMs") else 800,
            editorFontFamily = setting("editorFontFamily", "sans"), language = setting("language", "uk"),
            historyRetentionCount = if (s.has("historyRetentionCount"))
                s.number("historyRetentionCount").also { require(it in 1..500) }.toInt() else 25,
            defaultTemplateId = s.optional("defaultTemplateId"),
            folderSort = if (v3) s.str("folderSort") else "name"
        )
        require(settings.autosaveIntervalMs in 100..60000 && settings.language in listOf("uk", "ru", "en"))
        require(settings.folderSort in listOf("name", "newest", "count"))
        val bytes = mutableMapOf<String, String>()
        return BackupData(
            version, root.number("timestamp"),
            notes = rows("notes").map { n ->
                Note(n.str("id"), n.str("title"), n.str("content"), n.optional("folderId"),
                    n.bool("isFavorite"), n.bool("isPinned"), n.bool("isArchived"), n.bool("inTrash"),
                    n.date("trashedAt"), n.number("createdAt"), n.number("updatedAt"),
                    if (version == "1.0.0" && !n.has("color")) "#202124" else n.str("color"),
                    if (v3) n.date("reminderAt") else null)
            },
            folders = rows("folders").map { f ->
                Folder(f.str("id"), f.str("name"), f.optional("parentId"), f.str("color"),
                    f.str("icon"), f.str("description"), f.number("createdAt"), v3 && f.bool("isPinned"))
            },
            tags = rows("tags").map { Tag(it.str("id"), it.str("name"), it.str("color")) },
            noteTags = rows("noteTags").map { it.str("noteId") to it.str("tagId") },
            settings = settings,
            templates = rows("templates", true).map { t ->
                NoteTemplate(t.str("id"), t.str("title"), t.str("description"), t.str("icon"),
                    t.str("content"), t.str("category"), t.bool("isDefault"), t.bool("isBuiltIn"), t.number("createdAt"))
            },
            noteRevisions = rows("noteRevisions", true).map { r ->
                NoteRevision(r.str("id"), r.str("noteId"), r.str("title"), r.str("content"),
                    r.number("createdAt"), r.str("revisionLabel"))
            },
            links = rows("links", true).map { l ->
                NoteLink(l.str("id"), l.str("sourceNoteId"), l.str("targetNoteId"), l.number("createdAt"))
            },
            attachments = rows("attachments", true).map { a ->
                if (v3) bytes[a.str("id")] = a.str("data")
                // Never follow a path from an untrusted document, even a legacy one.
                Attachment(a.str("id"), a.str("noteId"), a.str("fileName"), a.str("mimeType"),
                    "", a.number("fileSize"), a.number("createdAt"))
            },
            journalEntries = rows("journalEntries", true).map { e ->
                JournalEntry(e.str("dateKey"), e.str("noteId"), e.number("createdAt"), e.number("updatedAt"))
            },
            attachmentData = bytes
        ).also { it.validateReferences() }
    }
}

internal fun BackupData.validateReferences() {
    fun ids(items: List<String>): Set<String> {
        require(items.all { it.isNotBlank() && it.length <= 512 && it.none(Char::isISOControl) })
        return items.toSet().also { require(it.size == items.size) }
    }
    val n = ids(notes.map { it.id })
    val f = ids(folders.map { it.id })
    val t = ids(tags.map { it.id })
    val templatesById = ids(templates.map { it.id })
    ids(noteRevisions.map { it.id })
    ids(attachments.map { it.id })
    ids(links.map { it.id })
    ids(journalEntries.map { it.dateKey })
    require(settings.defaultTemplateId == null || settings.defaultTemplateId in templatesById)
    require(notes.all { it.folderId == null || it.folderId in f })
    require(noteTags.distinct().size == noteTags.size && noteTags.all { it.first in n && it.second in t })
    require(noteRevisions.all { it.noteId in n } && journalEntries.all { it.noteId in n })
    require(links.all { it.sourceNoteId in n && it.targetNoteId in n })
    require(links.distinctBy { it.sourceNoteId to it.targetNoteId }.size == links.size)
    require(attachments.all {
        it.noteId in n && it.fileSize >= 0 && it.fileName.isNotBlank() &&
            it.fileName.none { c -> c == '/' || c == '\\' || c.isISOControl() }
    })
    val parents = folders.associate { it.id to it.parentId }
    for (folder in folders) {
        var id = folder.parentId
        var depth = 0
        while (id != null) {
            require(id in f && ++depth <= 128)
            id = parents[id]
        }
    }
}
