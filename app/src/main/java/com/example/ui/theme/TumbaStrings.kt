package com.example.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

interface TumbaStrings {
    // Bottom nav & sections
    val home: String
    val notes: String
    val folders: String
    val favorites: String
    val settings: String
    val allNotes: String
    val recentNotes: String
    val noteHistory: String
    val yesterday: String
    val archive: String
    val trash: String
    val tags: String
    val calendar: String
    val graph: String
    val templates: String
    val analytics: String
    val newNote: String
    val newFolder: String
    val newTag: String
    val quickSearch: String
    val settingsAndData: String
    // 1.3.0 minimal settings
    val settingsTitle: String
    val settingsSubtitle: String
    val appearanceSection: String
    val languageSection: String
    val dataSection: String
    val themeDark: String
    val themeLight: String
    val about: String
    val versionLabel: String
    val offlineNotice: String
    val onDevice: String
    // Dashboard
    val personalKnowledgeBase: String
    val minimalistGraphiteNotes: String
    val offlineDescription: String
    val databaseOverview: String
    val metricActive: String
    val metricNested: String
    val metricLabels: String
    val metricStarred: String
    val metricPreserved: String
    val metricInBin: String
    val quickAccessFolders: String
    val recentlyEdited: String
    val pinnedAndFavorites: String
    val viewAll: String
    val noFoldersYet: String
    val noNotesYet: String
    val untitledNote: String
    val createNote: String
    // Notes list
    val filterNotes: String
    val sortModifiedNewest: String
    val sortModifiedOldest: String
    val sortCreatedNewest: String
    val sortTitleAz: String
    val emptyTrash: String
    val pinned: String
    val allNotesUpper: String
    val noNotesFound: String
    val tryAnotherKeyword: String
    val tapToCreateFirstNote: String
    val notesCountSuffix: String
    val duplicate: String
    val pinToTop: String
    val unpin: String
    val archiveNote: String
    val unarchive: String
    val moveToTrash: String
    val restoreNote: String
    val deleteForever: String
    // Note editor
    val noNoteSelected: String
    val untitledPlaceholder: String
    val editorPlaceholder: String
    val noFolder: String
    val assignTags: String
    val noTagsYet: String
    val saved: String
    val saving: String
    val unsaved: String
    val saveError: String
    val exportMarkdown: String
    val shareNoteText: String
    val duplicateNote: String
    val checklistQuickToggle: String
    val words: String
    val chars: String
    val minRead: String
    val modified: String
    val taskItem: String
    // Editor new features: Focus, Reading, Formatting, Slash, Links
    val focusMode: String
    val exitFocusMode: String
    val readingMode: String
    val editMode: String
    val formatting: String
    val insertElement: String
    val internalLink: String
    val internalLinks: String
    val incomingLinks: String
    val outgoingLinks: String
    val noLinksYet: String
    val linkToNotePrompt: String
    val createLinkedNotePrompt: String
    val brokenLink: String
    val slashCommandTip: String
    val historyRevisions: String
    val attachments: String
    val addAttachment: String
    val noAttachments: String
    val restoreRevision: String
    val compareWithCurrent: String
    val currentVersion: String
    val selectedVersion: String
    // Calendar & Daily Journal
    val dailyJournal: String
    val today: String
    val monthView: String
    val weekView: String
    val noJournalForDate: String
    val openDailyJournal: String
    val notesOnDate: String
    val noNotesOnDate: String
    // Knowledge Graph
    val knowledgeGraph: String
    val graphTip: String
    val searchGraph: String
    val isolatedNotes: String
    val centralNotes: String
    val connectionsCount: String
    // Templates
    val templatesLibrary: String
    val builtInTemplates: String
    val customTemplates: String
    val createCustomTemplate: String
    val useTemplate: String
    val setAsDefaultTemplate: String
    val defaultBadge: String
    val deleteTemplate: String
    // Analytics
    val analyticsTitle: String
    val totalWords: String
    val totalCharacters: String
    val totalAttachments: String
    val totalLinks: String
    val totalRevisions: String
    val activeFoldersRanking: String
    val popularTags: String
    val hubNotes: String
    val creationTimeline: String
    // Folders & tags screen
    val foldersAndTags: String
    val hierarchicalOrg: String
    val foldersHierarchyUpper: String
    val tagsUpper: String
    val newSubfolder: String
    val editFolder: String
    val deleteFolder: String
    val editTag: String
    val deleteTag: String
    // Search dialog
    val searchPlaceholder: String
    val includeArchived: String
    val resultsSuffix: String
    val noSearchMatch: String
    val searchHistoryTitle: String
    val clearHistory: String
    val filterHasAttachments: String
    val filterHasLinks: String
    // Settings
    val language: String
    val interfaceLanguage: String
    val ukrainian: String
    val russian: String
    val english: String
    val appearance: String
    val editor: String
    val backup: String
    val storage: String
    val themeObsidian: String
    val themeSlate: String
    val themePaper: String
    val accentNuance: String
    val compactModeTitle: String
    val compactModeDesc: String
    val editorTypography: String
    val fontSize: String
    val fontSans: String
    val fontSansDescription: String
    val fontSerif: String
    val fontSerifDescription: String
    val fontMono: String
    val fontMonoDescription: String
    val fontSizeSmall: String
    val fontSizeMedium: String
    val fontSizeLarge: String
    val backupCopied: String
    val replaceDatabaseWarning: String
    val moreActions: String
    val undo: String
    val redo: String
    val bold: String
    val italic: String
    val underline: String
    val strikethrough: String
    val bulletList: String
    val numberedList: String
    val checklist: String
    val divider: String
    val quote: String
    val code: String
    val clear: String
    val autosaveInterval: String
    val exportJsonBackup: String
    val exportSafButton: String
    val exportDesc: String
    val copyJson: String
    val shareFile: String
    val importRestoreBackup: String
    val importSafButton: String
    val importDesc: String
    val pasteJsonPlaceholder: String
    val mergeWithExisting: String
    val replaceDatabase: String
    val restoreDatabase: String
    val storageFootprint: String
    val totalNotesUpper: String
    val totalFoldersUpper: String
    val dangerZone: String
    val clearAllDataDesc: String
    val clearAllData: String
    val done: String
    val cancel: String
    val confirm: String
    val back: String
    // Dialog labels
    val folderName: String
    val parentFolderOptional: String
    val rootFolderOption: String
    val descriptionOptional: String
    val colorAccent: String
    val icon: String
    val createFolderTitle: String
    val editFolderTitle: String
    val createFolderButton: String
    val updateFolderButton: String
    val tagName: String
    val color: String
    val createTagTitle: String
    val editTagTitle: String
    val createTagButton: String
    val saveTagButton: String
    // Local profile & layout
    val profileTitle: String
    val nicknameLabel: String
    val changeAvatar: String
    val removeAvatar: String
    val saveProfile: String
    val skipProfile: String
    val localProfileNotice: String
    val moveToFolder: String
    val noteColor: String
    val selectColor: String
    val gridView: String
    val listView: String
    val profile: String
    // Reminders (fully local, backed by AlarmManager)
    val reminders: String
    val remindersActiveSuffix: String
    val reminderTitle: String
    val reminderSubtitle: String
    val reminderPickDate: String
    val reminderPickTime: String
    val reminderQuickPresets: String
    val reminderPastTimeWarning: String
    val reminderSave: String
    val reminderRemove: String
    val reminderEdit: String
    val reminderAdd: String
    val noRemindersYet: String
    val noRemindersHint: String
    val reminderLater: String
    val tomorrow: String
    val reminderPresetHour: String
    val reminderPresetEvening: String
    val reminderPresetMorning: String
    // Rich links
    val linkDialogTitle: String
    val linkLabelField: String
    val linkUrlField: String
    val linkApply: String
    val linkRemove: String
    val linkMarkdownHint: String
}

