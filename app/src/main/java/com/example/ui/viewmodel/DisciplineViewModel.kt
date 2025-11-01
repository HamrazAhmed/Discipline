package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DisciplineDatabase
import com.example.data.local.entities.ContentIdeaEntity
import com.example.data.local.entities.CourseEntity
import com.example.data.local.entities.CreatorToolEntity
import com.example.data.local.entities.EmailIdentityEntity
import com.example.data.local.entities.LearningAreaEntity
import com.example.data.local.entities.LearningEntryEntity
import com.example.data.local.entities.LearningSeriesEntity
import com.example.data.local.entities.PrayerRecordEntity
import com.example.data.local.entities.PublicationEntity
import com.example.data.local.entities.ReligiousNoteEntity
import com.example.data.local.entities.ReligiousSourceEntity
import com.example.data.local.entities.ReligiousTopicEntity
import com.example.data.local.entities.ResourceEntity
import com.example.data.local.entities.SocialAccountEntity
import com.example.data.local.entities.SocialActionRecordEntity
import com.example.data.local.entities.TaskEntity
import com.example.data.local.entities.UserSettingsEntity
import com.example.data.repository.DisciplineRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class NavigationDestination(val title: String) {
    object Today : NavigationDestination("Today")
    object Tasks : NavigationDestination("Tasks")
    object Learn : NavigationDestination("Learn")
    object Social : NavigationDestination("Social")
    object More : NavigationDestination("More")

    // Sub-screens
    object Prayer : NavigationDestination("Prayer Tracker")
    object Religious : NavigationDestination("Religious Library")
    object Insights : NavigationDestination("Insights")
    object Search : NavigationDestination("Search")
    object Settings : NavigationDestination("Settings")
}

data class SyncStatus(
    val state: String = "Synced", // Synced, Syncing, Pending Drafts, Conflict
    val pendingCount: Int = 0,
    val lastSyncTime: String = "Just now"
)

class DisciplineViewModel(application: Application) : AndroidViewModel(application) {
    private val database = DisciplineDatabase.getDatabase(application)
    val repository = DisciplineRepository(database)

    // Navigation state
    private val _currentDestination = MutableStateFlow<NavigationDestination>(NavigationDestination.Today)
    val currentDestination: StateFlow<NavigationDestination> = _currentDestination.asStateFlow()

    // Selected Date for Dashboard & Prayer
    private val _selectedDate = MutableStateFlow(DisciplineRepository.getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    // Sync State
    private val _syncStatus = MutableStateFlow(SyncStatus(state = "Synced", lastSyncTime = "Synced with API"))
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    // Search Query
    val searchQuery = MutableStateFlow("")

    // Task Filter
    val taskCategoryFilter = MutableStateFlow("All")
    val taskStatusFilter = MutableStateFlow("active") // active, completed, all

    // Reactive Data Sources
    val activeTasks: StateFlow<List<TaskEntity>> = repository.activeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTasks: StateFlow<List<TaskEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getTasksForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayLearningEntries: StateFlow<List<LearningEntryEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getLearningEntriesForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLearningEntries: StateFlow<List<LearningEntryEntity>> = repository.learningEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learningAreas: StateFlow<List<LearningAreaEntity>> = repository.learningAreas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val courses: StateFlow<List<CourseEntity>> = repository.courses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learningSeries: StateFlow<List<LearningSeriesEntity>> = repository.learningSeries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allResources: StateFlow<List<ResourceEntity>> = repository.allResources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val socialAccounts: StateFlow<List<SocialAccountEntity>> = repository.socialAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySocialActions: StateFlow<List<SocialActionRecordEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getSocialActionsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emailIdentities: StateFlow<List<EmailIdentityEntity>> = repository.emailIdentities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val creatorTools: StateFlow<List<CreatorToolEntity>> = repository.creatorTools
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contentIdeas: StateFlow<List<ContentIdeaEntity>> = repository.contentIdeas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publications: StateFlow<List<PublicationEntity>> = repository.publications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPrayers: StateFlow<List<PrayerRecordEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getPrayersForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPrayerRecords: StateFlow<List<PrayerRecordEntity>> = repository.allPrayerRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val religiousTopics: StateFlow<List<ReligiousTopicEntity>> = repository.religiousTopics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val religiousSources: StateFlow<List<ReligiousSourceEntity>> = repository.religiousSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val religiousNotes: StateFlow<List<ReligiousNoteEntity>> = repository.religiousNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSettingsEntity?> = repository.userSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // UI Dialog & Sheet states
    var showQuickAddSheet = MutableStateFlow(false)
    var showAppLockDialog = MutableStateFlow(false)
    var isAppUnlocked = MutableStateFlow(true)
    var lastExportedJson = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    fun navigateTo(destination: NavigationDestination) {
        _currentDestination.value = destination
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun shiftSelectedDate(days: Int) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val cal = Calendar.getInstance()
            cal.time = sdf.parse(_selectedDate.value) ?: Date()
            cal.add(Calendar.DAY_OF_YEAR, days)
            _selectedDate.value = sdf.format(cal.time)
        } catch (e: Exception) {
            _selectedDate.value = DisciplineRepository.getTodayDateString()
        }
    }

