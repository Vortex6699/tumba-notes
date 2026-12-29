package com.example.data.repository

import android.content.Context
import android.util.Base64
import android.util.JsonReader
import android.util.JsonToken
import androidx.room.withTransaction
import com.example.data.local.*
import com.example.data.model.*
import com.example.utils.TextFormatUtils
import com.example.utils.validateReferences
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.*
import java.util.UUID

enum class RestoreMode { MERGE, REPLACE }
class LegacyAttachmentMissing : IOException()
class SafetyCopyFailed : IOException()
class BackupTooLarge : IOException()

@ConsistentCopyVisibility
data class RestorePlan internal constructor(
    val source: BackupData,
    val additions: BackupData,
    val conflicts: Int,
    val conflictingNotes: List<String>
)

class BackupStore(
    private val db: TumbaDatabase,
    context: Context,
    private val recovery: File = File(context.noBackupFilesDir, "before-restore")
) {
    private val files = File(context.filesDir, "attachments")
    private val repo = TumbaRepository(db)

    companion object {
        const val MAX_BYTES = 16 * 1024 * 1024
        // Leave room for SQLite metadata inside a typical 2 MiB CursorWindow.
        private const val MAX_ROW_TEXT = 1536 * 1024
        private const val MAX_BINARY = 10 * 1024 * 1024
    }

    private fun InputStream.bounded(limit: Int): ByteArray {
        val buffer = ByteArray(8192)
        val result = ByteArrayOutputStream()
        while (true) {
            val count = read(buffer)
            if (count < 0) break
            if (count > limit - result.size()) throw BackupTooLarge()
            result.write(buffer, 0, count)
        }
        return result.toByteArray()
    }

    // Android's JSONObject(String) also accepts comments, duplicate keys and trailing garbage.
    // The file and paste paths share this strict, depth- and record-limited reader.
    internal fun read(stream: InputStream): BackupData {
        val input = stream.bounded(MAX_BYTES)
        val decoder = Charsets.UTF_8.newDecoder()
        val root = JsonReader(InputStreamReader(input.inputStream(), decoder)).use { reader ->
            val encoder = Charsets.UTF_8.newEncoder()
            var values = 0
            fun next(depth: Int): Any {
                require(depth <= 4 && ++values <= 250000)
                return when (reader.peek()) {
                    JsonToken.BEGIN_OBJECT -> JSONObject().apply {
                        var available = MAX_ROW_TEXT
                        reader.beginObject()
                        while (reader.hasNext()) {
                            val name = reader.nextName()
                            require(name.length <= 64 && !has(name) && length() < 64)
                            val value = next(depth + 1)
                            // Base64 lives in a separate file. Bound other strings by their
                            // combined UTF-8 size before they can become one database row.
                            if (value is String && name != "data") {
                                if (value.length > available) throw BackupTooLarge()
                                available -= encoder.encode(java.nio.CharBuffer.wrap(value)).remaining()
                                if (available < 0) throw BackupTooLarge()
                            }
                            put(name, value)
                        }
                        reader.endObject()
                    }
                    JsonToken.BEGIN_ARRAY -> JSONArray().apply {
                        reader.beginArray()
                        while (reader.hasNext()) {
                            require(depth == 1 && reader.peek() == JsonToken.BEGIN_OBJECT)
                            put(next(depth + 1))
                        }
                        reader.endArray()
                    }
                    JsonToken.STRING -> reader.nextString()
                    JsonToken.BOOLEAN -> reader.nextBoolean()
                    JsonToken.NUMBER -> reader.nextString().toLong()
                    JsonToken.NULL -> { reader.nextNull(); JSONObject.NULL }
                    else -> error("Invalid JSON token")
                }
            }
            (next(0) as JSONObject).also { require(reader.peek() == JsonToken.END_DOCUMENT) }
        }
        return TextFormatUtils.decode(root).also { data ->
            if (data.version == "3.0.0") {
                var remaining = MAX_BINARY
                for (a in data.attachments) {
                    if (a.fileSize > remaining) throw BackupTooLarge()
                    val encoded = data.attachmentData.getValue(a.id)
                    val decoded = Base64.decode(encoded, Base64.NO_WRAP)
                    require(decoded.size.toLong() == a.fileSize &&
                        Base64.encodeToString(decoded, Base64.NO_WRAP) == encoded)
                    remaining -= decoded.size
                }
            }
        }
    }

    private fun attachmentBytes(a: Attachment, remaining: Int): String {
        val file = File(a.localPath).canonicalFile
        require(file.parentFile == files.canonicalFile && file.isFile && file.length() == a.fileSize)
        val content = file.inputStream().use { it.bounded(remaining) }
        require(content.size.toLong() == a.fileSize)
        return Base64.encodeToString(content, Base64.NO_WRAP)
    }

    // All tables, including those without a UI subscriber, belong to the same Room snapshot.
    private suspend fun snapshot(): BackupData {
        val attachments = db.attachmentDao().getAllAttachmentsOnce().map { it.toDomain() }
        var remaining = MAX_BINARY
        val payload = attachments.associate { a ->
            if (a.fileSize > remaining) throw BackupTooLarge()
            val encoded = attachmentBytes(a, remaining)
            remaining -= a.fileSize.toInt()
            a.id to encoded
        }
        return BackupData(
            notes = db.noteDao().getNotesSync().map { it.toDomain() },
            folders = db.folderDao().getAllFoldersOnce().map { it.toDomain() },
            tags = db.tagDao().getAllTagsOnce().map { it.toDomain() },
            noteTags = db.noteTagDao().getAllNoteTagsOnce().map { it.noteId to it.tagId },
            settings = repo.settingsOf(db.settingDao().getAllSettingsOnce()).copy(
                profileNickname = AppSettings().profileNickname, profileAvatarPath = null
            ),
            templates = db.templateDao().getAllTemplatesOnce().map { it.toDomain() },
            noteRevisions = db.noteRevisionDao().getAllRevisionsOnce().map { it.toDomain() },
            links = db.linkDao().getAllLinksOnce().map { it.toDomain() },
            attachments = attachments.map { it.copy(localPath = "") },
            journalEntries = db.journalDao().getAllJournalEntriesOnce().map { it.toDomain() },
            attachmentData = payload
        ).also { it.validateReferences() }
    }

    private fun encode(data: BackupData): ByteArray {
        val bytes = TextFormatUtils.backupToJson(data).toByteArray()
        if (bytes.size > MAX_BYTES) throw BackupTooLarge()
        return bytes
    }

    suspend fun export(): ByteArray = withContext(Dispatchers.IO) {
        val data = db.withTransaction { snapshot() }
        encode(data).also { require(read(it.inputStream()) == data) }
    }

    private fun saveRecovery(data: BackupData) {
        try {
            check(recovery.isDirectory || recovery.mkdirs())
            val tmp = File.createTempFile("snapshot-", ".part", recovery)
            try {
                tmp.outputStream().use { it.write(encode(data)); it.fd.sync() }
                check(tmp.inputStream().use { read(it) } == data)
                check(tmp.renameTo(File(recovery, "${System.currentTimeMillis()}-${UUID.randomUUID()}.json")))
            } finally {
                tmp.delete()
            }
        } catch (_: Exception) {
            throw SafetyCopyFailed()
        }
    }

    fun latestRecovery(): File? = recovery.listFiles()?.filter { it.extension == "json" }?.maxByOrNull { it.name }

    suspend fun preview(stream: InputStream): RestorePlan = withContext(Dispatchers.IO) {
        val incoming = read(stream)
        db.withTransaction { plan(snapshot(), incoming) }
    }

    // Additions only. The user sees which note versions will be kept before choosing merge.
    private fun plan(current: BackupData, incoming: BackupData): RestorePlan {
        val local = current.attachments.associateBy { it.id }
        val data = if (incoming.version == "3.0.0") incoming else incoming.copy(
            attachmentData = incoming.attachments.associate { a ->
                if (local[a.id] != a) throw LegacyAttachmentMissing()
                a.id to current.attachmentData.getValue(a.id)
            }
        )
        var conflicts = 0
        val titles = mutableListOf<String>()
        fun <T : Any> added(old: List<T>, new: List<T>, key: (T) -> String): List<T> {
            val index = old.associateBy(key)
            return new.filter { item ->
                val previous = index[key(item)] ?: return@filter true
                if (previous != item || (item is Attachment &&
                        current.attachmentData[item.id] != data.attachmentData[item.id])) {
                    conflicts++
                    if (item is Note) titles.add(item.title.take(80))
                }
                false
            }
        }
        val edges = current.links.map { it.sourceNoteId to it.targetNoteId }.toSet()
        val existingTags = current.noteTags.toSet()
        val delta = data.copy(
            folders = added(current.folders, data.folders) { it.id },
            tags = added(current.tags, data.tags) { it.id },
            notes = added(current.notes, data.notes) { it.id },
            templates = added(current.templates, data.templates) { it.id },
            noteTags = data.noteTags.filterNot { it in existingTags },
            noteRevisions = added(current.noteRevisions, data.noteRevisions) { it.id },
            attachments = added(current.attachments, data.attachments) { it.id },
            journalEntries = added(current.journalEntries, data.journalEntries) { it.dateKey },
            links = added(current.links, data.links) { it.id }.filterNot {
                (it.sourceNoteId to it.targetNoteId) in edges
            }
        )
        return RestorePlan(data, delta, conflicts, titles)
    }

    suspend fun restore(preview: RestorePlan, mode: RestoreMode): BackupData = withContext(Dispatchers.IO) {
        val staged = mutableListOf<File>()
        try {
            db.withTransaction {
                val before = snapshot()
                val checked = plan(before, preview.source)
                require(checked == preview) // A concurrent edit must be reviewed again.
                val replace = mode == RestoreMode.REPLACE
                val data = if (replace) checked.source else checked.additions
                saveRecovery(before)
                // Publish only immutable, unique files. Room commits their paths together.
                val attachments = data.attachments.map { a ->
                    currentCoroutineContext().ensureActive()
                    check(files.isDirectory || files.mkdirs())
                    val file = File.createTempFile("restore-", ".bin", files)
                    staged.add(file)
                    val encoded = data.attachmentData.getValue(a.id)
                    file.outputStream().use {
                        it.write(Base64.decode(encoded, Base64.NO_WRAP))
                        it.fd.sync()
                    }
                    val saved = a.copy(localPath = file.absolutePath)
                    check(attachmentBytes(saved, MAX_BINARY) == encoded)
                    AttachmentEntity.fromDomain(saved)
                }
                if (replace) {
                    db.noteTagDao().clearAll()
                    db.linkDao().clearAll()
                    db.noteRevisionDao().clearAll()
                    db.journalDao().clearAll()
                    db.attachmentDao().clearAll()
                    db.noteDao().clearAll()
                    db.folderDao().clearAll()
                    db.tagDao().clearAll()
                    db.templateDao().clearAll()
                    restoreSettings(data.settings)
                }
                db.folderDao().insertFolders(data.folders.map { FolderEntity.fromDomain(it) })
                db.tagDao().insertTags(data.tags.map { TagEntity.fromDomain(it) })
                db.noteDao().insertNotes(data.notes.map { NoteEntity.fromDomain(it) })
                db.noteTagDao().insertNoteTags(data.noteTags.map { NoteTagEntity(it.first, it.second) })
                db.templateDao().insertTemplates(data.templates.map { TemplateEntity.fromDomain(it) })
                db.noteRevisionDao().insertRevisions(data.noteRevisions.map { NoteRevisionEntity.fromDomain(it) })
                db.linkDao().insertLinks(data.links.map { LinkEntity.fromDomain(it) })
                db.journalDao().insertEntries(data.journalEntries.map { JournalEntryEntity.fromDomain(it) })
                db.attachmentDao().insertAttachments(attachments)
                currentCoroutineContext().ensureActive()
                data
            }
        } catch (failure: Throwable) {
            // A cancellation may race the commit. Remove only new files proven unreferenced.
            withContext(NonCancellable) {
                for (file in staged) runCatching {
                    if (db.attachmentDao().getAttachmentByPath(file.absolutePath) == null) file.delete()
                }
            }
            throw failure
        }
    }

    private suspend fun restoreSettings(s: AppSettings) {
        val dao = db.settingDao()
        val allowed = mapOf(
            "theme" to s.theme, "accent" to s.accent, "compactMode" to s.compactMode,
            "isGridView" to s.isGridView, "fontSize" to s.fontSize, "defaultSort" to s.defaultSort,
            "folderSort" to s.folderSort, "autosaveIntervalMs" to s.autosaveIntervalMs,
            "editorFontFamily" to s.editorFontFamily, "language" to s.language,
            "historyRetentionCount" to s.historyRetentionCount, "defaultTemplateId" to s.defaultTemplateId
        )
        for ((key, value) in allowed) {
            if (value == null) dao.remove(key) else dao.insertSetting(SettingEntity(key, value.toString()))
        }
    }
}