val UkrainianStrings: TumbaStrings = object : TumbaStrings {

    override val home = "Головна"
    override val notes = "Нотатки"
    override val folders = "Папки"
    override val favorites = "Обране"
    override val settings = "Налаштування"
    override val allNotes = "Усі нотатки"
    override val recentNotes = "Останні нотатки"
    override val noteHistory = "Історія нотаток"
    override val yesterday = "Вчора"
    override val archive = "Архів"
    override val trash = "Кошик"
    override val tags = "Теги"
    override val calendar = "Календар"
    override val graph = "Граф знань"
    override val templates = "Шаблони"
    override val analytics = "Статистика"
    override val newNote = "Нова нотатка"
    override val newFolder = "Нова папка"
    override val newTag = "Новий тег"
    override val quickSearch = "Швидкий пошук..."
    override val settingsAndData = "Налаштування та дані"

    override val settingsTitle = "Налаштування"
    override val settingsSubtitle = "Вигляд, мова та локальні дані"
    override val appearanceSection = "ВИГЛЯД"
    override val languageSection = "МОВА"
    override val dataSection = "ДАНІ"
    override val themeDark = "Темна"
    override val themeLight = "Світла"
    override val about = "Про застосунок"
    override val versionLabel = "Версія"
    override val offlineNotice = "100% офлайн. Ваші нотатки зберігаються лише на цьому пристрої."
    override val onDevice = "На пристрої"

    override val personalKnowledgeBase = "БАЗА ОСОБИСТИХ ЗНАНЬ"
    override val minimalistGraphiteNotes = "Мінімалістичні графітові нотатки"
    override val offlineDescription = "Зберігається локально на пристрої без прив'язки до хмари. 100% офлайн та безпечно."
    override val databaseOverview = "ОГЛЯД БАЗИ ДАНИХ"
    override val metricActive = "Активні"
    override val metricNested = "Вкладені"
    override val metricLabels = "Мітки"
    override val metricStarred = "Зі зірочкою"
    override val metricPreserved = "Збережені"
    override val metricInBin = "У кошику"
    override val quickAccessFolders = "ШВИДКИЙ ДОСТУП ДО ПАПОК"
    override val recentlyEdited = "НЕЩОДАВНО ВІДРЕДАГОВАНІ"
    override val pinnedAndFavorites = "ЗАКРІПЛЕНІ ТА ОБРАНІ"
    override val viewAll = "Дивитися всі"
    override val noFoldersYet = "Ще немає папок. Натисніть «Нова папка» для організації."
    override val noNotesYet = "Ще немає нотаток. Створіть нотатку, щоб почати писати."
    override val untitledNote = "Нотатка без назви"
    override val createNote = "Створити нотатку"

    override val filterNotes = "Фільтрувати нотатки..."
    override val sortModifiedNewest = "Змінені (найновіші)"
    override val sortModifiedOldest = "Змінені (найстаріші)"
    override val sortCreatedNewest = "Створені (найновіші)"
    override val sortTitleAz = "За назвою (А-Я)"
    override val emptyTrash = "Очистити кошик"
    override val pinned = "Закріплені"
    override val allNotesUpper = "УСІ НОТАТКИ"
    override val noNotesFound = "Нотаток не знайдено"
    override val tryAnotherKeyword = "Спробуйте інше ключове слово"
    override val tapToCreateFirstNote = "Торкніться +, щоб створити першу нотатку"
    override val notesCountSuffix = "нотаток"
    override val duplicate = "Дублювати"
    override val pinToTop = "Закріпити зверху"
    override val unpin = "Відкріпити"
    override val archiveNote = "Архівувати"
    override val unarchive = "Розархівувати"
    override val moveToTrash = "Перемістити в кошик"
    override val restoreNote = "Відновити нотатку"
    override val deleteForever = "Видалити назавжди"

    override val noNoteSelected = "Нотатка не вибрана"
    override val untitledPlaceholder = "Нотатка без назви..."
    override val editorPlaceholder = "Почніть писати нотатку..."
    override val noFolder = "Без папки"
    override val assignTags = "Призначити теги"
    override val noTagsYet = "Тегів ще немає. Створіть у вкладці «Папки»."
    override val saved = "Збережено"
    override val saving = "Збереження..."
    override val unsaved = "Не збережено"
    override val saveError = "Помилка збереження"
    override val exportMarkdown = "Експортувати Markdown (.md)"
    override val shareNoteText = "Поділитися текстом нотатки"
    override val duplicateNote = "Дублювати нотатку"
    override val checklistQuickToggle = "ШВИДКЕ ПЕРЕМИКАННЯ ЧЕКЛІСТА"
    override val words = "слів"
    override val chars = "симв."
    override val minRead = "хв читання"
    override val modified = "Змінено"
    override val taskItem = "Пункт завдання"

    override val focusMode = "Режим фокусу"
    override val exitFocusMode = "Вийти з фокусу"
    override val readingMode = "Режим читання"
    override val editMode = "Редагування"
    override val formatting = "Форматування"
    override val insertElement = "Вставити елемент"
    override val internalLink = "Посилання [[...]]"
    override val internalLinks = "Внутрішні посилання"
    override val incomingLinks = "Вхідні посилання"
    override val outgoingLinks = "Вихідні посилання"
    override val noLinksYet = "Немає пов'язаних нотаток. Використовуйте [[Назва нотатки]] для зв'язку."
    override val linkToNotePrompt = "Зв'язати з нотаткою..."
    override val createLinkedNotePrompt = "Створити нову нотатку з назвою"
    override val brokenLink = "Нотатка ще не існує (натисніть, щоб створити)"
    override val slashCommandTip = "Введіть / на початку рядка для швидкої команди"
    override val historyRevisions = "Історія редакцій"
    override val attachments = "Вкладення"
    override val addAttachment = "Додати вкладення"
    override val noAttachments = "Немає вкладень для цієї нотатки"
    override val restoreRevision = "Відновити версію"
    override val compareWithCurrent = "Порівняння версій"
    override val currentVersion = "Поточна версія"
    override val selectedVersion = "Вибрана редакція"

    override val dailyJournal = "Щоденник"
    override val today = "Сьогодні"
    override val monthView = "Місяць"
    override val weekView = "Тиждень"
    override val noJournalForDate = "Немає запису щоденника на цей день"
    override val openDailyJournal = "Відкрити щоденник на дату"
    override val notesOnDate = "Нотатки за дату"
    override val noNotesOnDate = "Немає нотаток за вибраний день"

    override val knowledgeGraph = "Граф знань"
    override val graphTip = "Масштабуйте, перетягуйте вузли. Торкніться нотатки для перегляду."
    override val searchGraph = "Пошук у графі..."
    override val isolatedNotes = "Ізольовані"
    override val centralNotes = "Вузлові"
    override val connectionsCount = "зв'язків"

    override val templatesLibrary = "Бібліотека шаблонів"
    override val builtInTemplates = "Стандартні шаблони"
    override val customTemplates = "Власні шаблони"
    override val createCustomTemplate = "Створити шаблон"
    override val useTemplate = "Використати шаблон"
    override val setAsDefaultTemplate = "Зробити за замовчуванням"
    override val defaultBadge = "За замовчуванням"
    override val deleteTemplate = "Видалити шаблон"

    override val analyticsTitle = "Статистика та аналітика"
    override val totalWords = "Усього слів"
    override val totalCharacters = "Усього символів"
    override val totalAttachments = "Вкладень"
    override val totalLinks = "Зв'язків між нотатками"
    override val totalRevisions = "Збережених редакцій"
    override val activeFoldersRanking = "Найбільш активні папки"
    override val popularTags = "Популярні теги"
    override val hubNotes = "Найбільш пов'язані нотатки"
    override val creationTimeline = "Хронологія створення нотаток"

    override val foldersAndTags = "Папки та теги"
    override val hierarchicalOrg = "Ієрархічна організація"
    override val foldersHierarchyUpper = "ІЄРАРХІЯ ПАПОК"
    override val tagsUpper = "ТЕГИ"
    override val newSubfolder = "Нова підпапка"
    override val editFolder = "Редагувати папку"
    override val deleteFolder = "Видалити папку"
    override val editTag = "Редагувати тег"
    override val deleteTag = "Видалити тег"

    override val searchPlaceholder = "Пошук у назвах, тексті, посиланнях..."
    override val includeArchived = "Включати архів"
    override val resultsSuffix = "знайдено"
    override val noSearchMatch = "Збігів не знайдено"
    override val searchHistoryTitle = "Нещодавній пошук"
    override val clearHistory = "Очистити історію"
    override val filterHasAttachments = "З вкладеннями"
    override val filterHasLinks = "Зі зв'язками"

    override val language = "Мова інтерфейсу"
    override val interfaceLanguage = "ВИБІР МОВИ"
    override val ukrainian = "Українська"
    override val russian = "Русский"
    override val english = "English"
    override val appearance = "Вигляд"
    override val editor = "Редактор"
    override val backup = "Резервні копії"
    override val storage = "Пам'ять"
    override val themeObsidian = "Obsidian (Темна)"
    override val themeSlate = "Slate (Приглушена)"
    override val themePaper = "Paper (Світла)"
    override val accentNuance = "АКЦЕНТНИЙ КОЛІР"
    override val compactModeTitle = "Компактні картки"
    override val compactModeDesc = "Відображати більше нотаток на екрані"
    override val editorTypography = "ТИПОГРАФІКА РЕДАКТОРА"
    override val fontSize = "РОЗМІР ШРИФТУ"
    override val fontSans = "Системний без зарубок"
    override val fontSansDescription = "Сучасний"
    override val fontSerif = "Книжковий із зарубками"
    override val fontSerifDescription = "Класичний"
    override val fontMono = "Моноширинний"
    override val fontMonoDescription = "Для коду"
    override val fontSizeSmall = "Малий (14 sp)"
    override val fontSizeMedium = "Середній (16 sp)"
    override val fontSizeLarge = "Великий (18 sp)"
    override val backupCopied = "Резервну копію скопійовано"
    override val replaceDatabaseWarning = "У режимі заміни всі наявні нотатки, папки, теги, вкладення та налаштування буде видалено перед відновленням копії. Продовжити?"
    override val moreActions = "Додаткові дії"
    override val undo = "Скасувати"
    override val redo = "Повторити"
    override val bold = "Жирний"
    override val italic = "Курсив"
    override val underline = "Підкреслення"
    override val strikethrough = "Закреслення"
    override val bulletList = "Маркований список"
    override val numberedList = "Нумерований список"
    override val checklist = "Чекліст"
    override val divider = "Роздільник"
    override val quote = "Цитата"
    override val code = "Код"
    override val clear = "Очистити"
    override val autosaveInterval = "ІНТЕРВАЛ АВТОЗБЕРЕЖЕННЯ"
    override val exportJsonBackup = "ЕКСПОРТ РЕЗЕРВНОЇ КОПІЇ JSON"
    override val exportSafButton = "Створити резервну копію"
    override val exportDesc = "Створює повний JSON-зліпок усіх нотаток, папок, тегів, шаблонів, зв'язків та налаштувань."
    override val copyJson = "Копіювати JSON"
    override val shareFile = "Поділитися файлом"
    override val importRestoreBackup = "ІМПОРТ ТА ВІДНОВЛЕННЯ"
    override val importSafButton = "Відновити з резервної копії"
    override val importDesc = "Виберіть файл або вставте JSON нижче для відновлення структури нотаток."
    override val pasteJsonPlaceholder = "Вставте резервний JSON сюди..."
    override val mergeWithExisting = "Об’єднати"
    override val replaceDatabase = "Замінити"
    override val restoreDatabase = "Відновити базу даних"
    override val storageFootprint = "ВИКОРИСТАННЯ ПАМ'ЯТІ"
    override val totalNotesUpper = "ВСЬОГО НОТАТОК"
    override val totalFoldersUpper = "ВСЬОГО ПАПОК"
    override val dangerZone = "НЕБЕЗПЕЧНА ЗОНА"
    override val clearAllDataDesc = "Повністю видалити всі нотатки, папки, теги та налаштування. Цю дію неможливо скасувати."
    override val clearAllData = "Очистити всі дані"
    override val done = "Готово"
    override val cancel = "Скасувати"
    override val confirm = "Підтвердити"
    override val back = "Назад"

    override val folderName = "НАЗВА ПАПКИ"
    override val parentFolderOptional = "БАТЬКІВСЬКА ПАПКА (ОПЦІОНАЛЬНО)"
    override val rootFolderOption = "(Немає — Коренева папка)"
    override val descriptionOptional = "ОПИС (ОПЦІОНАЛЬНО)"
    override val colorAccent = "КОЛІРНИЙ АКЦЕНТ"
    override val icon = "ІКОНКА"
    override val createFolderTitle = "Створити нову папку"
    override val editFolderTitle = "Редагувати папку"
    override val createFolderButton = "Створити папку"
    override val updateFolderButton = "Оновити папку"
    override val tagName = "НАЗВА ТЕГУ"
    override val color = "КОЛІР"
    override val createTagTitle = "Створити тег"
    override val editTagTitle = "Редагувати тег"
    override val createTagButton = "Створити тег"
    override val saveTagButton = "Зберегти тег"

    override val profileTitle = "Локальний профіль"
    override val nicknameLabel = "Нікнейм користувача"
    override val changeAvatar = "Змінити аватар"
    override val removeAvatar = "Видалити фото"
    override val saveProfile = "Зберегти профіль"
    override val skipProfile = "Пропустити"
    override val localProfileNotice = "Дані зберігаються суто на пристрої. Аватар копіюється у внутрішню пам'ять без прив'язки до серверів чи хмари."
    override val moveToFolder = "Перемістити в папку"
    override val noteColor = "Колір нотатки"
    override val selectColor = "Вибрати колір"
    override val gridView = "Сітка"
    override val listView = "Список"
    override val profile = "Профіль"

    override val reminders = "Нагадування"
    override val remindersActiveSuffix = "активних"
    override val reminderTitle = "Нагадування"
    override val reminderSubtitle = "Локальне сповіщення, працює офлайн"
    override val reminderPickDate = "Дата"
    override val reminderPickTime = "Час"
    override val reminderQuickPresets = "ШВИДКИЙ ВИБІР"
    override val reminderPastTimeWarning = "Оберіть час у майбутньому"
    override val reminderSave = "Зберегти"
    override val reminderRemove = "Видалити"
    override val reminderEdit = "Змінити нагадування"
    override val reminderAdd = "Додати нагадування"
    override val noRemindersYet = "Нагадувань ще немає"
    override val noRemindersHint = "Відкрийте нотатку та натисніть дзвіночок, щоб нагадати собі про важливе."
    override val reminderLater = "Пізніше"
    override val tomorrow = "Завтра"
    override val reminderPresetHour = "+1 год"
    override val reminderPresetEvening = "Сьогодні 20:00"
    override val reminderPresetMorning = "Завтра 09:00"

    override val linkDialogTitle = "Посилання"
    override val linkLabelField = "Текст (необов'язково)"
    override val linkUrlField = "https://example.com"
    override val linkApply = "Застосувати"
    override val linkRemove = "Прибрати посилання"
    override val linkMarkdownHint = "Порада: введіть [Текст](https://example.com) і пробіл — посилання створиться саме."
}