    // Task Actions
    fun addTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.insertTask(task)
            triggerSyncDraft()
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
            triggerSyncDraft()
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            triggerSyncDraft()
        }
    }

    fun toggleTaskComplete(id: String, currentStatus: String) {
        viewModelScope.launch {
            repository.toggleTaskComplete(id, currentStatus)
            triggerSyncDraft()
        }
    }

    // Learning Actions
    fun addLearningEntry(entry: LearningEntryEntity, resources: List<ResourceEntity> = emptyList()) {
        viewModelScope.launch {
            repository.insertLearningEntry(entry, resources)
            triggerSyncDraft()
        }
    }

    fun addCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.insertCourse(course)
        }
    }

    fun addLearningSeries(series: LearningSeriesEntity) {
        viewModelScope.launch {
            repository.insertSeries(series)
        }
    }

    fun addLearningArea(area: LearningAreaEntity) {
        viewModelScope.launch {
            repository.insertLearningArea(area)
        }
    }

    fun deleteLearningEntry(entry: LearningEntryEntity) {
        viewModelScope.launch {
            repository.deleteLearningEntry(entry)
            triggerSyncDraft()
        }
    }

    // Social Actions
    fun addSocialAccount(account: SocialAccountEntity) {
        viewModelScope.launch {
            repository.insertSocialAccount(account)
            triggerSyncDraft()
        }
    }

    fun deleteSocialAccount(account: SocialAccountEntity) {
        viewModelScope.launch {
            repository.deleteSocialAccount(account)
            triggerSyncDraft()
        }
    }

    fun toggleSocialAction(accountId: String, date: String, actionName: String, currentStatus: String) {
        viewModelScope.launch {
            val nextStatus = when (currentStatus) {
                "done" -> "skipped"
                "skipped" -> "not_applicable"
                "not_applicable" -> "done"
                else -> "done"
            }
            val record = SocialActionRecordEntity(
                id = "${accountId}_${date}_${actionName.replace(" ", "_")}",
                socialAccountId = accountId,
                actionDate = date,
                actionName = actionName,
                status = nextStatus
            )
            repository.recordSocialAction(record)
            triggerSyncDraft()
        }
    }

    fun addEmailIdentity(identity: EmailIdentityEntity) {
        viewModelScope.launch { repository.insertEmailIdentity(identity) }
    }

    fun addCreatorTool(tool: CreatorToolEntity) {
        viewModelScope.launch { repository.insertCreatorTool(tool) }
    }

    fun addContentIdea(idea: ContentIdeaEntity) {
        viewModelScope.launch {
            repository.insertContentIdea(idea)
            triggerSyncDraft()
        }
    }

    fun updateContentIdea(idea: ContentIdeaEntity) {
        viewModelScope.launch { repository.updateContentIdea(idea) }
    }

    fun addPublication(publication: PublicationEntity) {
        viewModelScope.launch { repository.insertPublication(publication) }
    }

    // Prayer Actions
    fun setPrayerStatus(date: String, prayerName: String, status: String, notes: String = "") {
        viewModelScope.launch {
            repository.updatePrayerStatus(date, prayerName, status, notes)
            triggerSyncDraft()
        }
    }

    // Religious Library Actions
    fun addReligiousNote(note: ReligiousNoteEntity) {
        viewModelScope.launch {
            repository.insertReligiousNote(note)
            triggerSyncDraft()
        }
    }

    fun deleteReligiousNote(note: ReligiousNoteEntity) {
        viewModelScope.launch {
            repository.deleteReligiousNote(note)
            triggerSyncDraft()
        }
    }

    fun addReligiousSource(source: ReligiousSourceEntity) {
        viewModelScope.launch { repository.insertReligiousSource(source) }
    }

    fun addReligiousTopic(topic: ReligiousTopicEntity) {
        viewModelScope.launch { repository.insertReligiousTopic(topic) }
    }

    // Settings
    fun updateSettings(settings: UserSettingsEntity) {
        viewModelScope.launch {
            repository.updateSettings(settings)
        }
    }

    // Sync Simulation (matching API / TRD specs)
    fun syncNow() {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus(state = "Syncing...", pendingCount = 0)
            delay(1000)
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            _syncStatus.value = SyncStatus(
                state = "Synced",
                pendingCount = 0,
                lastSyncTime = "Last synced at ${sdf.format(Date())}"
            )
        }
    }

    private fun triggerSyncDraft() {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus(state = "Pending Local Draft", pendingCount = 1)
            delay(1200)
            _syncStatus.value = SyncStatus(state = "Synced", pendingCount = 0, lastSyncTime = "Auto-synced just now")
        }
    }

    // Export JSON
    fun exportData() {
        viewModelScope.launch {
            val json = repository.exportDataAsJson()
            lastExportedJson.value = json
        }
    }

    fun pushBackupToGoogleDrive(
        context: Context,
        passphrase: String,
        accessToken: String?,
        onResult: (Result<String>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.pushBackupToGoogleDrive(context, passphrase, accessToken)
            if (res.isSuccess) {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                _syncStatus.value = SyncStatus(
                    state = "Synced to Drive",
                    pendingCount = 0,
                    lastSyncTime = "Last backed up at ${sdf.format(Date())}"
                )
            }
            onResult(res)
        }
    }

    fun restoreBackupFromGoogleDrive(
        context: Context,
        passphrase: String,
        accessToken: String?,
        onResult: (Result<Int>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.restoreBackupFromGoogleDrive(context, passphrase, accessToken)
            if (res.isSuccess) {
                val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                _syncStatus.value = SyncStatus(
                    state = "Restored from Drive",
                    pendingCount = 0,
                    lastSyncTime = "Restored at ${sdf.format(Date())}"
                )
            }
            onResult(res)
        }
    }
}
