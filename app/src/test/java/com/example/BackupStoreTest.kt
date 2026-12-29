package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.repository.*
import com.example.utils.TextFormatUtils
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupStoreTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var db: TumbaDatabase
    private lateinit var repo: TumbaRepository
    private lateinit var store: BackupStore
    private val name = "test-${UUID.randomUUID()}.db"
    private val content = "Рядок\n\n**Абзац** [сайт](https://example.org/a?q=x#b)\n[[Друга]]\n"
    private val binary = byteArrayOf(0, 1, -1, 127, -128)

    @Before fun open() {
        db = Room.databaseBuilder(context, TumbaDatabase::class.java, name).allowMainThreadQueries().build()
        repo = TumbaRepository(db)
        store = BackupStore(db, context)
    }

    @After fun close() { db.close() }

    private suspend fun fixture() {
        repo.saveFolder(Folder("parent", "Батьківська", isPinned = true))
        repo.saveFolder(Folder("f", "Робота", parentId = "parent"))
        repo.saveTag(Tag("tag", "список"))
        db.noteDao().insertNotes(listOf(
            NoteEntity.fromDomain(Note("n", "Перша", content, "f", true, true, reminderAt = 2000000000000L)),
            NoteEntity.fromDomain(Note("n2", "Друга", "Дані", "parent"))
        ))
        repo.setNoteTags("n", listOf("tag"))
        db.noteRevisionDao().insertRevision(NoteRevisionEntity("rev","n","Перша","версія",100,"v1"))
        db.linkDao().insertLinks(listOf(LinkEntity("link","n","n2",200)))
        db.journalDao().insertEntry(JournalEntryEntity("2026-01-01","n",100,200))
        repo.saveTemplate(NoteTemplate("tpl", "Список", content = "[ ] Тест"))
        repo.saveSetting("folderSort", "count")
        repo.saveSetting("language", "en")
        repo.saveSetting("private-test", "DO_NOT_EXPORT")
        repo.updateProfile("LOCAL_USER", "/never/export")
        val file = File(File(context.filesDir,"attachments").apply { mkdirs() }, "original.bin")
        file.writeBytes(binary)
        repo.addAttachment("n", "demo.bin", "application/octet-stream", file.absolutePath, file.length())
    }

    private suspend fun rejected(block: suspend () -> Any?) {
        try { block(); fail("Expected validation or storage failure") } catch (_: Exception) {}
    }

    @Test fun roundTripAndReopen() = runBlocking {
        fixture()
        val bytes = store.export()
        val json = bytes.toString(Charsets.UTF_8)
        assertFalse(json.contains("DO_NOT_EXPORT") || json.contains("LOCAL_USER") || json.contains("/never") || json.contains("localPath"))
        val original = store.read(bytes.inputStream())
        val source = db
        val targetName = "empty-${UUID.randomUUID()}.db"
        fun target() = Room.databaseBuilder(context, TumbaDatabase::class.java,targetName).allowMainThreadQueries().build()
        val clean = target()
        val receiver = BackupStore(clean, context)
        val plan = receiver.preview(bytes.inputStream())
        assertEquals(2, plan.additions.notes.size)
        receiver.restore(plan, RestoreMode.REPLACE)
        assertEquals(content, clean.noteDao().getNoteById("n")?.content)
        source.close()
        clean.close()
        db = target()
        val reopened = BackupStore(db, context)
        val restored = reopened.read(reopened.export().inputStream())
        assertEquals(original, restored.copy(timestamp = original.timestamp))
        val attachment = db.attachmentDao().getAllAttachmentsOnce().single()
        assertArrayEquals(binary, File(attachment.localPath).readBytes())
        assertTrue(File(attachment.localPath).name.startsWith("restore-"))
        assertTrue(restored.notes.first { it.id == "n" }.isFavorite)
        assertTrue(restored.folders.first { it.id == "parent" }.isPinned)
    }

    @Test fun mergeKeepsLocalAndDoesNotDuplicate() = runBlocking {
        fixture()
        val original = store.export()
        repo.saveDraft(repo.getNote("n")!!.copy(content = "Локальна зміна"))
        val extra = repo.createNote(initialTitle = "Лише тут")
        repo.saveSetting("language","uk")
        repo.permanentDeleteNote("n2")
        val preview = store.preview(original.inputStream())
        assertEquals(listOf("Перша"), preview.conflictingNotes)
        assertEquals(listOf("n2"), preview.additions.notes.map { it.id })
        store.restore(preview, RestoreMode.MERGE)
        assertEquals("Локальна зміна", repo.getNote("n")!!.content)
        assertNotNull(repo.getNote(extra.id))
        assertEquals("uk",db.settingDao().getSettingValue("language"))
        val again = store.preview(original.inputStream())
        assertTrue(again.additions.notes.isEmpty() && again.additions.attachments.isEmpty())
        store.restore(again, RestoreMode.MERGE)
        assertEquals(3, db.noteDao().getNoteCount())
        assertEquals(1, db.linkDao().getAllLinksOnce().size)
        assertEquals(1, db.attachmentDao().getAllAttachmentsOnce().size)
    }

    @Test fun safetyCopyFailureAndTransactionRollback() = runBlocking {
        fixture()
        val original = store.export()
        val local = repo.createNote(initialTitle = "Локальна")
        val before = store.read(store.export().inputStream())
        val plan = store.preview(original.inputStream())
        assertNotNull(repo.getNote(local.id)) // preview is read only
        val blocked = BackupStore(db, context, File.createTempFile("blocked", ".bin", context.cacheDir))
        rejected { blocked.restore(plan, RestoreMode.REPLACE) }
        assertNotNull(repo.getNote(local.id))
        val files = File(context.filesDir, "attachments").list()!!.toSet()
        db.openHelper.writableDatabase.execSQL("CREATE TRIGGER abort_test BEFORE INSERT ON attachments BEGIN SELECT RAISE(ABORT,'test'); END")
        rejected { store.restore(plan, RestoreMode.REPLACE) }
        assertEquals(files, File(context.filesDir, "attachments").list()!!.toSet())
        assertEquals(before, store.read(store.export().inputStream()).copy(timestamp = before.timestamp))
        assertEquals(before, store.latestRecovery()!!.inputStream().use { store.read(it) }.copy(timestamp = before.timestamp))
        db.openHelper.writableDatabase.execSQL("DROP TRIGGER abort_test")
        store.restore(plan, RestoreMode.REPLACE)
        assertNull(repo.getNote(local.id))
        assertEquals("DO_NOT_EXPORT",db.settingDao().getSettingValue("private-test"))
        assertEquals("LOCAL_USER",db.settingDao().getSettingValue("profileNickname"))
    }

    @Test fun malformedAndUnsafeFilesRejectedBeforeWriting() = runBlocking {
        fixture()
        val original = store.export().toString(Charsets.UTF_8)
        val bad = listOf("", "{}", "[]", "{broken", original + "{}", original.dropLast(2),
            original.replaceFirst("{", "{\"version\":\"3.0.0\","),
            JSONObject(original).put("version","99.0.0").toString(),
            JSONObject(original).apply { getJSONArray("notes").put(getJSONArray("notes").getJSONObject(0)) }.toString(),
            JSONObject(original).apply { getJSONArray("notes").getJSONObject(0).put("isPinned","false") }.toString(),
            JSONObject(original).apply { getJSONArray("noteTags").getJSONObject(0).put("noteId","missing") }.toString(),
            JSONObject(original).apply { getJSONArray("folders").getJSONObject(0).put("parentId","f") }.toString(),
            JSONObject(original).apply { getJSONArray("attachments").getJSONObject(0).put("fileName","../outside") }.toString(),
            JSONObject(original).apply { getJSONArray("attachments").getJSONObject(0).put("data","AAAA") }.toString())
        bad.forEach { json -> rejected { store.preview(json.byteInputStream()) } }
        val oversizedRow = JSONObject(original).apply {
            getJSONArray("notes").getJSONObject(0).put("content", "ї".repeat(800000))
        }
        rejected { store.preview(oversizedRow.toString().byteInputStream()) }
        rejected { store.preview(ByteArray(BackupStore.MAX_BYTES + 1).inputStream()) }
        assertEquals(content, repo.getNote("n")!!.content)
        assertEquals(2, db.noteDao().getNoteCount())
    }

    // Generated with TextFormatUtils.backupToJson from GitHub commit 3a1ea66 (app 1.2.3).
    @Test fun actualLegacyExporterFixture() = runBlocking {
        val bytes = requireNotNull(javaClass.getResourceAsStream("/export-1.2.3.json")).use { it.readBytes() }
        val plan = store.preview(bytes.inputStream())
        assertEquals("2.0.0",plan.source.version)
        store.restore(plan, RestoreMode.REPLACE)
        val note = repo.getNote("n1")!!
        assertEquals("**Текст**\n\n[[Друга]]",note.content)
        assertTrue(note.isFavorite && note.isPinned)
        assertEquals("folder",note.folderId)
        assertEquals(listOf("t"),db.noteTagDao().getTagIdsForNote("n1"))
        assertEquals("n2",db.linkDao().getAllLinksOnce().single().targetNoteId)
        assertEquals("n1",db.journalDao().getAllJournalEntriesOnce().single().noteId)
        assertEquals("true",db.settingDao().getSettingValue("compactMode"))
        assertTrue(store.preview(bytes.inputStream()).additions.notes.isEmpty())
    }

    @Test fun oldFormatsAndMissingLocalAttachments() = runBlocking {
        fixture()
        val old = JSONObject(store.export().toString(Charsets.UTF_8)).apply {
            put("version", "2.0.0")
            getJSONArray("attachments").getJSONObject(0).apply {
                remove("data")
                put("localPath", "/do/not/use")
            }
            getJSONObject("settings").put("profileAvatarPath", "/do/not/use")
        }
        val legacy = store.preview(old.toString().byteInputStream())
        assertNull(legacy.source.settings.profileAvatarPath)
        assertTrue(legacy.source.attachments.single().localPath.isEmpty())
        db.attachmentDao().clearAll()
        rejected { store.preview(old.toString().byteInputStream()) }
        old.getJSONArray("attachments").remove(0)
        val plan = store.preview(old.toString().byteInputStream())
        store.restore(plan, RestoreMode.REPLACE)
        assertEquals(content, repo.getNote("n")!!.content)
    }

    @Test fun folderOperationsAndEditorWrites() = runBlocking {
        fixture()
        repo.toggleFolderPin("f")
        val old = db.folderDao().getAllFoldersOnce().first { it.id == "f" }
        repo.saveFolder(Folder("f", "Довга назва ".repeat(30), "parent"))
        val edited = db.folderDao().getAllFoldersOnce().first { it.id == "f" }
        assertTrue(edited.isPinned)
        assertEquals(old.createdAt, edited.createdAt)
        val note = repo.createNote(folderId = "f", initialTitle = "План")
        repo.toggleFavorite(note.id)
        repo.togglePin(note.id)
        repo.saveDraft(note.copy(content = "Новий текст\n\n"))
        val saved = repo.getNote(note.id)!!
        assertTrue(saved.isFavorite && saved.isPinned && saved.content.endsWith("\n\n"))
        repo.moveNoteToFolder(note.id, null)
        assertNull(repo.getNote(note.id)?.folderId)
        repo.moveNoteToFolder(note.id, "parent")
        repo.deleteFolder("parent")
        assertNull(repo.getNote(note.id)?.folderId)
        assertNull(db.folderDao().getAllFoldersOnce().single().parentId)
        assertEquals("f",repo.getNote("n")!!.folderId)
        assertEquals(3,db.noteDao().getNoteCount())
    }
}
