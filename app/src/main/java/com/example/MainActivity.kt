package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.data.StarNoteRepository
import com.example.model.NoteItem
import com.example.model.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.LocalCustomStickers
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.EditorTarget
import com.example.ui.screens.NoteEditorScreen
import com.example.ui.screens.NotesHomeScreen
import com.example.ui.screens.SharedNotesScreen
import com.example.ui.theme.LocalStarNotePalette
import com.example.ui.theme.StarNoteBackgroundBox
import com.example.ui.theme.StarNoteTheme
import com.example.update.ApkDownloadState
import com.example.update.AppUpdateChecker
import com.example.update.AppUpdatePreferences
import com.example.update.AppUpdateStatus
import com.example.update.GitHubReleaseInfo
import com.example.viewmodel.StarNoteViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    NOTES("Notes", Icons.Rounded.Description, Icons.Outlined.Description, "nav_notes"),
    CALENDAR("Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    SHARED("Shared", Icons.Rounded.Group, Icons.Outlined.Group, "nav_shared"),
    THEMES("Studio", Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_themes")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            StarNoteRoot()
        }
    }
}

@Composable
fun StarNoteRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        StarNoteTheme {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = user.uid
        val email = user.email ?: ""
        val displayName = user.displayName ?: email.substringBefore("@").ifBlank { "StayNote User" }
        key(uid) {
            StarNoteAuthenticatedApp(
                currentUserId = uid,
                currentUserEmail = email,
                currentUserName = displayName
            )
        }
    }
}

