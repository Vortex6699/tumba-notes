package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.TumbaDatabase
import com.example.data.repository.*
import com.example.ui.theme.getStringsForLanguage
import com.example.ui.theme.local
import com.example.ui.theme.noteCount
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.example.data.model.AppSettings
import com.example.data.model.Attachment
import com.example.data.model.Folder
import com.example.data.model.JournalEntry
import com.example.data.model.Note
import com.example.data.model.NoteLink
import com.example.data.model.NoteRevision
import com.example.data.model.NoteTemplate
import com.example.data.model.SearchHistoryItem
import com.example.data.model.Tag
import com.example.data.model.ViewSection
import com.example.data.repository.TumbaRepository
import com.example.reminder.ReminderScheduler
import com.example.utils.TextFormatUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

sealed interface BackupState {
    data object Idle : BackupState
    data object Busy : BackupState
    data class Preview(val plan: RestorePlan) : BackupState
    data class Result(val message: String, val error: Boolean = false) : BackupState
}

data class FolderModalState(
    val isOpen: Boolean = false,
    val folderToEdit: Folder? = null,
    val parentFolderId: String? = null
)

data class TagModalState(
    val isOpen: Boolean = false,
    val tagToEdit: Tag? = null
)

data class ConfirmModalState(
    val isOpen: Boolean = false,
    val title: String = "",
    val message: String = "",
    val confirmLabel: String = "Confirm",
    val isDestructive: Boolean = true,
    val onConfirm: () -> Unit = {}
)

