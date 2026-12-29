package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import com.example.data.local.TumbaDatabase
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import com.example.data.model.*
import com.example.ui.components.TumbaRichEditText
import com.example.ui.theme.UkrainianStrings as uk
import com.example.ui.viewmodel.BackupState
import com.example.ui.viewmodel.TumbaViewModel
import com.example.utils.RichTextConverter
import com.example.utils.TextFormatUtils
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33], qualifiers = "uk-rUA-w390dp-h800dp-port-xhdpi")
class MonochromeUiTest {
    // Give each Activity a separate Room database in the shared Robolectric VM.
    @get:Rule(order = 0) val database = object : org.junit.rules.ExternalResource() {
        private val instance = TumbaDatabase::class.java.getDeclaredField("INSTANCE").apply {
            isAccessible = true
        }

        override fun before() {
            (instance.get(null) as? TumbaDatabase)?.close()
            val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
            instance.set(null, androidx.room.Room.inMemoryDatabaseBuilder(context, TumbaDatabase::class.java).build())
        }

        override fun after() {
            (instance.get(null) as? TumbaDatabase)?.close()
            instance.set(null, null)
        }
    }

    @get:Rule(order = 1) val ui = createAndroidComposeRule<MainActivity>()
    private val vm get() = ViewModelProvider(ui.activity)[TumbaViewModel::class.java]