@Composable
private fun StarNoteAuthenticatedApp(
    currentUserId: String,
    currentUserEmail: String,
    currentUserName: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: StarNoteViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                StarNoteViewModel(
                    repository = StarNoteRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    currentUserName = currentUserName
                )
            }
        }
    )

    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val remindersState by viewModel.remindersState.collectAsStateWithLifecycle()
    val sharedNotesState by viewModel.sharedNotesState.collectAsStateWithLifecycle()
    val customStickersState by viewModel.customStickersState.collectAsStateWithLifecycle()
    val calendarStickersState by viewModel.calendarStickersState.collectAsStateWithLifecycle()
    val aiStickerState by viewModel.aiStickerState.collectAsStateWithLifecycle()
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()

    val customStickers = (customStickersState as? UiState.Success)?.data ?: emptyList()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.feedback.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val updatePrefs = remember(context) { AppUpdatePreferences(context) }
    var configuredRepoSlug by remember { mutableStateOf(updatePrefs.getConfiguredRepoSlug()) }
    var autoUpdateCheckEnabled by remember { mutableStateOf(updatePrefs.isAutoCheckEnabled()) }
    var dismissedUpdateTag by remember { mutableStateOf(updatePrefs.getDismissedTag()) }
    var updateStatus by remember { mutableStateOf<AppUpdateStatus>(AppUpdateStatus.Idle) }
    var downloadState by remember { mutableStateOf<ApkDownloadState>(ApkDownloadState.Idle) }

    fun installApkOrRequestPermission(versionLabel: String, apkFilePath: String) {
        if (AppUpdateChecker.canInstallPackages(context)) {
            downloadState = ApkDownloadState.ReadyToInstall(versionLabel, apkFilePath)
            if (!AppUpdateChecker.installDownloadedApk(context, apkFilePath)) {
                downloadState = ApkDownloadState.Error("Could not open Android installer for this APK.")
            }
        } else {
            downloadState = ApkDownloadState.NeedsInstallPermission(versionLabel, apkFilePath)
            if (!AppUpdateChecker.openUnknownSourcesSettings(context)) {
                scope.launch {
                    snackbarHostState.showSnackbar("Open Android Settings -> Allow StayNote to install unknown apps.")
                }
            }
        }
    }

    fun startInAppUpdate(release: GitHubReleaseInfo) {
        if (!release.isDirectApk) {
            if (!AppUpdateChecker.openUpdateDownload(context, release)) {
                scope.launch {
                    snackbarHostState.showSnackbar("Unable to open release page.")
                }
            }
            return
        }
        if (downloadState is ApkDownloadState.Downloading) return
        scope.launch {
            downloadState = ApkDownloadState.Downloading(
                versionLabel = release.versionLabel,
                downloadedBytes = 0L,
                totalBytes = release.apkSizeBytes
            )
            AppUpdateChecker.downloadUpdateApk(
                context = context,
                release = release,
                onProgress = { downloaded, total ->
                    scope.launch(Dispatchers.Main.immediate) {
                        if (downloadState is ApkDownloadState.Downloading) {
                            downloadState = ApkDownloadState.Downloading(
                                versionLabel = release.versionLabel,
                                downloadedBytes = downloaded,
                                totalBytes = total
                            )
                        }
                    }
                }
            ).onSuccess { file ->
                installApkOrRequestPermission(release.versionLabel, file.absolutePath)
            }.onFailure { error ->
                downloadState = ApkDownloadState.Error(
                    error.localizedMessage ?: "Download failed. Check your connection and retry."
                )
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val pending = downloadState as? ApkDownloadState.NeedsInstallPermission
                if (pending != null && AppUpdateChecker.canInstallPackages(context)) {
                    downloadState = ApkDownloadState.ReadyToInstall(pending.versionLabel, pending.apkFilePath)
                    AppUpdateChecker.installDownloadedApk(context, pending.apkFilePath)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun triggerUpdateCheck(isManual: Boolean) {
        val slug = AppUpdateChecker.parseGitHubRepoSlug(configuredRepoSlug)
        if (slug == null) {
            if (isManual) {
                updateStatus = AppUpdateStatus.NeedsRepoConfig(BuildConfig.VERSION_NAME)
            }
            return
        }
        scope.launch {
            if (isManual) {
                updateStatus = AppUpdateStatus.Checking
            }
            val result = AppUpdateChecker.checkLatestRelease(slug)
            if (result !is AppUpdateStatus.Error) {
                updatePrefs.setLastCheckedMillis(System.currentTimeMillis())
            }
            if (isManual || result is AppUpdateStatus.UpdateAvailable) {
                updateStatus = result
            }
        }
    }

    LaunchedEffect(Unit) {
        val elapsed = System.currentTimeMillis() - updatePrefs.getLastCheckedMillis()
        if (autoUpdateCheckEnabled &&
            configuredRepoSlug.isNotBlank() &&
            elapsed >= AppUpdateChecker.AUTO_CHECK_INTERVAL_MILLIS
        ) {
            triggerUpdateCheck(isManual = false)
        }
    }

    var currentTab by remember { mutableStateOf(MainTab.NOTES) }
    var activeEditor by remember { mutableStateOf<EditorTarget?>(null) }

    CompositionLocalProvider(LocalCustomStickers provides customStickers) {
        StarNoteTheme(appearance = appearance) {
            val palette = LocalStarNotePalette.current

            StarNoteBackgroundBox {
                val editorTarget = activeEditor
                if (editorTarget != null) {
                    val categories = (categoriesState as? UiState.Success)?.data ?: emptyList()
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) }
                    ) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            NoteEditorScreen(
                                target = editorTarget,
                                categories = categories,
                                customStickers = customStickers,
                                aiStickerState = aiStickerState,
                                onGenerateAiSticker = { prompt -> viewModel.generateAiSticker(prompt) },
                                onClearAiState = { viewModel.clearAiStickerState() },
                                onSaveCustomSticker = { sticker, onSaved ->
                                    viewModel.saveCustomSticker(sticker, onSaved)
                                },
                                onDeleteCustomSticker = { id -> viewModel.deleteCustomSticker(id) },
                                onBack = { activeEditor = null },
                                onSavePersonal = { note -> viewModel.saveNote(note) },
                                onSaveShared = { shared -> viewModel.saveSharedNote(shared) },
                                onSharePersonalAsCollab = { note, email ->
                                    viewModel.sharePersonalNote(note, email) {
                                        activeEditor = null
                                        currentTab = MainTab.SHARED
                                    }
                                },
                                onInviteCollaborator = { shared, email ->
                                    viewModel.inviteCollaborator(shared, email)
                                },
                                onDeletePersonal = { id ->
                                    viewModel.deleteNote(id) { activeEditor = null }
                                },
                                onDeleteShared = { id ->
                                    viewModel.deleteSharedNote(id) { activeEditor = null }
                                }
                            )
                        }
                    }
                } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavRail = maxWidth >= 600.dp

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(
                                    containerColor = palette.surface,
                                    contentColor = palette.text,
                                    modifier = Modifier.navigationBarsPadding()
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = palette.primary,
                                                selectedTextColor = palette.primary,
                                                indicatorColor = palette.primary.copy(alpha = 0.16f),
                                                unselectedIconColor = palette.text.copy(alpha = 0.65f),
                                                unselectedTextColor = palette.text.copy(alpha = 0.65f)
                                            ),
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(innerPadding)
                        ) {
                            if (useNavRail) {
                                NavigationRail(
                                    containerColor = palette.surface,
                                    contentColor = palette.text
                                ) {
                                    MainTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { currentTab = tab },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag(tab.testTag)
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                when (currentTab) {
                                    MainTab.NOTES -> NotesHomeScreen(
                                        notesState = notesState,
                                        categoriesState = categoriesState,
                                        onCreateNote = {
                                            val defaultCat = (categoriesState as? UiState.Success)?.data?.firstOrNull()
                                            activeEditor = EditorTarget.Personal(
                                                NoteItem(
                                                    userId = currentUserId,
                                                    categoryId = defaultCat?.id ?: "",
                                                    categoryName = defaultCat?.name ?: "Personal",
                                                    categoryColorArgb = defaultCat?.colorArgb ?: appearance.primaryColorArgb,
                                                    textColorArgb = appearance.textColorArgb,
                                                    backgroundColorArgb = appearance.surfaceColorArgb,
                                                    fontKey = appearance.fontKey
                                                )
                                            )
                                        },
                                        onOpenNote = { note -> activeEditor = EditorTarget.Personal(note) },
                                        onTogglePin = { note -> viewModel.toggleNotePinned(note) },
                                        onManageCategories = { currentTab = MainTab.THEMES },
                                        updateStatus = updateStatus,
                                        downloadState = downloadState,
                                        dismissedUpdateTag = dismissedUpdateTag,
                                        onDownloadUpdate = { release -> startInAppUpdate(release) },
                                        onInstallReadyApk = { path ->
                                            val label = (downloadState as? ApkDownloadState.ReadyToInstall)?.versionLabel ?: ""
                                            installApkOrRequestPermission(label, path)
                                        },
                                        onOpenInstallPermission = {
                                            AppUpdateChecker.openUnknownSourcesSettings(context)
                                        },
                                        onDismissUpdate = { tag ->
                                            dismissedUpdateTag = tag
                                            updatePrefs.setDismissedTag(tag)
                                        }
                                    )
                                    MainTab.CALENDAR -> CalendarScreen(
                                        remindersState = remindersState,
                                        notesState = notesState,
                                        calendarStickersState = calendarStickersState,
                                        customStickers = customStickers,
                                        aiStickerState = aiStickerState,
                                        onSaveReminder = { rem, onSaved -> viewModel.saveReminder(rem, onSaved) },
                                        onToggleReminder = { rem -> viewModel.toggleReminderCompleted(rem) },
                                        onDeleteReminder = { id -> viewModel.deleteReminder(id) },
                                        onSaveCalendarDayStickers = { dateKey, keys ->
                                            viewModel.saveCalendarDayStickers(dateKey, keys)
                                        },
                                        onGenerateAiSticker = { prompt -> viewModel.generateAiSticker(prompt) },
                                        onClearAiState = { viewModel.clearAiStickerState() },
                                        onSaveCustomSticker = { sticker, onSaved ->
                                            viewModel.saveCustomSticker(sticker, onSaved)
                                        },
                                        onDeleteCustomSticker = { id -> viewModel.deleteCustomSticker(id) },
                                        onOpenNote = { note -> activeEditor = EditorTarget.Personal(note) }
                                    )
                                    MainTab.SHARED -> SharedNotesScreen(
                                        currentUserId = currentUserId,
                                        currentUserEmail = currentUserEmail,
                                        sharedNotesState = sharedNotesState,
                                        onCreateSharedNote = { title, email ->
                                            viewModel.createNewSharedNote(title, email)
                                        },
                                        onOpenSharedNote = { shared ->
                                            activeEditor = EditorTarget.Shared(
                                                note = shared,
                                                isOwner = shared.ownerId == currentUserId
                                            )
                                        }
                                    )
                                    MainTab.THEMES -> CustomizeScreen(
                                        userEmail = currentUserEmail,
                                        userName = currentUserName,
                                        appearance = appearance,
                                        categoriesState = categoriesState,
                                        onApplyPreset = { preset -> viewModel.applyThemePreset(preset) },
                                        onUpdateAppearance = { updated -> viewModel.updateAppearance(updated) },
                                        onSaveCategory = { cat -> viewModel.saveCategory(cat) },
                                        onDeleteCategory = { id -> viewModel.deleteCategory(id) },
                                        onSignOut = {
                                            signOutUser(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        },
                                        configuredRepoSlug = configuredRepoSlug,
                                        autoUpdateCheckEnabled = autoUpdateCheckEnabled,
                                        updateStatus = updateStatus,
                                        downloadState = downloadState,
                                        onSaveRepoSlug = { raw ->
                                            val parsed = AppUpdateChecker.parseGitHubRepoSlug(raw)
                                            if (parsed == null) {
                                                updateStatus = AppUpdateStatus.Error(
                                                    "Enter a valid GitHub repo like owner/repo or https://github.com/owner/repo"
                                                )
                                            } else {
                                                configuredRepoSlug = parsed
                                                updatePrefs.setConfiguredRepoSlug(parsed)
                                                triggerUpdateCheck(isManual = true)
                                            }
                                        },
                                        onToggleAutoUpdateCheck = { enabled ->
                                            autoUpdateCheckEnabled = enabled
                                            updatePrefs.setAutoCheckEnabled(enabled)
                                        },
                                        onCheckForUpdates = { triggerUpdateCheck(isManual = true) },
                                        onDownloadUpdate = { release -> startInAppUpdate(release) },
                                        onInstallReadyApk = { path ->
                                            val label = (downloadState as? ApkDownloadState.ReadyToInstall)?.versionLabel ?: ""
                                            installApkOrRequestPermission(label, path)
                                        },
                                        onOpenInstallPermission = {
                                            AppUpdateChecker.openUnknownSourcesSettings(context)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}
