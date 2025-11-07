package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.entities.ContentIdeaEntity
import com.example.data.local.entities.LearningEntryEntity
import com.example.data.local.entities.ReligiousNoteEntity
import com.example.data.local.entities.SocialAccountEntity
import com.example.data.local.entities.TaskEntity
import com.example.ui.components.DisciplineBottomNavigation
import com.example.ui.components.DisciplineTopAppBar
import com.example.ui.components.QuickAddBottomSheet
import com.example.ui.screens.insights.InsightsScreen
import com.example.ui.screens.learning.LearningEntryDialog
import com.example.ui.screens.learning.LearningScreen
import com.example.ui.screens.more.MoreScreen
import com.example.ui.screens.prayer.PrayerTrackerScreen
import com.example.ui.screens.religious.ReligiousLibraryScreen
import com.example.ui.screens.religious.ReligiousNoteDialog
import com.example.ui.screens.search.GlobalSearchScreen
import com.example.ui.screens.settings.ExportDialog
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.social.ContentIdeaDialog
import com.example.ui.screens.social.SocialAccountDialog
import com.example.ui.screens.social.SocialScreen
import com.example.ui.screens.tasks.TaskDetailDialog
import com.example.ui.screens.tasks.TasksScreen
import com.example.ui.screens.today.TodayScreen
import com.example.ui.theme.DisciplineTheme
import com.example.ui.viewmodel.DisciplineViewModel
import com.example.ui.viewmodel.NavigationDestination

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: DisciplineViewModel = viewModel()
            val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
            val isDarkTheme = userSettings?.theme?.lowercase() != "light"

            DisciplineTheme(darkTheme = isDarkTheme) {
                DisciplineApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DisciplineApp(viewModel: DisciplineViewModel) {
    val currentDestination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
    val lastExportedJson by viewModel.lastExportedJson.collectAsStateWithLifecycle()

    val learningAreas by viewModel.learningAreas.collectAsStateWithLifecycle()
    val courses by viewModel.courses.collectAsStateWithLifecycle()
    val seriesList by viewModel.learningSeries.collectAsStateWithLifecycle()
    val religiousTopics by viewModel.religiousTopics.collectAsStateWithLifecycle()

    // Dialog state holders
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var isTaskDialogOpen by remember { mutableStateOf(false) }

    var editingLearningEntry by remember { mutableStateOf<LearningEntryEntity?>(null) }
    var isLearningDialogOpen by remember { mutableStateOf(false) }

    var editingSocialAccount by remember { mutableStateOf<SocialAccountEntity?>(null) }
    var isSocialAccountDialogOpen by remember { mutableStateOf(false) }

    var editingContentIdea by remember { mutableStateOf<ContentIdeaEntity?>(null) }
    var isContentIdeaDialogOpen by remember { mutableStateOf(false) }

    var editingReligiousNote by remember { mutableStateOf<ReligiousNoteEntity?>(null) }
    var isReligiousNoteDialogOpen by remember { mutableStateOf(false) }

    var isExportDialogOpen by remember { mutableStateOf(false) }

    // Predictive back handler for secondary destinations
    val isSubScreen = currentDestination is NavigationDestination.Prayer ||
            currentDestination is NavigationDestination.Religious ||
            currentDestination is NavigationDestination.Insights ||
            currentDestination is NavigationDestination.Search ||
            currentDestination is NavigationDestination.Settings

    BackHandler(enabled = isSubScreen) {
        viewModel.navigateTo(NavigationDestination.Today)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            DisciplineTopAppBar(
                destination = currentDestination,
                syncStatus = syncStatus,
                onSyncClick = { viewModel.syncNow() },
                onSearchClick = { viewModel.navigateTo(NavigationDestination.Search) },
                onSettingsClick = { viewModel.navigateTo(NavigationDestination.Settings) },
                onBackClick = if (isSubScreen) {
                    { viewModel.navigateTo(NavigationDestination.Today) }
                } else null
            )
        },
        bottomBar = {
            DisciplineBottomNavigation(
                currentDestination = currentDestination,
                onNavigate = { dest -> viewModel.navigateTo(dest) }
            )
        },
        floatingActionButton = {
            if (currentDestination == NavigationDestination.Today) {
                FloatingActionButton(
                    onClick = { showQuickAddSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("today_quick_add_fab")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Quick Add")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentDestination) {
                NavigationDestination.Today -> TodayScreen(
                    viewModel = viewModel,
                    onNavigate = { dest -> viewModel.navigateTo(dest) },
                    onOpenTaskDialog = { task ->
                        editingTask = task
                        isTaskDialogOpen = true
                    },
                    onOpenLearningDialog = { entry ->
                        editingLearningEntry = entry
                        isLearningDialogOpen = true
                    }
                )

                NavigationDestination.Tasks -> TasksScreen(
                    viewModel = viewModel,
                    onOpenTaskDialog = { task ->
                        editingTask = task
                        isTaskDialogOpen = true
                    }
                )

                NavigationDestination.Learn -> LearningScreen(
                    viewModel = viewModel,
                    onOpenEntryDialog = { entry ->
                        editingLearningEntry = entry
                        isLearningDialogOpen = true
                    }
                )

                NavigationDestination.Social -> SocialScreen(
                    viewModel = viewModel,
                    onOpenAccountDialog = { acc ->
                        editingSocialAccount = acc
                        isSocialAccountDialogOpen = true
                    },
                    onOpenIdeaDialog = { idea ->
                        editingContentIdea = idea
                        isContentIdeaDialogOpen = true
                    }
                )

                NavigationDestination.More -> MoreScreen(
                    onNavigate = { dest -> viewModel.navigateTo(dest) }
                )

                NavigationDestination.Prayer -> PrayerTrackerScreen(
                    viewModel = viewModel
                )

                NavigationDestination.Religious -> ReligiousLibraryScreen(
                    viewModel = viewModel,
                    onOpenNoteDialog = { note ->
                        editingReligiousNote = note
                        isReligiousNoteDialogOpen = true
                    }
                )

                NavigationDestination.Insights -> InsightsScreen(
                    viewModel = viewModel
                )

                NavigationDestination.Search -> GlobalSearchScreen(
                    viewModel = viewModel
                )

                NavigationDestination.Settings -> SettingsScreen(
                    viewModel = viewModel,
                    onOpenExport = {
                        viewModel.exportData()
                        isExportDialogOpen = true
                    }
                )
            }
        }
    }

    // Quick Add Sheet
    if (showQuickAddSheet) {
        QuickAddBottomSheet(
            onDismiss = { showQuickAddSheet = false },
            onAddTask = {
                editingTask = null
                isTaskDialogOpen = true
            },
            onAddLearningLog = {
                editingLearningEntry = null
                isLearningDialogOpen = true
            },
            onAddSocialIdea = {
                editingContentIdea = null
                isContentIdeaDialogOpen = true
            },
            onAddReligiousNote = {
                editingReligiousNote = null
                isReligiousNoteDialogOpen = true
            }
        )
    }

    // Dialogs
    if (isTaskDialogOpen) {
        TaskDetailDialog(
            task = editingTask,
            onDismiss = { isTaskDialogOpen = false },
            onSave = { task -> viewModel.addTask(task) },
            onDelete = { task -> viewModel.deleteTask(task) }
        )
    }

    if (isLearningDialogOpen) {
        LearningEntryDialog(
            entry = editingLearningEntry,
            areas = learningAreas,
            courses = courses,
            seriesList = seriesList,
            onDismiss = { isLearningDialogOpen = false },
            onSave = { entry, resList -> viewModel.addLearningEntry(entry, resList) },
            onDelete = { entry -> viewModel.deleteLearningEntry(entry) }
        )
    }

    if (isSocialAccountDialogOpen) {
        SocialAccountDialog(
            account = editingSocialAccount,
            onDismiss = { isSocialAccountDialogOpen = false },
            onSave = { acc -> viewModel.addSocialAccount(acc) },
            onDelete = { acc -> viewModel.deleteSocialAccount(acc) }
        )
    }

    if (isContentIdeaDialogOpen) {
        ContentIdeaDialog(
            idea = editingContentIdea,
            onDismiss = { isContentIdeaDialogOpen = false },
            onSave = { idea -> viewModel.addContentIdea(idea) }
        )
    }

    if (isReligiousNoteDialogOpen) {
        ReligiousNoteDialog(
            note = editingReligiousNote,
            topics = religiousTopics,
            onDismiss = { isReligiousNoteDialogOpen = false },
            onSave = { note -> viewModel.addReligiousNote(note) },
            onDelete = { note -> viewModel.deleteReligiousNote(note) }
        )
    }

    if (isExportDialogOpen && lastExportedJson != null) {
        ExportDialog(
            jsonString = lastExportedJson!!,
            onDismiss = { isExportDialogOpen = false }
        )
    }
}