    private fun awaitRoom(ready: () -> Boolean) {
        // Room posts invalidations through Android's main looper, paused in Robolectric.
        try {
            ui.waitUntil(12000) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper())
                    .idleFor(20, java.util.concurrent.TimeUnit.MILLISECONDS)
                ready()
            }
        } catch (failure: ComposeTimeoutException) {
            val model = vm
            val counts = runBlocking {
                val db = TumbaDatabase.getDatabase(ui.activity, this)
                listOf(db.noteDao().getNoteCount(), db.noteTagDao().getAllNoteTagsOnce().size)
            }
            throw AssertionError("Room notes/tags=$counts, UI notes=${model.notes.value.size}, " +
                "tags=${model.noteTagsMap.value.size}, folders=${model.folders.value.size}, " +
                "lifecycle=${ui.activity.lifecycle.currentState}, backup=${model.backup.value.javaClass.simpleName}", failure)
        }
        ui.waitForIdle()
    }

    private fun save(name: String, bmp: Bitmap) {
        val dir = File("build/screenshots").also { it.mkdirs() }
        File(dir, "$name.png").outputStream().use {
            check(bmp.compress(Bitmap.CompressFormat.PNG,100,it))
        }
    }

    private fun capture(name: String, dialog: Boolean = false) {
        ui.waitForIdle()
        ui.runOnIdle {
            val view = if (dialog) {
                requireNotNull(org.robolectric.shadows.ShadowDialog.getLatestDialog().window).decorView
            } else ui.activity.window.decorView
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            save(name, bitmap)
        }
    }

    private fun View.findEditor(): TumbaRichEditText? {
        if (this is TumbaRichEditText) return this
        if (this is ViewGroup) for (i in 0 until childCount) {
            getChildAt(i).findEditor()?.let { return it }
        }
        return null
    }

    @Test fun homeEditorFoldersAndRecovery() {
        ui.waitForIdle()
        val model = vm
        val repo = model.repository
        val plain = "Оновити дизайн застосунків.\nПідготувати нові функції.\nПеревірити резервні копії."
        val first = runBlocking {
            listOf("TUMBA", "Python", "Навчання", "Особисте").forEachIndexed { i, title ->
                repo.saveFolder(Folder("f$i", title, isPinned = i == 0))
            }
            repo.saveTag(Tag("design", "дизайн"))
            repo.saveTag(Tag("features", "функції"))
            repo.createNote("f1", initialTitle = "Python", initialContent = "Нотатки з вивчення Python")
            repo.createNote("f2", initialTitle = "План на тиждень", initialContent = "Завдання, пріоритети, зустрічі")
            val n = repo.createNote("f0", initialTitle = "Ідеї для TUMBA", initialContent = plain)
            repo.setNoteTags(n.id, listOf("design", "features"))
            n
        }
        awaitRoom { model.notes.value.size == 3 && model.noteTagsMap.value[first.id]?.size == 2 }
        capture("01-home")
        ui.onNodeWithText(first.title).assertIsDisplayed()
        ui.onNodeWithText(first.title).performClick()
        ui.onNodeWithTag("editor_title_input").assertExists()
        capture("02-editor")
        ui.runOnIdle {
            val edit = requireNotNull(ui.activity.window.decorView.findEditor())
            assertTrue(edit.lineHeight / edit.textSize in 1.25f..1.4f)
            assertEquals(plain,edit.text.toString())
        }
        ui.onNodeWithTag("editor_back_button").performClick()
        ui.onNodeWithContentDescription(uk.foldersAndTags).performClick()
        ui.onNodeWithText(uk.noFolder).assertIsDisplayed()
        capture("03-folders")
        ui.onNodeWithText("Python").performClick()
        ui.onNodeWithTag("home_fab_new_note").performClick()
        awaitRoom { model.notes.value.size == 4 }
        ui.onNodeWithTag("editor_title_input").performTextInput("Чернетка")
        ui.runOnIdle {
            val edit = requireNotNull(ui.activity.window.decorView.findEditor())
            edit.requestFocus()
            edit.append("новий\n\nрядок")
            edit.setSelection(0,5)
            assertEquals(0,edit.selectionStart)
            assertEquals(5,edit.selectionEnd)
        }
        ui.onNodeWithTag("editor_pin_button").performClick()
        ui.onNodeWithTag("editor_back_button").performClick()
        awaitRoom { model.notes.value.any { it.title == "Чернетка" && it.isPinned } }
        val draft = model.notes.value.first { it.title == "Чернетка" }
        assertEquals("f1", draft.folderId)
        assertEquals("новий\n\nрядок", draft.content)
        ui.runOnIdle { model.selectSection(ViewSection.HOME); model.openSettings() }
        ui.onNodeWithTag("backup_import").assertExists()
        capture("04-settings", true)
        val json = TextFormatUtils.backupToJson(BackupData(notes = listOf(first.copy(content = "Змінено")),
            folders = listOf(Folder("f0", "TUMBA")), tags = emptyList(), noteTags = emptyList(), settings = AppSettings()))
        ui.runOnIdle { model.previewBackup(json = json) }
        awaitRoom { model.backup.value !is BackupState.Busy }
        assertTrue(model.backup.value is BackupState.Preview)
        ui.onNodeWithText(uk.replaceDatabase).assertExists()
        capture("05-restore", true)
        ui.onNodeWithText(uk.replaceDatabase).performClick()
        ui.onNodeWithTag("confirm_dialog_action_button").assertExists()
        ui.onNodeWithText(uk.cancel).performClick()
        ui.onNodeWithText(uk.cancel).performClick()
        assertEquals(4, model.notes.value.size)
        assertEquals(plain,runBlocking { repo.getNote(first.id)!!.content })
        // Confirm the same plan and check the refreshed home plus the safety copy.
        ui.runOnIdle { model.previewBackup(json = json) }
        awaitRoom { model.backup.value !is BackupState.Busy }
        ui.onNodeWithText(uk.replaceDatabase).performClick()
        ui.onNodeWithTag("confirm_dialog_action_button").performClick()
        awaitRoom { model.backup.value is BackupState.Result && model.notes.value.size == 1 }
        assertFalse((model.backup.value as BackupState.Result).error)
        ui.onNodeWithText(uk.done).performClick()
        ui.onNodeWithText("Змінено").assertIsDisplayed()
        ui.runOnIdle { model.previewBackup() }
        awaitRoom { model.backup.value !is BackupState.Busy }
        val previous = (model.backup.value as BackupState.Preview).plan.source
        assertEquals(4, previous.notes.size)
        assertEquals(plain, previous.notes.single { it.id == first.id }.content)
        ui.runOnIdle {
            val icon = ui.activity.getDrawable(R.mipmap.ic_launcher)!!
            val bmp = Bitmap.createBitmap(432,432,Bitmap.Config.ARGB_8888)
            icon.setBounds(0,0,432,432)
            icon.draw(Canvas(bmp))
            save("06-launcher",bmp)
        }
    }

    @Test fun searchAndRecoverFromTrash() {
        val model = vm
        val repo = model.repository
        val note = runBlocking {
            repo.saveFolder(Folder("f", "Робота"))
            repo.saveTag(Tag("t", "активне"))
            val result = repo.createNote("f", initialTitle = "Квитки", initialContent = "Потяг до Львова")
            repo.setNoteTags(result.id, listOf("t"))
            repo.createNote(initialTitle = "Інше")
            result
        }
        awaitRoom { model.notes.value.size == 2 && model.noteTagsMap.value[note.id]?.size == 1 }
        ui.onNodeWithTag("home_search_button").performClick()
        val dialog = hasAnyAncestor(isDialog())
        val field = ui.onNode(hasSetTextAction() and dialog)
        for (query in listOf("квитки", "ЛЬВОВА", "Робота", "активне")) {
            field.performTextReplacement(query)
            ui.onNode(hasText(note.title) and dialog).assertIsDisplayed()
            ui.onNode(hasText("Інше") and dialog).assertDoesNotExist()
        }
        ui.onNode(hasText(note.title) and dialog).performClick()
        ui.onNodeWithTag("editor_title_input").assertIsDisplayed()
        ui.onNodeWithTag("editor_back_button").performClick()
        ui.runOnIdle { model.archiveNote(note.id) }
        awaitRoom { model.notes.value.any { it.id == note.id && it.isArchived } }
        ui.onNodeWithText(note.title).assertDoesNotExist()
        ui.runOnIdle { model.unarchiveNote(note.id) }
        awaitRoom { model.notes.value.any { it.id == note.id && !it.isArchived } }
        ui.runOnIdle { model.trashNote(note.id) }
        awaitRoom { model.notes.value.any { it.id == note.id && it.inTrash } }
        ui.onNodeWithText(note.title).assertDoesNotExist()
        ui.runOnIdle { model.restoreNote(note.id) }
        awaitRoom { model.notes.value.any { it.id == note.id && !it.inTrash } }
        ui.onNodeWithText(note.title).assertIsDisplayed()
        assertEquals(note.content, runBlocking { repo.getNote(note.id)!!.content })
    }

    @Test fun launcherLayersFitTheSafeCircle() {
        ui.runOnIdle {
            for (id in listOf(R.drawable.ic_launcher_foreground, R.drawable.ic_launcher_monochrome)) {
                val layer = requireNotNull(ui.activity.getDrawable(id))
                val image = Bitmap.createBitmap(432,432,Bitmap.Config.ARGB_8888)
                layer.setBounds(0,0,432,432)
                layer.draw(Canvas(image))
                var pixels = 0
                for (y in 0 until 432) for (x in 0 until 432) {
                    if (image.getPixel(x,y) ushr 24 == 0) continue
                    pixels++
                    val dx = x + .5 - 216
                    val dy = y + .5 - 216
                    assertTrue(dx*dx + dy*dy <= 132*132)
                }
                assertTrue(pixels > 5000)
            }
        }
    }

    @Test fun safUsesDocumentContracts() {
        val model = vm
        ui.runOnIdle { model.openSettings() }
        ui.onNodeWithTag("backup_import").performClick()
        val activity = org.robolectric.Shadows.shadowOf(ui.activity)
        val picker = requireNotNull(activity.nextStartedActivityForResult)
        assertEquals(android.content.Intent.ACTION_OPEN_DOCUMENT, picker.intent.action)
        ui.runOnIdle { activity.receiveResult(picker.intent,android.app.Activity.RESULT_CANCELED,null) }
        assertTrue(model.backup.value is BackupState.Idle)
        ui.onNodeWithTag("backup_export").performClick()
        val creator = requireNotNull(activity.nextStartedActivityForResult)
        assertEquals(android.content.Intent.ACTION_CREATE_DOCUMENT, creator.intent.action)
        assertEquals("application/json", creator.intent.type)
    }

    @Test
    @Config(sdk = [33], qualifiers = "uk-rUA-w320dp-h568dp-port-xhdpi", fontScale = 1.5f)
    fun smallDisplayAndManyFolders() {
        val model = vm
        ui.waitForIdle()
        ui.onNodeWithTag("home_add_folder").assertIsDisplayed()
        ui.onNodeWithTag("home_fab_new_note").assertIsDisplayed()
        runBlocking {
            repeat(24) { model.repository.saveFolder(Folder("s$it", "Папка $it " + "довга назва ".repeat(10))) }
            model.repository.createNote("s0", initialTitle = "Останній запис", initialContent = "абзац\n".repeat(2000))
        }
        awaitRoom { model.folders.value.size == 24 && model.notes.value.size == 1 }
        ui.onNodeWithText("Останній запис").performScrollTo().performClick()
        ui.onNodeWithTag("editor_title_input").assertIsDisplayed()
        ui.runOnIdle {
            val field = requireNotNull(ui.activity.window.decorView.findEditor())
            assertTrue(field.height > 0 && field.lineCount >= 2000)
            field.setSelection(0,5)
            assertTrue(field.onTextContextMenuItem(android.R.id.copy))
            field.setSelection(field.length())
            assertTrue(field.onTextContextMenuItem(android.R.id.paste))
            assertTrue(field.text.endsWith("абзац"))
        }
    }

    @Test fun formattingBlankLinesAndWrapping() {
        val url = "https://example.org/" + "a".repeat(350)
        val raw = "Перший\n\n**Жирний**\n[сайт]($url)\n$url\n\n"
        val rendered = RichTextConverter.fromFormattedString(raw)
        assertEquals(raw,RichTextConverter.toFormattedString(rendered))
        ui.runOnIdle {
            val view = TumbaRichEditText(ui.activity).apply {
                textSize = 22f
                includeFontPadding = false
                setHorizontallyScrolling(false)
                applyTextLeading()
                setText(rendered)
            }
            view.measure(View.MeasureSpec.makeMeasureSpec(480,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(720,View.MeasureSpec.EXACTLY))
            view.layout(0,0,480,720)
            assertTrue(view.lineCount > 10)
            assertTrue(view.lineHeight / view.textSize in 1.25f..1.4f)
            view.changeReadMode(true)
            assertNull(view.keyListener)
            view.changeReadMode(false)
            assertNotNull(view.keyListener)
            assertEquals(raw,RichTextConverter.toFormattedString(view.text))
        }
    }
}