val EnglishStrings: TumbaStrings = object : TumbaStrings {

    override val home = "Home"
    override val notes = "Notes"
    override val folders = "Folders"
    override val favorites = "Favorites"
    override val settings = "Settings"
    override val allNotes = "All Notes"
    override val recentNotes = "Recent Notes"
    override val noteHistory = "Note History"
    override val yesterday = "Yesterday"
    override val archive = "Archive"
    override val trash = "Trash"
    override val tags = "Tags"
    override val calendar = "Calendar"
    override val graph = "Knowledge Graph"
    override val templates = "Templates"
    override val analytics = "Analytics"
    override val newNote = "New Note"
    override val newFolder = "New Folder"
    override val newTag = "New Tag"
    override val quickSearch = "Quick search..."
    override val settingsAndData = "Settings & Data"

    override val settingsTitle = "Settings"
    override val settingsSubtitle = "Appearance, language and local data"
    override val appearanceSection = "APPEARANCE"
    override val languageSection = "LANGUAGE"
    override val dataSection = "DATA"
    override val themeDark = "Dark"
    override val themeLight = "Light"
    override val about = "About"
    override val versionLabel = "Version"
    override val offlineNotice = "100% offline. Your notes stay on this device."
    override val onDevice = "On this device"

    override val personalKnowledgeBase = "PERSONAL KNOWLEDGE REPOSITORY"
    override val minimalistGraphiteNotes = "Minimalist Graphite Notes"
    override val offlineDescription = "Stored locally on your device without cloud lock-in. 100% offline & secure."
    override val databaseOverview = "DATABASE OVERVIEW"
    override val metricActive = "Active"
    override val metricNested = "Folders"
    override val metricLabels = "Labels"
    override val metricStarred = "Starred"
    override val metricPreserved = "Preserved"
    override val metricInBin = "In Bin"
    override val quickAccessFolders = "QUICK ACCESS FOLDERS"
    override val recentlyEdited = "RECENTLY EDITED"
    override val pinnedAndFavorites = "PINNED & FAVORITES"
    override val viewAll = "View all"
    override val noFoldersYet = "No folders created yet. Tap 'New Folder' to organize."
    override val noNotesYet = "No notes yet. Create a note to start writing."
    override val untitledNote = "Untitled Note"
    override val createNote = "Create Note"

    override val filterNotes = "Filter notes..."
    override val sortModifiedNewest = "Modified (Newest)"
    override val sortModifiedOldest = "Modified (Oldest)"
    override val sortCreatedNewest = "Created (Newest)"
    override val sortTitleAz = "Title (A-Z)"
    override val emptyTrash = "Empty Trash"
    override val pinned = "PINNED"
    override val allNotesUpper = "ALL NOTES"
    override val noNotesFound = "No notes found"
    override val tryAnotherKeyword = "Try adjusting your search query"
    override val tapToCreateFirstNote = "Tap + to create your first note"
    override val notesCountSuffix = "notes"
    override val duplicate = "Duplicate"
    override val pinToTop = "Pin to top"
    override val unpin = "Unpin"
    override val archiveNote = "Archive"
    override val unarchive = "Unarchive"
    override val moveToTrash = "Move to Trash"
    override val restoreNote = "Restore Note"
    override val deleteForever = "Delete Forever"

    override val noNoteSelected = "No note selected"
    override val untitledPlaceholder = "Untitled Note..."
    override val editorPlaceholder = "Start writing markdown or notes..."
    override val noFolder = "(No Folder)"
    override val assignTags = "Assign Tags"
    override val noTagsYet = "No tags created yet. Create some in the Folders tab."
    override val saved = "Saved"
    override val saving = "Saving..."
    override val unsaved = "Unsaved"
    override val saveError = "Save error"
    override val exportMarkdown = "Export Markdown (.md)"
    override val shareNoteText = "Share Note Text"
    override val duplicateNote = "Duplicate Note"
    override val checklistQuickToggle = "CHECKLIST QUICK TOGGLE"
    override val words = "words"
    override val chars = "chars"
    override val minRead = "min read"
    override val modified = "Modified"
    override val taskItem = "Task Item"

    override val focusMode = "Focus Mode"
    override val exitFocusMode = "Exit Focus"
    override val readingMode = "Reading Mode"
    override val editMode = "Edit Mode"
    override val formatting = "Formatting"
    override val insertElement = "Insert Element"
    override val internalLink = "Internal Link [[...]]"
    override val internalLinks = "Internal Links"
    override val incomingLinks = "Backlinks"
    override val outgoingLinks = "Outgoing Links"
    override val noLinksYet = "No connected notes. Use [[Note Title]] to link thoughts."
    override val linkToNotePrompt = "Link to note..."
    override val createLinkedNotePrompt = "Create new note titled"
    override val brokenLink = "Target note does not exist yet (tap to create)"
    override val slashCommandTip = "Type / at the start of a line for quick commands"
    override val historyRevisions = "Revision History"
    override val attachments = "Attachments"
    override val addAttachment = "Add Attachment"
    override val noAttachments = "No files attached to this note"
    override val restoreRevision = "Restore Revision"
    override val compareWithCurrent = "Compare Revisions"
    override val currentVersion = "Current Version"
    override val selectedVersion = "Selected Revision"

    override val dailyJournal = "Daily Journal"
    override val today = "Today"
    override val monthView = "Month"
    override val weekView = "Week"
    override val noJournalForDate = "No journal entry for this date"
    override val openDailyJournal = "Open Daily Journal"
    override val notesOnDate = "Notes on Date"
    override val noNotesOnDate = "No notes recorded on this date"

    override val knowledgeGraph = "Knowledge Graph"
    override val graphTip = "Pinch to zoom, pan canvas, drag nodes. Tap a node to open note."
    override val searchGraph = "Search in graph..."
    override val isolatedNotes = "Isolated"
    override val centralNotes = "Hubs"
    override val connectionsCount = "links"

    override val templatesLibrary = "Templates Library"
    override val builtInTemplates = "Built-in Templates"
    override val customTemplates = "Custom Templates"
    override val createCustomTemplate = "New Template"
    override val useTemplate = "Use Template"
    override val setAsDefaultTemplate = "Set as Default"
    override val defaultBadge = "Default"
    override val deleteTemplate = "Delete Template"

    override val analyticsTitle = "Analytics & Insights"
    override val totalWords = "Total Words"
    override val totalCharacters = "Total Characters"
    override val totalAttachments = "Attachments"
    override val totalLinks = "Inter-Note Links"
    override val totalRevisions = "Saved Revisions"
    override val activeFoldersRanking = "Most Active Folders"
    override val popularTags = "Popular Tags"
    override val hubNotes = "Most Connected Notes"
    override val creationTimeline = "Note Creation Timeline"

    override val foldersAndTags = "Folders & Tags"
    override val hierarchicalOrg = "Hierarchical Organization"
    override val foldersHierarchyUpper = "FOLDERS HIERARCHY"
    override val tagsUpper = "TAGS"
    override val newSubfolder = "New Subfolder"
    override val editFolder = "Edit Folder"
    override val deleteFolder = "Delete Folder"
    override val editTag = "Edit Tag"
    override val deleteTag = "Delete Tag"

    override val searchPlaceholder = "Search titles, content, links..."
    override val includeArchived = "Include archived"
    override val resultsSuffix = "results"
    override val noSearchMatch = "No matching notes found"
    override val searchHistoryTitle = "Recent Searches"
    override val clearHistory = "Clear History"
    override val filterHasAttachments = "Has attachments"
    override val filterHasLinks = "Has links"

    override val language = "Interface Language"
    override val interfaceLanguage = "SELECT LANGUAGE"
    override val ukrainian = "Українська"
    override val russian = "Русский"
    override val english = "English"
    override val appearance = "Appearance"
    override val editor = "Editor"
    override val backup = "Backup"
    override val storage = "Storage"
    override val themeObsidian = "Obsidian (Dark)"
    override val themeSlate = "Slate (Dim)"
    override val themePaper = "Paper (Light)"
    override val accentNuance = "ACCENT HUE NUANCE"
    override val compactModeTitle = "Compact Card Mode"
    override val compactModeDesc = "Show denser note cards in lists"
    override val editorTypography = "EDITOR TYPOGRAPHY"
    override val fontSize = "FONT SIZE"
    override val fontSans = "System Sans"
    override val fontSansDescription = "Modern"
    override val fontSerif = "Editorial Serif"
    override val fontSerifDescription = "Classic"
    override val fontMono = "Developer Mono"
    override val fontMonoDescription = "Code"
    override val fontSizeSmall = "Small (14 sp)"
    override val fontSizeMedium = "Medium (16 sp)"
    override val fontSizeLarge = "Large (18 sp)"
    override val backupCopied = "Backup copied to clipboard"
    override val replaceDatabaseWarning = "Replace mode permanently deletes all current notes, folders, tags, attachments, and settings before restoring the backup. Continue?"
    override val moreActions = "More actions"
    override val undo = "Undo"
    override val redo = "Redo"
    override val bold = "Bold"
    override val italic = "Italic"
    override val underline = "Underline"
    override val strikethrough = "Strikethrough"
    override val bulletList = "Bulleted list"
    override val numberedList = "Numbered list"
    override val checklist = "Checklist"
    override val divider = "Divider"
    override val quote = "Quote"
    override val code = "Code"
    override val clear = "Clear"
    override val autosaveInterval = "AUTOSAVE INTERVAL"
    override val exportJsonBackup = "EXPORT JSON BACKUP"
    override val exportSafButton = "Save JSON to device (SAF)"
    override val exportDesc = "Creates a complete unencrypted JSON snapshot with all notes, nested folders, tags, templates, links, and preferences."
    override val copyJson = "Copy JSON"
    override val shareFile = "Share File"
    override val importRestoreBackup = "IMPORT & RESTORE BACKUP"
    override val importSafButton = "Open JSON from device (SAF)"
    override val importDesc = "Select a backup file or paste JSON below to restore notes and folder structures."
    override val pasteJsonPlaceholder = "Paste backup JSON here..."
    override val mergeWithExisting = "Merge with existing"
    override val replaceDatabase = "Replace database"
    override val restoreDatabase = "Restore Database"
    override val storageFootprint = "STORAGE FOOTPRINT"
    override val totalNotesUpper = "TOTAL NOTES"
    override val totalFoldersUpper = "TOTAL FOLDERS"
    override val dangerZone = "DANGER ZONE"
    override val clearAllDataDesc = "Permanently wipe all notes, folders, tags, and settings. This cannot be undone."
    override val clearAllData = "Clear All Data"
    override val done = "Done"
    override val cancel = "Cancel"
    override val confirm = "Confirm"
    override val back = "Back"

    override val folderName = "FOLDER NAME"
    override val parentFolderOptional = "PARENT FOLDER (OPTIONAL)"
    override val rootFolderOption = "(None — Top-level Root Folder)"
    override val descriptionOptional = "DESCRIPTION (OPTIONAL)"
    override val colorAccent = "COLOR ACCENT"
    override val icon = "ICON"
    override val createFolderTitle = "Create New Folder"
    override val editFolderTitle = "Edit Folder"
    override val createFolderButton = "Create Folder"
    override val updateFolderButton = "Update Folder"
    override val tagName = "TAG NAME"
    override val color = "COLOR"
    override val createTagTitle = "Create Tag"
    override val editTagTitle = "Edit Tag"
    override val createTagButton = "Create Tag"
    override val saveTagButton = "Save Tag"

    override val profileTitle = "Local Profile"
    override val nicknameLabel = "User Nickname"
    override val changeAvatar = "Change Avatar"
    override val removeAvatar = "Remove Photo"
    override val saveProfile = "Save Profile"
    override val skipProfile = "Skip"
    override val localProfileNotice = "Profile data is stored entirely on this device. Your avatar is copied into internal storage without any server or cloud dependencies."
    override val moveToFolder = "Move to Folder"
    override val noteColor = "Note Color"
    override val selectColor = "Select Color"
    override val gridView = "Grid View"
    override val listView = "List View"
    override val profile = "Profile"

    override val reminders = "Reminders"
    override val remindersActiveSuffix = "active"
    override val reminderTitle = "Reminder"
    override val reminderSubtitle = "Local notification, works offline"
    override val reminderPickDate = "Date"
    override val reminderPickTime = "Time"
    override val reminderQuickPresets = "QUICK PICK"
    override val reminderPastTimeWarning = "Pick a time in the future"
    override val reminderSave = "Save"
    override val reminderRemove = "Remove"
    override val reminderEdit = "Edit reminder"
    override val reminderAdd = "Add reminder"
    override val noRemindersYet = "No reminders yet"
    override val noRemindersHint = "Open a note and tap the bell to be reminded about what matters."
    override val reminderLater = "Later"
    override val tomorrow = "Tomorrow"
    override val reminderPresetHour = "+1 hr"
    override val reminderPresetEvening = "Today 20:00"
    override val reminderPresetMorning = "Tomorrow 09:00"

    override val linkDialogTitle = "Link"
    override val linkLabelField = "Text (optional)"
    override val linkUrlField = "https://example.com"
    override val linkApply = "Apply"
    override val linkRemove = "Remove link"
    override val linkMarkdownHint = "Tip: type [Text](https://example.com) and a space — the link is created automatically."
}