@OptIn(ExperimentalCoroutinesApi::class)
class TumbaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = TumbaDatabase.getDatabase(application, viewModelScope)
    val repository = TumbaRepository(database)

    val notes: StateFlow<List<Note>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<Folder>> = repository.allFolders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tags: StateFlow<List<Tag>> = repository.allTags
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val noteTagsMap: StateFlow<Map<String, List<String>>> = repository.allNoteTags
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val links: StateFlow<List<NoteLink>> = repository.allLinks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<NoteTemplate>> = repository.allTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attachments: StateFlow<List<Attachment>> = repository.allAttachments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<JournalEntry>> = repository.allJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val revisions: StateFlow<List<NoteRevision>> = repository.allRevisions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryItem>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val remindersNotes: StateFlow<List<Note>> = repository.getNotesWithReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentSection = MutableStateFlow(ViewSection.HOME)
    val currentSection: StateFlow<ViewSection> = _currentSection.asStateFlow()

    private val _selectedFolderId = MutableStateFlow<String?>(null)
    val selectedFolderId: StateFlow<String?> = _selectedFolderId.asStateFlow()

    private val _selectedTagId = MutableStateFlow<String?>(null)
    val selectedTagId: StateFlow<String?> = _selectedTagId.asStateFlow()

    private val _activeNoteId = MutableStateFlow<String?>(null)
    val activeNoteId: StateFlow<String?> = _activeNoteId.asStateFlow()

    private val _mobileViewMode = MutableStateFlow("home")
    val mobileViewMode: StateFlow<String> = _mobileViewMode.asStateFlow()

    private val _isSearchOpen = MutableStateFlow(false)
    val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isProfileOpen = MutableStateFlow(false)
    val isProfileOpen: StateFlow<Boolean> = _isProfileOpen.asStateFlow()

    private val _folderModalState = MutableStateFlow(FolderModalState())
    val folderModalState: StateFlow<FolderModalState> = _folderModalState.asStateFlow()

    private val _tagModalState = MutableStateFlow(TagModalState())
    val tagModalState: StateFlow<TagModalState> = _tagModalState.asStateFlow()

    private val _confirmModalState = MutableStateFlow(ConfirmModalState())
    val confirmModalState: StateFlow<ConfirmModalState> = _confirmModalState.asStateFlow()

    private val _saveStatus = MutableStateFlow("saved") // saved, saving, unsaved, error
    val saveStatus: StateFlow<String> = _saveStatus.asStateFlow()

    private val strings get() = getStringsForLanguage(settings.value.language)
    private val drafts = mutableMapOf<String, Note>()
    private val delays = mutableMapOf<String, Job>()
    private val draftLock = Mutex()
    private val store = BackupStore(database, application)
    private val _backup = MutableStateFlow<BackupState>(BackupState.Idle)
    val backup = _backup.asStateFlow()
    fun draft(note: Note) = drafts[note.id]?.let {
        note.copy(title = it.title, content = it.content, folderId = it.folderId, color = it.color)
    } ?: note

    // Active Note Revisions
    val activeNoteRevisions: StateFlow<List<NoteRevision>> = _activeNoteId.flatMapLatest { id ->
        if (id != null) repository.getRevisionsForNote(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Note Attachments
    val activeNoteAttachments: StateFlow<List<Attachment>> = _activeNoteId.flatMapLatest { id ->
        if (id != null) repository.getAttachmentsForNote(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Note Incoming Links
    val activeNoteIncomingLinks: StateFlow<List<NoteLink>> = _activeNoteId.flatMapLatest { id ->
        if (id != null) repository.getIncomingLinks(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Note Outgoing Links
    val activeNoteOutgoingLinks: StateFlow<List<NoteLink>> = _activeNoteId.flatMapLatest { id ->
        if (id != null) repository.getOutgoingLinks(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSection(section: ViewSection) {
        _currentSection.value = section
        _selectedFolderId.value = null
        _selectedTagId.value = null
        _mobileViewMode.value = when (section) {
            ViewSection.HOME -> "home"
            ViewSection.FOLDERS -> "folders"
            ViewSection.REMINDERS -> "reminders"
            else -> "list"
        }
    }

    fun selectFolder(folderId: String?) {
        _selectedFolderId.value = folderId
        _selectedTagId.value = null
        _currentSection.value = ViewSection.ALL
        _mobileViewMode.value = "list"
    }

    fun selectTag(tagId: String?) {
        _selectedTagId.value = tagId
        _selectedFolderId.value = null
        _currentSection.value = ViewSection.ALL
        _mobileViewMode.value = "list"
    }

    fun selectNote(noteId: String) {
        flushDrafts()
        _isSearchOpen.value = false
        _activeNoteId.value = noteId
        _mobileViewMode.value = "editor"
    }

    fun openNoteByTitle(title: String) {
        flushDrafts()
        viewModelScope.launch {
            val note = repository.findOrCreateNoteByTitle(title)
            _activeNoteId.value = note.id
            _mobileViewMode.value = "editor"
        }
    }

    fun navigateBackFromEditor() {
        flushDrafts()
        _activeNoteId.value = null
        _mobileViewMode.value = when (_currentSection.value) {
            ViewSection.HOME -> "home"
            ViewSection.FOLDERS -> "folders"
            ViewSection.REMINDERS -> "reminders"
            else -> "list"
        }
    }

    fun openProfile() { _isProfileOpen.value = true }
    fun closeProfile() { _isProfileOpen.value = false }

    fun updateProfile(nickname: String, avatarPath: String?) {
        viewModelScope.launch {
            repository.updateProfile(nickname, avatarPath)
        }
    }

    fun saveAvatarFromUri(uri: Uri, nickname: String) {
        val context = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val avatarFile = File(context.filesDir, "user_avatar.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(avatarFile).use { output ->
                        input.copyTo(output)
                    }
                }
                repository.updateProfile(nickname, avatarFile.absolutePath)
            } catch (e: Exception) {
                _saveStatus.value = "error"
            }
        }
    }

    fun toggleGridView() {
        viewModelScope.launch {
            val current = settings.value.isGridView
            repository.saveSetting("isGridView", (!current).toString())
        }
    }

    fun updateNoteColor(noteId: String, color: String) {
        viewModelScope.launch {
            repository.updateNoteColor(noteId, color)
        }
    }

    fun moveNoteToFolder(noteId: String, folderId: String?) {
        viewModelScope.launch {
            repository.moveNoteToFolder(noteId, folderId)
        }
    }

    fun createNewNote(folderId: String? = _selectedFolderId.value) {
        viewModelScope.launch {
            val note = repository.createNote(folderId = folderId, tagId = _selectedTagId.value,
                initialTitle = "", isFavorite = _currentSection.value == ViewSection.FAVORITES)
            _activeNoteId.value = note.id
            _mobileViewMode.value = "editor"
        }
    }

    fun debouncedSaveNote(note: Note, debounceMs: Long) {
        _saveStatus.value = "saving"
        drafts[note.id] = note
        delays.remove(note.id)?.cancel()
        delays[note.id] = viewModelScope.launch {
            delay(debounceMs)
            delays.remove(note.id)
            persistDraft(note.id)
        }
    }

    private suspend fun persistDraft(id: String) = draftLock.withLock {
        val note = drafts[id] ?: return@withLock
        try {
            repository.saveDraft(note)
            if (drafts[id] === note) drafts.remove(id)
            _saveStatus.value = if (drafts.isEmpty()) "saved" else "saving"
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (_: Exception) {
            _saveStatus.value = "error"
        }
    }

    private suspend fun drainDrafts() {
        delays.values.forEach { it.cancel() }
        delays.clear()
        drafts.keys.toList().forEach { persistDraft(it) }
    }

    fun flushDrafts() { viewModelScope.launch { drainDrafts() } }

    fun restoreRevision(revision: NoteRevision) {
        val noteId = _activeNoteId.value ?: return
        viewModelScope.launch {
            drainDrafts()
            draftLock.withLock { repository.restoreRevision(noteId, revision) }
            _saveStatus.value = "saved"
        }
    }

    fun saveActiveNoteSnapshot(note: Note, label: String = "Manual Snapshot") {
        viewModelScope.launch {
            _saveStatus.value = "saving"
            try {
                repository.saveNote(note, createRevision = true, label = label)
                _saveStatus.value = "saved"
            } catch (e: Exception) {
                _saveStatus.value = "error"
            }
        }
    }

    fun toggleFavorite(noteId: String) {
        viewModelScope.launch { repository.toggleFavorite(noteId) }
    }

    fun togglePin(noteId: String) {
        viewModelScope.launch { repository.togglePin(noteId) }
    }

    fun duplicateNote(note: Note) {
        flushDrafts()
        viewModelScope.launch {
            val duplicated = repository.duplicateNote(note)
            _activeNoteId.value = duplicated.id
            _mobileViewMode.value = "editor"
        }
    }

    fun archiveNote(noteId: String) {
        viewModelScope.launch {
            repository.archiveNote(noteId)
            if (_activeNoteId.value == noteId) {
                navigateBackFromEditor()
            }
        }
    }

    /** Stores the reminder and schedules its local, exact-when-allowed alarm. */
    fun setReminder(noteId: String, reminderAt: Long) {
        viewModelScope.launch {
            repository.setReminder(noteId, reminderAt)
            val note = repository.getNote(noteId)?.copy(reminderAt = reminderAt)
            if (note != null) {
                ReminderScheduler.scheduleReminder(getApplication(), note)
            }
        }
    }

    fun clearReminder(noteId: String) {
        viewModelScope.launch {
            repository.clearReminder(noteId)
            ReminderScheduler.cancelReminder(getApplication(), noteId)
        }
    }

    /** Re-arms every future reminder when the app comes back to the foreground. */
    fun rescheduleAllReminders() {
        viewModelScope.launch {
            runCatching {
                val notes = repository.getAllNotesOnce()
                ReminderScheduler.rescheduleAll(getApplication(), notes)
            }
        }
    }

    fun unarchiveNote(noteId: String) {
        viewModelScope.launch { repository.unarchiveNote(noteId) }
    }

    fun trashNote(noteId: String) {
        viewModelScope.launch {
            repository.trashNote(noteId)
            if (_activeNoteId.value == noteId) {
                navigateBackFromEditor()
            }
        }
    }

    fun restoreNote(noteId: String) {
        viewModelScope.launch { repository.restoreNote(noteId) }
    }

    fun confirmPermanentDelete(note: Note) {
        _confirmModalState.value = ConfirmModalState(
            isOpen = true,
            title = strings.deleteForever,
            message = "«${note.title.ifBlank { strings.untitledNote }}»\n" + strings.local(
                "Цю дію не можна скасувати.", "This cannot be undone.", "Это действие нельзя отменить."),
            confirmLabel = strings.deleteForever,
            isDestructive = true,
            onConfirm = {
                viewModelScope.launch {
                    repository.permanentDeleteNote(note.id)
                    if (_activeNoteId.value == note.id) {
                        navigateBackFromEditor()
                    }
                }
            }
        )
    }

    fun confirmEmptyTrash(notesInTrash: List<Note>) {
        if (notesInTrash.isEmpty()) return
        _confirmModalState.value = ConfirmModalState(
            isOpen = true,
            title = strings.emptyTrash,
            message = strings.local("Остаточно видалити всі нотатки з кошика?", "Permanently delete all trashed notes?", "Удалить все заметки из корзины навсегда?"),
            confirmLabel = strings.emptyTrash,
            isDestructive = true,
            onConfirm = {
                viewModelScope.launch {
                    repository.emptyTrash(notesInTrash)
                }
            }
        )
    }

    fun updateNoteTags(noteId: String, tagIds: List<String>) {
        viewModelScope.launch { repository.setNoteTags(noteId, tagIds) }
    }

    // Attachments Handling via SAF
    fun addAttachmentFromUri(uri: Uri, noteId: String? = _activeNoteId.value) {
        if (noteId == null) return
        val context = getApplication<Application>()
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val contentResolver = context.contentResolver
                val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"

                // Extract filename
                var fileName = "attachment-${System.currentTimeMillis()}"
                contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1 && cursor.moveToFirst()) {
                        fileName = cursor.getString(nameIndex)
                    }
                }

                // Copy to app internal storage
                val attachmentsDir = File(context.filesDir, "attachments").apply { mkdirs() }
                val targetFile = File(attachmentsDir, UUID.randomUUID().toString())

                var bytesCopied = 0L
                requireNotNull(contentResolver.openInputStream(uri)).use { input ->
                    FileOutputStream(targetFile).use { output ->
                        val buffer = ByteArray(8192)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            bytesCopied += read
                        }
                    }
                }

                repository.addAttachment(
                    noteId = noteId,
                    fileName = fileName.substringAfterLast('/').substringAfterLast('\\').filterNot(Char::isISOControl).ifBlank { "file" },
                    mimeType = mimeType,
                    localPath = targetFile.absolutePath,
                    fileSize = bytesCopied
                )
            } catch (e: Exception) {
                _saveStatus.value = "error"
            }
        }
    }

    fun deleteAttachment(attachment: Attachment) {
        viewModelScope.launch {
            repository.deleteAttachment(attachment.id)
        }
    }

    // Folders
    fun openFolderModal(folderToEdit: Folder? = null, parentFolderId: String? = null) {
        _folderModalState.value = FolderModalState(
            isOpen = true,
            folderToEdit = folderToEdit,
            parentFolderId = parentFolderId
        )
    }

    fun closeFolderModal() {
        _folderModalState.value = FolderModalState(isOpen = false)
    }

    fun saveFolder(folder: Folder) {
        viewModelScope.launch {
            repository.saveFolder(folder)
            closeFolderModal()
        }
    }

    fun toggleFolderPin(folder: Folder) {
        viewModelScope.launch { repository.toggleFolderPin(folder.id) }
    }

    fun sortFolders(order: String) {
        viewModelScope.launch { repository.saveSetting("folderSort", order) }
    }

    fun confirmDeleteFolder(folder: Folder) {
        _confirmModalState.value = ConfirmModalState(
            isOpen = true,
            title = strings.deleteFolder,
            message = "«${folder.name}»\n" + strings.local(
                "Нотатки залишаться в розділі «Без папки». Вкладені папки перемістяться на рівень вище.",
                "Notes will move to No folder. Subfolders will move up one level.",
                "Заметки останутся в разделе «Без папки». Вложенные папки переместятся на уровень выше."),
            confirmLabel = strings.deleteFolder,
            isDestructive = true,
            onConfirm = {
                viewModelScope.launch {
                    repository.deleteFolder(folder.id)
                    // Do not keep filtering by a folder that no longer exists
                    if (_selectedFolderId.value == folder.id) {
                        _selectedFolderId.value = null
                        _currentSection.value = ViewSection.ALL
                    }
                }
            }
        )
    }

    // Tags
    fun openTagModal(tagToEdit: Tag? = null) {
        _tagModalState.value = TagModalState(isOpen = true, tagToEdit = tagToEdit)
    }

    fun closeTagModal() {
        _tagModalState.value = TagModalState(isOpen = false)
    }

    fun saveTag(tag: Tag) {
        viewModelScope.launch {
            repository.saveTag(tag)
            closeTagModal()
        }
    }

    fun confirmDeleteTag(tag: Tag) {
        _confirmModalState.value = ConfirmModalState(
            isOpen = true,
            title = strings.deleteTag,
            message = strings.local("Вилучити тег з усіх нотаток?", "Unlink this tag from all notes?", "Убрать тег из всех заметок?") + " #${tag.name}",
            confirmLabel = strings.deleteTag,
            isDestructive = true,
            onConfirm = {
                viewModelScope.launch {
                    repository.deleteTag(tag.id)
                    // Do not keep filtering by a tag that no longer exists
                    if (_selectedTagId.value == tag.id) {
                        _selectedTagId.value = null
                        _currentSection.value = ViewSection.ALL
                    }
                }
            }
        )
    }

    // Settings
    fun updateTheme(theme: String) {
        viewModelScope.launch { repository.saveSetting("theme", theme) }
    }

    fun updateAccent(accent: String) {
        viewModelScope.launch { repository.saveSetting("accent", accent) }
    }

    fun updateCompactMode(compact: Boolean) {
        viewModelScope.launch { repository.saveSetting("compactMode", compact.toString()) }
    }

    fun updateFontSize(fontSize: String) {
        viewModelScope.launch { repository.saveSetting("fontSize", fontSize) }
    }

    /** Remembers the sort order the user picked so the list opens the same way next time. */
    fun updateDefaultSort(sort: String) {
        viewModelScope.launch { repository.saveSetting("defaultSort", sort) }
    }

    fun updateEditorFontFamily(font: String) {
        viewModelScope.launch { repository.saveSetting("editorFontFamily", font) }
    }

    fun updateLanguage(lang: String) {
        viewModelScope.launch { repository.saveSetting("language", lang) }
    }

    fun updateAutosaveInterval(ms: Long) {
        viewModelScope.launch { repository.saveSetting("autosaveIntervalMs", ms.toString()) }
    }

    fun openSettings() { _isSettingsOpen.value = true }
    fun closeSettings() { _isSettingsOpen.value = false }
    fun openSearch() { _isSearchOpen.value = true }
    fun closeSearch() { _isSearchOpen.value = false }

    fun recordSearchQuery(query: String) {
        viewModelScope.launch { repository.addSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun dismissBackup() {
        if (_backup.value != BackupState.Busy) _backup.value = BackupState.Idle
    }

    private fun backupTask(block: suspend () -> BackupState) {
        if (_backup.value == BackupState.Busy) return
        _backup.value = BackupState.Busy
        viewModelScope.launch {
            _backup.value = try {
                drainDrafts()
                check(drafts.isEmpty())
                block()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (failure: Exception) {
                val message = when (failure) {
                    is SafetyCopyFailed -> strings.local("Не вдалося перевірити локальну копію. Відновлення зупинено.",
                        "Could not verify the safety copy. Restore stopped.", "Не удалось проверить локальную копию. Восстановление остановлено.")
                    is LegacyAttachmentMissing -> strings.local("У старому файлі є лише шляхи до вкладень. Потрібні оригінальні вкладення на цьому пристрої.",
                        "This old backup needs the original attachments on this device.", "Нужны исходные вложения на этом устройстве.")
                    is BackupTooLarge -> strings.local("Перевищено ліміт для JSON (16 МіБ), вкладень (10 МіБ) або тексту одного запису (1,5 МіБ).",
                        "Limit exceeded (16 MiB JSON, 10 MiB attachments or 1.5 MiB text per record).", "Превышен лимит для JSON (16 МиБ), вложений (10 МиБ) или текста одной записи (1,5 МиБ).")
                    else -> strings.local("Не вдалося завершити операцію. Перевірте формат копії, доступ і вільне місце.",
                        "Operation failed. Check the backup format, access and free space.",
                        "Ошибка операции. Проверьте формат файла, доступ и свободное место.")
                }
                BackupState.Result(message, true)
            }
        }
    }

    fun exportBackup(uri: Uri) = backupTask {
        val output = store.export()
        withContext(Dispatchers.IO) {
            val resolver = getApplication<Application>().contentResolver
            requireNotNull(resolver.openOutputStream(uri, "wt")).use { it.write(output); it.flush() }
        }
        BackupState.Result(strings.local("Резервну копію створено.", "Backup saved.", "Резервная копия создана."))
    }

    fun sendJson(copy: Boolean) = backupTask {
        val context = getApplication<Application>()
        val bytes = store.export()
        if (copy) {
            if (bytes.size > 200000) return@backupTask BackupState.Result(strings.local(
                "Для великої копії скористайтеся збереженням у файл.", "Save this large backup to a file.",
                "Сохраните большую копию в файл."), true)
            val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("TUMBA NOTES", bytes.toString(Charsets.UTF_8)))
            BackupState.Result(strings.backupCopied)
        } else {
            val file = withContext(Dispatchers.IO) {
                val dir = File(context.cacheDir, "shared").apply { mkdirs() }
                File(dir, "TUMBA-Notes.json").apply { writeBytes(bytes) }
            }
            val uri = androidx.core.content.FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(intent, strings.shareFile)
                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK))
            BackupState.Idle
        }
    }

    fun previewBackup(uri: Uri? = null, json: String? = null) = backupTask {
        withContext(Dispatchers.IO) {
            val stream = when {
                uri != null -> getApplication<Application>().contentResolver.openInputStream(uri)
                json != null -> json.byteInputStream()
                else -> store.latestRecovery()?.inputStream()
            }
            BackupState.Preview(requireNotNull(stream).use { store.preview(it) })
        }
    }

    fun hasRecovery() = store.latestRecovery() != null

    fun restore(mode: RestoreMode) {
        val plan = (_backup.value as? BackupState.Preview)?.plan ?: return
        backupTask {
            val old = notes.value
            val applied = store.restore(plan, mode)
            if (mode == RestoreMode.REPLACE) old.filter { it.reminderAt != null }.forEach {
                runCatching { ReminderScheduler.cancelReminder(getApplication(), it.id) }
            }
            rescheduleAllReminders()
            _activeNoteId.value = null
            selectSection(ViewSection.HOME)
            BackupState.Result(strings.local("Відновлення завершено", "Restore complete", "Восстановление завершено") +
                " · " + strings.noteCount(applied.notes.size) + " · " + strings.folders + " " + applied.folders.size +
                " · " + strings.tags + " " + applied.tags.size + " · " + strings.attachments + " " + applied.attachments.size)
        }
    }

    fun confirmClearAllData() {
        _confirmModalState.value = ConfirmModalState(
            isOpen = true,
            title = strings.clearAllData,
            message = strings.clearAllDataDesc,
            confirmLabel = strings.clearAllData,
            isDestructive = true,
            onConfirm = {
                viewModelScope.launch {
                    repository.clearAllData()
                    _activeNoteId.value = null
                    _selectedFolderId.value = null
                    _selectedTagId.value = null
                    _currentSection.value = ViewSection.HOME
                    _mobileViewMode.value = "home"
                }
            }
        )
    }

    fun closeConfirmModal() {
        _confirmModalState.value = ConfirmModalState(isOpen = false)
    }
}