val RussianStrings: TumbaStrings = object : TumbaStrings {

    override val home = "Главная"
    override val notes = "Заметки"
    override val folders = "Папки"
    override val favorites = "Избранное"
    override val settings = "Настройки"
    override val allNotes = "Все заметки"
    override val recentNotes = "Недавние заметки"
    override val noteHistory = "История заметок"
    override val yesterday = "Вчера"
    override val archive = "Архив"
    override val trash = "Корзина"
    override val tags = "Теги"
    override val calendar = "Календарь"
    override val graph = "Граф знаний"
    override val templates = "Шаблоны"
    override val analytics = "Статистика"
    override val newNote = "Новая заметка"
    override val newFolder = "Новая папка"
    override val newTag = "Новый тег"
    override val quickSearch = "Быстрый поиск..."
    override val settingsAndData = "Настройки и данные"

    override val settingsTitle = "Настройки"
    override val settingsSubtitle = "Внешний вид, язык и локальные данные"
    override val appearanceSection = "ВНЕШНИЙ ВИД"
    override val languageSection = "ЯЗЫК"
    override val dataSection = "ДАННЫЕ"
    override val themeDark = "Тёмная"
    override val themeLight = "Светлая"
    override val about = "О приложении"
    override val versionLabel = "Версия"
    override val offlineNotice = "100% офлайн. Ваши заметки хранятся только на этом устройстве."
    override val onDevice = "На устройстве"

    override val personalKnowledgeBase = "БАЗА ЛИЧНЫХ ЗНАНИЙ"
    override val minimalistGraphiteNotes = "Минималистичные графитовые заметки"
    override val offlineDescription = "Хранится локально на устройстве без привязки к облаку. 100% офлайн и безопасно."
    override val databaseOverview = "ОБЗОР БАЗЫ ДАННЫХ"
    override val metricActive = "Активные"
    override val metricNested = "Вложенные"
    override val metricLabels = "Метки"
    override val metricStarred = "Со звёздочкой"
    override val metricPreserved = "Сохранённые"
    override val metricInBin = "В корзине"
    override val quickAccessFolders = "БЫСТРЫЙ ДОСТУП К ПАПКАМ"
    override val recentlyEdited = "НЕДАВНО ОТРЕДАКТИРОВАННЫЕ"
    override val pinnedAndFavorites = "ЗАКРЕПЛЁННЫЕ И ИЗБРАННЫЕ"
    override val viewAll = "Смотреть все"
    override val noFoldersYet = "Ещё нет папок. Нажмите «Новая папка» для организации."
    override val noNotesYet = "Ещё нет заметок. Создайте заметку, чтобы начать писать."
    override val untitledNote = "Заметка без названия"
    override val createNote = "Создать заметку"

    override val filterNotes = "Фильтровать заметки..."
    override val sortModifiedNewest = "Изменённые (новые)"
    override val sortModifiedOldest = "Изменённые (старые)"
    override val sortCreatedNewest = "Созданные (новые)"
    override val sortTitleAz = "По названию (А-Я)"
    override val emptyTrash = "Очистить корзину"
    override val pinned = "ЗАКРЕПЛЁННЫЕ"
    override val allNotesUpper = "ВСЕ ЗАМЕТКИ"
    override val noNotesFound = "Заметки не найдены"
    override val tryAnotherKeyword = "Попробуйте другое ключевое слово"
    override val tapToCreateFirstNote = "Нажмите +, чтобы создать первую заметку"
    override val notesCountSuffix = "заметок"
    override val duplicate = "Дублировать"
    override val pinToTop = "Закрепить сверху"
    override val unpin = "Открепить"
    override val archiveNote = "Архивировать"
    override val unarchive = "Разархивировать"
    override val moveToTrash = "Переместить в корзину"
    override val restoreNote = "Восстановить заметку"
    override val deleteForever = "Удалить навсегда"

    override val noNoteSelected = "Заметка не выбрана"
    override val untitledPlaceholder = "Заметка без названия..."
    override val editorPlaceholder = "Начните писать заметку..."
    override val noFolder = "(Без папки)"
    override val assignTags = "Назначить теги"
    override val noTagsYet = "Тегов ещё нет. Создайте во вкладке «Папки»."
    override val saved = "Сохранено"
    override val saving = "Сохранение..."
    override val unsaved = "Не сохранено"
    override val saveError = "Ошибка сохранения"
    override val exportMarkdown = "Экспортировать Markdown (.md)"
    override val shareNoteText = "Поделиться текстом заметки"
    override val duplicateNote = "Дублировать заметку"
    override val checklistQuickToggle = "БЫСТРОЕ ПЕРЕКЛЮЧЕНИЕ ЧЕКЛИСТА"
    override val words = "слов"
    override val chars = "симв."
    override val minRead = "мин чтения"
    override val modified = "Изменено"
    override val taskItem = "Пункт задачи"

    override val focusMode = "Режим фокуса"
    override val exitFocusMode = "Выйти из фокуса"
    override val readingMode = "Режим чтения"
    override val editMode = "Редактирование"
    override val formatting = "Форматирование"
    override val insertElement = "Вставить элемент"
    override val internalLink = "Ссылка [[...]]"
    override val internalLinks = "Внутренние ссылки"
    override val incomingLinks = "Входящие ссылки"
    override val outgoingLinks = "Исходящие ссылки"
    override val noLinksYet = "Нет связанных заметок. Используйте [[Название заметки]] для связки."
    override val linkToNotePrompt = "Связать с заметкой..."
    override val createLinkedNotePrompt = "Создать новую заметку с названием"
    override val brokenLink = "Заметка ещё не существует (нажмите для создания)"
    override val slashCommandTip = "Введите / в начале строки для быстрой команды"
    override val historyRevisions = "История редакций"
    override val attachments = "Вложения"
    override val addAttachment = "Добавить вложение"
    override val noAttachments = "К этой заметке нет прикреплённых файлов"
    override val restoreRevision = "Восстановить версию"
    override val compareWithCurrent = "Сравнение версий"
    override val currentVersion = "Текущая версия"
    override val selectedVersion = "Выбранная редакция"

    override val dailyJournal = "Дневник"
    override val today = "Сегодня"
    override val monthView = "Месяц"
    override val weekView = "Неделя"
    override val noJournalForDate = "Нет записи дневника на этот день"
    override val openDailyJournal = "Открыть дневник на дату"
    override val notesOnDate = "Заметки за дату"
    override val noNotesOnDate = "Нет заметок за выбранный день"

    override val knowledgeGraph = "Граф знаний"
    override val graphTip = "Масштабируйте, перемещайте узлы. Нажмите на заметку для открытия."
    override val searchGraph = "Поиск в графе..."
    override val isolatedNotes = "Изолированные"
    override val centralNotes = "Узловые"
    override val connectionsCount = "связей"

    override val templatesLibrary = "Библиотека шаблонов"
    override val builtInTemplates = "Стандартные шаблоны"
    override val customTemplates = "Свои шаблоны"
    override val createCustomTemplate = "Создать шаблон"
    override val useTemplate = "Использовать шаблон"
    override val setAsDefaultTemplate = "Сделать по умолчанию"
    override val defaultBadge = "По умолчанию"
    override val deleteTemplate = "Удалить шаблон"

    override val analyticsTitle = "Статистика и аналитика"
    override val totalWords = "Всего слов"
    override val totalCharacters = "Всего символов"
    override val totalAttachments = "Вложений"
    override val totalLinks = "Связей между заметками"
    override val totalRevisions = "Сохранённых редакций"
    override val activeFoldersRanking = "Самые активные папки"
    override val popularTags = "Популярные теги"
    override val hubNotes = "Наиболее связанные заметки"
    override val creationTimeline = "Хронология создания заметок"

    override val foldersAndTags = "Папки и теги"
    override val hierarchicalOrg = "Иерархическая организация"
    override val foldersHierarchyUpper = "ИЕРАРХИЯ ПАПОК"
    override val tagsUpper = "ТЕГИ"
    override val newSubfolder = "Новая подпапка"
    override val editFolder = "Редактировать папку"
    override val deleteFolder = "Удалить папку"
    override val editTag = "Редактировать тег"
    override val deleteTag = "Удалить тег"

    override val searchPlaceholder = "Поиск в названиях, тексте, ссылках..."
    override val includeArchived = "Включать архив"
    override val resultsSuffix = "найдено"
    override val noSearchMatch = "Совпадений не найдено"
    override val searchHistoryTitle = "Недавний поиск"
    override val clearHistory = "Очистить историю"
    override val filterHasAttachments = "С вложениями"
    override val filterHasLinks = "Со связями"

    override val language = "Язык интерфейса"
    override val interfaceLanguage = "ВЫБОР ЯЗЫКА"
    override val ukrainian = "Українська"
    override val russian = "Русский"
    override val english = "English"
    override val appearance = "Внешний вид"
    override val editor = "Редактор"
    override val backup = "Резервные копии"
    override val storage = "Память"
    override val themeObsidian = "Obsidian (Тёмная)"
    override val themeSlate = "Slate (Приглушённая)"
    override val themePaper = "Paper (Светлая)"
    override val accentNuance = "АКЦЕНТНЫЙ ЦВЕТ"
    override val compactModeTitle = "Компактные карточки"
    override val compactModeDesc = "Отображать больше заметок на экране"
    override val editorTypography = "ТИПОГРАФИКА РЕДАКТОРА"
    override val fontSize = "РАЗМЕР ШРИФТА"
    override val fontSans = "Системный без засечек"
    override val fontSansDescription = "Современный"
    override val fontSerif = "Книжный с засечками"
    override val fontSerifDescription = "Классический"
    override val fontMono = "Моноширинный"
    override val fontMonoDescription = "Для кода"
    override val fontSizeSmall = "Маленький (14 sp)"
    override val fontSizeMedium = "Средний (16 sp)"
    override val fontSizeLarge = "Большой (18 sp)"
    override val backupCopied = "Резервная копия скопирована"
    override val replaceDatabaseWarning = "При замене все текущие заметки, папки, теги, вложения и настройки будут удалены перед восстановлением копии. Продолжить?"
    override val moreActions = "Дополнительные действия"
    override val undo = "Отменить"
    override val redo = "Повторить"
    override val bold = "Полужирный"
    override val italic = "Курсив"
    override val underline = "Подчёркивание"
    override val strikethrough = "Зачёркивание"
    override val bulletList = "Маркированный список"
    override val numberedList = "Нумерованный список"
    override val checklist = "Чек-лист"
    override val divider = "Разделитель"
    override val quote = "Цитата"
    override val code = "Код"
    override val clear = "Очистить"
    override val autosaveInterval = "ИНТЕРВАЛ АВТОСОХРАНЕНИЯ"
    override val exportJsonBackup = "ЭКСПОРТ РЕЗЕРВНОЙ КОПИИ JSON"
    override val exportSafButton = "Сохранить файл на устройство (SAF)"
    override val exportDesc = "Создаёт полный JSON-слепок всех заметок, папок, тегов, шаблонов, связей и настроек."
    override val copyJson = "Копировать JSON"
    override val shareFile = "Поделиться файлом"
    override val importRestoreBackup = "ИМПОРТ И ВОССТАНОВЛЕНИЕ"
    override val importSafButton = "Открыть файл с устройства (SAF)"
    override val importDesc = "Выберите файл или вставьте JSON ниже для восстановления структуры заметок."
    override val pasteJsonPlaceholder = "Вставьте резервный JSON сюда..."
    override val mergeWithExisting = "Объединить с существующими"
    override val replaceDatabase = "Заменить базу данных"
    override val restoreDatabase = "Восстановить базу данных"
    override val storageFootprint = "ИСПОЛЬЗОВАНИЕ ПАМЯТИ"
    override val totalNotesUpper = "ВСЕГО ЗАМЕТОК"
    override val totalFoldersUpper = "ВСЕГО ПАПОК"
    override val dangerZone = "ОПАСНАЯ ЗОНА"
    override val clearAllDataDesc = "Полностью удалить все заметки, папки, теги и настройки. Это действие невозможно отменить."
    override val clearAllData = "Очистить все данные"
    override val done = "Готово"
    override val cancel = "Отмена"
    override val confirm = "Подтвердить"
    override val back = "Назад"

    override val folderName = "НАЗВАНИЕ ПАПКИ"
    override val parentFolderOptional = "РОДИТЕЛЬСКАЯ ПАПКА (ОПЦИОНАЛЬНО)"
    override val rootFolderOption = "(Нет — Корневая папка)"
    override val descriptionOptional = "ОПИСАНИЕ (ОПЦИОНАЛЬНО)"
    override val colorAccent = "ЦВЕТОВОЙ АКЦЕНТ"
    override val icon = "ИКОНКА"
    override val createFolderTitle = "Создать новую папку"
    override val editFolderTitle = "Редактировать папку"
    override val createFolderButton = "Создать папку"
    override val updateFolderButton = "Обновить папку"
    override val tagName = "НАЗВАНИЕ ТЕГА"
    override val color = "ЦВЕТ"
    override val createTagTitle = "Создать тег"
    override val editTagTitle = "Редактировать тег"
    override val createTagButton = "Создать тег"
    override val saveTagButton = "Сохранить тег"

    override val profileTitle = "Локальный профиль"
    override val nicknameLabel = "Никнейм пользователя"
    override val changeAvatar = "Изменить аватар"
    override val removeAvatar = "Удалить фото"
    override val saveProfile = "Сохранить профиль"
    override val skipProfile = "Пропустить"
    override val localProfileNotice = "Данные хранятся исключительно на устройстве. Аватар копируется во внутреннюю память без привязки к серверам или облаку."
    override val moveToFolder = "Переместить в папку"
    override val noteColor = "Цвет заметки"
    override val selectColor = "Выбрать цвет"
    override val gridView = "Сетка"
    override val listView = "Список"
    override val profile = "Профиль"

    override val reminders = "Напоминания"
    override val remindersActiveSuffix = "активных"
    override val reminderTitle = "Напоминание"
    override val reminderSubtitle = "Локальное уведомление, работает офлайн"
    override val reminderPickDate = "Дата"
    override val reminderPickTime = "Время"
    override val reminderQuickPresets = "БЫСТРЫЙ ВЫБОР"
    override val reminderPastTimeWarning = "Выберите время в будущем"
    override val reminderSave = "Сохранить"
    override val reminderRemove = "Удалить"
    override val reminderEdit = "Изменить напоминание"
    override val reminderAdd = "Добавить напоминание"
    override val noRemindersYet = "Напоминаний пока нет"
    override val noRemindersHint = "Откройте заметку и нажмите колокольчик, чтобы напомнить себе о важном."
    override val reminderLater = "Позже"
    override val tomorrow = "Завтра"
    override val reminderPresetHour = "+1 ч"
    override val reminderPresetEvening = "Сегодня 20:00"
    override val reminderPresetMorning = "Завтра 09:00"

    override val linkDialogTitle = "Ссылка"
    override val linkLabelField = "Текст (необязательно)"
    override val linkUrlField = "https://example.com"
    override val linkApply = "Применить"
    override val linkRemove = "Убрать ссылку"
    override val linkMarkdownHint = "Совет: введите [Текст](https://example.com) и пробел — ссылка создастся сама."
}

fun getStringsForLanguage(lang: String): TumbaStrings {
    return when (lang.lowercase()) {
        "ru" -> RussianStrings
        "en" -> EnglishStrings
        else -> UkrainianStrings
    }
}

val LocalTumbaStrings = staticCompositionLocalOf {
    UkrainianStrings
}

fun TumbaStrings.local(uk: String, en: String, ru: String) = when (this) {
    EnglishStrings -> en
    RussianStrings -> ru
    else -> uk
}

fun TumbaStrings.noteCount(n: Int): String {
    val form = when {
        n % 100 in 11..14 -> 2
        n % 10 == 1 -> 0
        n % 10 in 2..4 -> 1
        else -> 2
    }
    return "$n " + local(listOf("нотатка", "нотатки", "нотаток")[form],
        if (n == 1) "note" else "notes", listOf("заметка", "заметки", "заметок")[form])
}
