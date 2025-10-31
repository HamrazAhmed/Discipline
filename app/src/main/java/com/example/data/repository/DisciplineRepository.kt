package com.example.data.repository

import android.content.Context
import android.util.Base64
import com.example.data.drive.GoogleDriveSyncManager
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class DisciplineRepository(private val database: DisciplineDatabase) {
    private val taskDao = database.taskDao()
    private val learningDao = database.learningDao()
    private val socialDao = database.socialDao()
    private val prayerDao = database.prayerDao()
    private val religiousDao = database.religiousDao()
    private val settingsDao = database.settingsDao()

    // Date formatting helper
    companion object {
        fun getTodayDateString(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }
    }

    // Tasks
    val activeTasks: Flow<List<TaskEntity>> = taskDao.getAllActiveTasks()
    fun getTasksForDate(date: String): Flow<List<TaskEntity>> = taskDao.getTasksForDate(date)
    suspend fun insertTask(task: TaskEntity) = withContext(Dispatchers.IO) { taskDao.insertTask(task) }
    suspend fun updateTask(task: TaskEntity) = withContext(Dispatchers.IO) { taskDao.updateTask(task) }
    suspend fun deleteTask(task: TaskEntity) = withContext(Dispatchers.IO) { taskDao.deleteTask(task) }
    suspend fun toggleTaskComplete(id: String, currentStatus: String) = withContext(Dispatchers.IO) {
        val newStatus = if (currentStatus == "completed") "open" else "completed"
        val completedAt = if (newStatus == "completed") System.currentTimeMillis() else null
        taskDao.updateTaskStatus(id, newStatus, completedAt)
    }

    // Learning
    val learningAreas: Flow<List<LearningAreaEntity>> = learningDao.getAllAreas()
    val courses: Flow<List<CourseEntity>> = learningDao.getAllCourses()
    val learningSeries: Flow<List<LearningSeriesEntity>> = learningDao.getAllSeries()
    val learningEntries: Flow<List<LearningEntryEntity>> = learningDao.getAllEntries()
    fun getLearningEntriesForDate(date: String): Flow<List<LearningEntryEntity>> = learningDao.getEntriesForDate(date)
    fun getResourcesForEntry(entryId: String): Flow<List<ResourceEntity>> = learningDao.getResourcesForEntry(entryId)
    val allResources: Flow<List<ResourceEntity>> = learningDao.getAllResources()

    suspend fun insertLearningArea(area: LearningAreaEntity) = withContext(Dispatchers.IO) { learningDao.insertArea(area) }
    suspend fun insertCourse(course: CourseEntity) = withContext(Dispatchers.IO) { learningDao.insertCourse(course) }
    suspend fun insertSeries(series: LearningSeriesEntity) = withContext(Dispatchers.IO) { learningDao.insertSeries(series) }
    suspend fun insertLearningEntry(entry: LearningEntryEntity, resources: List<ResourceEntity> = emptyList()) = withContext(Dispatchers.IO) {
        learningDao.insertEntry(entry)
        for (res in resources) {
            learningDao.insertResource(res.copy(learningEntryId = entry.id))
        }
    }
    suspend fun deleteLearningEntry(entry: LearningEntryEntity) = withContext(Dispatchers.IO) {
        learningDao.deleteResourcesForEntry(entry.id)
        learningDao.deleteEntry(entry)
    }

    // Social
    val socialAccounts: Flow<List<SocialAccountEntity>> = socialDao.getAllAccounts()
    fun getSocialActionsForDate(date: String): Flow<List<SocialActionRecordEntity>> = socialDao.getActionsForDate(date)
    val emailIdentities: Flow<List<EmailIdentityEntity>> = socialDao.getAllEmailIdentities()
    val creatorTools: Flow<List<CreatorToolEntity>> = socialDao.getAllCreatorTools()
    val contentIdeas: Flow<List<ContentIdeaEntity>> = socialDao.getAllContentIdeas()
    val publications: Flow<List<PublicationEntity>> = socialDao.getAllPublications()

    suspend fun insertSocialAccount(account: SocialAccountEntity) = withContext(Dispatchers.IO) { socialDao.insertAccount(account) }
    suspend fun deleteSocialAccount(account: SocialAccountEntity) = withContext(Dispatchers.IO) { socialDao.deleteAccount(account) }
    suspend fun recordSocialAction(record: SocialActionRecordEntity) = withContext(Dispatchers.IO) { socialDao.insertActionRecord(record) }
    suspend fun insertEmailIdentity(identity: EmailIdentityEntity) = withContext(Dispatchers.IO) { socialDao.insertEmailIdentity(identity) }
    suspend fun insertCreatorTool(tool: CreatorToolEntity) = withContext(Dispatchers.IO) { socialDao.insertCreatorTool(tool) }
    suspend fun insertContentIdea(idea: ContentIdeaEntity) = withContext(Dispatchers.IO) { socialDao.insertContentIdea(idea) }
    suspend fun updateContentIdea(idea: ContentIdeaEntity) = withContext(Dispatchers.IO) { socialDao.updateContentIdea(idea) }
    suspend fun insertPublication(publication: PublicationEntity) = withContext(Dispatchers.IO) { socialDao.insertPublication(publication) }

    // Prayers
    fun getPrayersForDate(date: String): Flow<List<PrayerRecordEntity>> = prayerDao.getPrayerRecordsForDate(date)
    val allPrayerRecords: Flow<List<PrayerRecordEntity>> = prayerDao.getAllPrayerRecords()
    suspend fun updatePrayerStatus(date: String, prayerName: String, status: String, notes: String = "") = withContext(Dispatchers.IO) {
        prayerDao.insertOrUpdatePrayerRecord(
            PrayerRecordEntity(
                id = "${date}_$prayerName",
                prayerDate = date,
                prayerName = prayerName,
                status = status,
                recordedAt = System.currentTimeMillis(),
                notes = notes
            )
        )
    }

    // Religious Library
    val religiousTopics: Flow<List<ReligiousTopicEntity>> = religiousDao.getAllTopics()
    val religiousSources: Flow<List<ReligiousSourceEntity>> = religiousDao.getAllSources()
    val religiousNotes: Flow<List<ReligiousNoteEntity>> = religiousDao.getAllNotes()

    suspend fun insertReligiousTopic(topic: ReligiousTopicEntity) = withContext(Dispatchers.IO) { religiousDao.insertTopic(topic) }
    suspend fun insertReligiousSource(source: ReligiousSourceEntity) = withContext(Dispatchers.IO) { religiousDao.insertSource(source) }
    suspend fun insertReligiousNote(note: ReligiousNoteEntity) = withContext(Dispatchers.IO) { religiousDao.insertNote(note) }
    suspend fun deleteReligiousNote(note: ReligiousNoteEntity) = withContext(Dispatchers.IO) { religiousDao.deleteNote(note) }

    // Settings
    val userSettings: Flow<UserSettingsEntity?> = settingsDao.getUserSettings()
    suspend fun updateSettings(settings: UserSettingsEntity) = withContext(Dispatchers.IO) {
        settingsDao.insertOrUpdateSettings(settings)
    }

    // Global Search
    fun searchAll(query: String): Flow<List<TaskEntity>> = taskDao.searchTasks(query)
    fun searchLearningEntries(query: String): Flow<List<LearningEntryEntity>> = learningDao.searchEntries(query)
    fun searchReligiousNotes(query: String): Flow<List<ReligiousNoteEntity>> = religiousDao.searchNotes(query)

    // Export Data as structured JSON
    suspend fun exportDataAsJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("appName", "Discipline")
        root.put("version", "1.0")
        root.put("exportedAt", System.currentTimeMillis())

        // Tasks
        val tasksArray = JSONArray()
        for (task in taskDao.getAllTasksSnapshot()) {
            val obj = JSONObject()
            obj.put("id", task.id)
            obj.put("title", task.title)
            obj.put("description", task.description)
            obj.put("dueDate", task.dueDate)
            obj.put("priority", task.priority)
            obj.put("category", task.category)
            obj.put("status", task.status)
            tasksArray.put(obj)
        }
        root.put("tasks", tasksArray)

        // Learning
        val entriesArray = JSONArray()
        for (entry in learningDao.getAllEntriesSnapshot()) {
            val obj = JSONObject()
            obj.put("id", entry.id)
            obj.put("sequenceLabel", entry.sequenceLabel)
            obj.put("title", entry.title)
            obj.put("entryDate", entry.entryDate)
            obj.put("summary", entry.summary)
            obj.put("conceptsLearned", entry.conceptsLearned)
            obj.put("confidence", entry.confidence)
            entriesArray.put(obj)
        }
        root.put("learningEntries", entriesArray)

        // Prayers
        val prayersArray = JSONArray()
        for (prayer in prayerDao.getAllPrayerRecordsSnapshot()) {
            val obj = JSONObject()
            obj.put("prayerDate", prayer.prayerDate)
            obj.put("prayerName", prayer.prayerName)
            obj.put("status", prayer.status)
            obj.put("notes", prayer.notes)
            prayersArray.put(obj)
        }
        root.put("prayerRecords", prayersArray)

        // Religious Notes
        val notesArray = JSONArray()
        for (note in religiousDao.getAllNotesSnapshot()) {
            val obj = JSONObject()
            obj.put("title", note.title)
            obj.put("body", note.body)
            obj.put("topicName", note.topicName)
            obj.put("tags", note.tags)
            notesArray.put(obj)
        }
        root.put("religiousNotes", notesArray)

        // Social Accounts
        val socialArray = JSONArray()
        for (acc in socialDao.getAllAccountsSnapshot()) {
            val obj = JSONObject()
            obj.put("platform", acc.platformName)
            obj.put("handle", acc.handle)
            obj.put("niche", acc.niche)
            obj.put("purpose", acc.purpose)
            socialArray.put(obj)
        }
        root.put("socialAccounts", socialArray)

        root.toString(2)
    }

    suspend fun restoreFromJson(jsonStr: String): Int = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonStr)
        var count = 0

        val tasksArray = root.optJSONArray("tasks")
        if (tasksArray != null) {
            for (i in 0 until tasksArray.length()) {
                val obj = tasksArray.getJSONObject(i)
                val task = TaskEntity(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    title = obj.getString("title"),
                    description = obj.optString("description", ""),
                    dueDate = obj.optString("dueDate", getTodayDateString()),
                    dueTime = obj.optString("dueTime", ""),
                    priority = obj.optString("priority", "normal"),
                    category = obj.optString("category", "General"),
                    status = obj.optString("status", "open")
                )
                taskDao.insertTask(task)
                count++
            }
        }

        val entriesArray = root.optJSONArray("learningEntries")
        if (entriesArray != null) {
            for (i in 0 until entriesArray.length()) {
                val obj = entriesArray.getJSONObject(i)
                val entry = LearningEntryEntity(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    learningAreaId = "area_restored",
                    sequenceLabel = obj.optString("sequenceLabel", ""),
                    title = obj.getString("title"),
                    entryDate = obj.optString("entryDate", getTodayDateString()),
                    summary = obj.optString("summary", ""),
                    conceptsLearned = obj.optString("conceptsLearned", ""),
                    confidence = obj.optInt("confidence", 3)
                )
                learningDao.insertEntry(entry)
                count++
            }
        }

        val prayersArray = root.optJSONArray("prayerRecords")
        if (prayersArray != null) {
            for (i in 0 until prayersArray.length()) {
                val obj = prayersArray.getJSONObject(i)
                val pDate = obj.optString("prayerDate", getTodayDateString())
                val pName = obj.getString("prayerName")
                val record = PrayerRecordEntity(
                    id = "${pDate}_${pName}",
                    prayerDate = pDate,
                    prayerName = pName,
                    status = obj.optString("status", "prayed"),
                    notes = obj.optString("notes", "")
                )
                prayerDao.insertOrUpdatePrayerRecord(record)
                count++
            }
        }

        val notesArray = root.optJSONArray("religiousNotes")
        if (notesArray != null) {
            for (i in 0 until notesArray.length()) {
                val obj = notesArray.getJSONObject(i)
                val note = ReligiousNoteEntity(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    topicId = "topic_restored",
                    topicName = obj.optString("topicName", "General"),
                    title = obj.getString("title"),
                    body = obj.optString("body", ""),
                    tags = obj.optString("tags", "")
                )
                religiousDao.insertNote(note)
                count++
            }
        }

        val socialArray = root.optJSONArray("socialAccounts")
        if (socialArray != null) {
            for (i in 0 until socialArray.length()) {
                val obj = socialArray.getJSONObject(i)
                val acc = SocialAccountEntity(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    platformName = obj.optString("platform", "Platform"),
                    displayName = obj.optString("displayName", "Account"),
                    handle = obj.optString("handle", "@handle"),
                    niche = obj.optString("niche", "Tech"),
                    purpose = obj.optString("purpose", "")
                )
                socialDao.insertAccount(acc)
                count++
            }
        }

        count
    }

    suspend fun createEncryptedBackup(passphrase: String): String = withContext(Dispatchers.IO) {
        val jsonStr = exportDataAsJson()
        val plainBytes = jsonStr.toByteArray(Charsets.UTF_8)

        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)

        val spec = PBEKeySpec(passphrase.toCharArray(), salt, 600000, 256)
        val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        val secretKey = SecretKeySpec(keyBytes, "AES")

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(plainBytes)

        val totalBytes = ByteArray(4 + 16 + 12 + ciphertext.size)
        System.arraycopy("DSBK".toByteArray(Charsets.US_ASCII), 0, totalBytes, 0, 4)
        System.arraycopy(salt, 0, totalBytes, 4, 16)
        System.arraycopy(iv, 0, totalBytes, 20, 12)
        System.arraycopy(ciphertext, 0, totalBytes, 32, ciphertext.size)

        Base64.encodeToString(totalBytes, Base64.NO_WRAP)
    }

    suspend fun restoreFromEncryptedBackup(passphrase: String, base64Payload: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val rawBytes = Base64.decode(base64Payload.trim(), Base64.NO_WRAP)
            if (rawBytes.size < 32) {
                return@withContext Result.failure(IllegalArgumentException("Backup payload is too short or corrupted."))
            }

            val magic = String(rawBytes.copyOfRange(0, 4), Charsets.US_ASCII)
            if (magic != "DSBK") {
                return@withContext Result.failure(IllegalArgumentException("Invalid file header: not a valid Discipline backup."))
            }

            val salt = rawBytes.copyOfRange(4, 20)
            val iv = rawBytes.copyOfRange(20, 32)
            val ciphertext = rawBytes.copyOfRange(32, rawBytes.size)

            val spec = PBEKeySpec(passphrase.toCharArray(), salt, 600000, 256)
            val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            val secretKey = SecretKeySpec(keyBytes, "AES")

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val plainBytes = cipher.doFinal(ciphertext)

            val jsonStr = String(plainBytes, Charsets.UTF_8)
            val count = restoreFromJson(jsonStr)
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pushBackupToGoogleDrive(
        context: Context,
        passphrase: String,
        accessToken: String?
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val base64Payload = createEncryptedBackup(passphrase)
            val driveManager = GoogleDriveSyncManager(context)
            driveManager.uploadToGoogleDrive(base64Payload, accessToken)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreBackupFromGoogleDrive(
        context: Context,
        passphrase: String,
        accessToken: String?
    ): Result<Int> = withContext(Dispatchers.IO) {
        val driveManager = GoogleDriveSyncManager(context)
        val downloadRes = driveManager.downloadFromGoogleDrive(accessToken)
        if (downloadRes.isFailure) {
            return@withContext Result.failure(downloadRes.exceptionOrNull() ?: Exception("Failed to download from Drive"))
        }
        val base64Payload = downloadRes.getOrThrow()
        restoreFromEncryptedBackup(passphrase, base64Payload)
    }

    // Seed Starter Data if empty
    suspend fun seedInitialDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingSettings = settingsDao.getUserSettingsDirect()
        if (existingSettings != null) return@withContext

        // Initialize User Settings
        settingsDao.insertOrUpdateSettings(
            UserSettingsEntity(
                id = "primary_user_settings",
                displayName = "Creator",
                email = "creator@example.com",
                timezone = "UTC",
                theme = "dark",
                showTasksWidget = true,
                showLearningWidget = true,
                showSocialWidget = true,
                showPrayerWidget = true,
                showNotesWidget = true,
                isAppLockEnabled = false,
                appLockPin = ""
            )
        )

        val today = getTodayDateString()

        // Starter Tasks
        taskDao.insertTask(
            TaskEntity(
                title = "Review Cloud Security Architecture Spec",
                description = "Inspect IAM policies, least-privilege roles, and token lifecycle in TRD",
                dueDate = today,
                dueTime = "10:30",
                priority = "urgent",
                category = "Cybersecurity",
                status = "open",
                estimatedMinutes = 45
            )
        )
        taskDao.insertTask(
            TaskEntity(
                title = "Complete LeetCode Daily (Graph Traversal)",
                description = "Solve Dijkstra algorithm problem and write notes in learning log",
                dueDate = today,
                dueTime = "14:00",
                priority = "high",
                category = "Learning",
                status = "open",
                estimatedMinutes = 40
            )
        )
        taskDao.insertTask(
            TaskEntity(
                title = "Draft 3 Reel scripts on Docker Security",
                description = "Rootless containers, non-root users, and multi-stage build optimization",
                dueDate = today,
                dueTime = "16:30",
                priority = "normal",
                category = "Social Ops",
                status = "completed",
                estimatedMinutes = 60,
                completedAt = System.currentTimeMillis() - 3600000
            )
        )

        // Starter Learning Areas & Courses
        val cyberArea = LearningAreaEntity(
            id = "area_cyber",
            name = "Cybersecurity & Cloud",
            description = "Defensive architecture, network security, and cloud infra hardening",
            colorToken = "#6366F1",
            sortOrder = 1
        )
        val devArea = LearningAreaEntity(
            id = "area_dev",
            name = "Systems & Mobile Engineering",
            description = "Kotlin, Jetpack Compose, Distributed systems & algorithms",
            colorToken = "#10B981",
            sortOrder = 2
        )
        learningDao.insertArea(cyberArea)
        learningDao.insertArea(devArea)

        val courseAws = CourseEntity(
            id = "course_aws_sec",
            learningAreaId = cyberArea.id,
            name = "AWS Certified Security Specialty",
            provider = "Self-Paced / AWS Docs",
            courseUrl = "https://aws.amazon.com/certification/certified-security-specialty/",
            status = "active",
            startedOn = "2026-09-15"
        )
        val courseCompose = CourseEntity(
            id = "course_compose",
            learningAreaId = devArea.id,
            name = "Advanced Android & Jetpack Compose Internals",
            provider = "Android Open Source Project",
            courseUrl = "https://developer.android.com/jetpack/compose",
            status = "active",
            startedOn = "2026-09-01"
        )
        learningDao.insertCourse(courseAws)
        learningDao.insertCourse(courseCompose)

        val seriesCompose = LearningSeriesEntity(
            id = "series_android_100",
            learningAreaId = devArea.id,
            courseId = courseCompose.id,
            title = "100 Days of Modern Android Architecture",
            description = "Deep dive into reactive M3, state management, and Room persistence",
            status = "active",
            startedOn = "2026-09-01"
        )
        learningDao.insertSeries(seriesCompose)

        val entry1 = LearningEntryEntity(
            id = "entry_day_24",
            learningAreaId = devArea.id,
            courseId = courseCompose.id,
            seriesId = seriesCompose.id,
            sequenceLabel = "Day 24",
            title = "Reactive SQLite with Room and Flow Cancellation",
            entryDate = today,
            durationMinutes = 75,
            summary = "Explored how Room executes background queries on Dispatchers.IO and safely emits reactive updates into Compose collectAsStateWithLifecycle.",
            conceptsLearned = "Room Coroutines, Flow backpressure, StateIn WhileSubscribed lifecycle",
            practicalWork = "Built normalized local entities with composite indices and foreign keys.",
            confidence = 5
        )
        learningDao.insertEntry(entry1)
        learningDao.insertResource(
            ResourceEntity(
                learningEntryId = entry1.id,
                title = "Android Developers: Room Database Architecture",
                url = "https://developer.android.com/training/data-storage/room",
                resourceType = "documentation",
                domainLabel = "developer.android.com"
            )
        )

        // Starter Social Platforms & Accounts
        val emailIdentity = EmailIdentityEntity(
            id = "email_id_creator",
            label = "Primary Tech Outreach Identity",
            emailAddress = "creator@example.com",
            notes = "Used strictly for public channel registrations; passwords never stored"
        )
        socialDao.insertEmailIdentity(emailIdentity)

        val tool1 = CreatorToolEntity(
            id = "tool_davinci",
            name = "DaVinci Resolve Studio",
            websiteUrl = "https://blackmagicdesign.com",
            purpose = "Video Editing & Color Grading",
            planLabel = "Studio License"
        )
        val tool2 = CreatorToolEntity(
            id = "tool_obs",
            name = "OBS Studio",
            websiteUrl = "https://obsproject.com",
            purpose = "Terminal & Coding Screen Capture",
            planLabel = "Open Source"
        )
        socialDao.insertCreatorTool(tool1)
        socialDao.insertCreatorTool(tool2)

        val ytAccount = SocialAccountEntity(
            id = "acc_yt",
            platformName = "YouTube",
            displayName = "Tech Channel",
            handle = "@TechChannel",
            profileUrl = "https://youtube.com/@TechChannel",
            niche = "Cybersecurity & DevOps",
            purpose = "Long-form engineering deep dives & cloud security tutorials",
            emailIdentityLabel = emailIdentity.label,
            creatorTools = "DaVinci Resolve, OBS Studio",
            status = "active"
        )
        val igAccount = SocialAccountEntity(
            id = "acc_ig",
            platformName = "Instagram",
            displayName = "Developer Profile",
            handle = "@developer",
            profileUrl = "https://instagram.com/developer",
            niche = "Coding & Developer Lifestyle",
            purpose = "60-second tips, career reflections, and engineering setups",
            emailIdentityLabel = emailIdentity.label,
            creatorTools = "CapCut, Canva",
            status = "active"
        )
        socialDao.insertAccount(ytAccount)
        socialDao.insertAccount(igAccount)

        // Seed some actions for today
        socialDao.insertActionRecord(
            SocialActionRecordEntity(
                id = "${ytAccount.id}_${today}_1",
                socialAccountId = ytAccount.id,
                actionDate = today,
                actionName = "Research/viewing session",
                status = "done",
                notes = "Researched zero-trust identity architectures"
            )
        )
        socialDao.insertActionRecord(
            SocialActionRecordEntity(
                id = "${igAccount.id}_${today}_1",
                socialAccountId = igAccount.id,
                actionDate = today,
                actionName = "Post published",
                status = "done",
                notes = "Carousel on SQLite indexing tips"
            )
        )

        // Starter Content Idea
        socialDao.insertContentIdea(
            ContentIdeaEntity(
                title = "Why Least Privilege Breaks Production (And How To Fix It)",
                description = "Breakdown of common AWS IAM misconfigurations and automated policy generators.",
                niche = "Cybersecurity",
                format = "long_video",
                status = "draft",
                plannedDate = today,
                tags = "aws, iam, cloudsecurity"
            )
        )

        // Starter Prayers for Today
        prayerDao.insertOrUpdatePrayerRecord(
            PrayerRecordEntity(
                id = "${today}_fajr",
                prayerDate = today,
                prayerName = "fajr",
                status = "prayed",
                notes = "Prayed in congregation"
            )
        )
        prayerDao.insertOrUpdatePrayerRecord(
            PrayerRecordEntity(
                id = "${today}_dhuhr",
                prayerDate = today,
                prayerName = "dhuhr",
                status = "prayed"
            )
        )
        prayerDao.insertOrUpdatePrayerRecord(
            PrayerRecordEntity(
                id = "${today}_asr",
                prayerDate = today,
                prayerName = "asr",
                status = "not_recorded"
            )
        )
        prayerDao.insertOrUpdatePrayerRecord(
            PrayerRecordEntity(
                id = "${today}_maghrib",
                prayerDate = today,
                prayerName = "maghrib",
                status = "not_recorded"
            )
        )
        prayerDao.insertOrUpdatePrayerRecord(
            PrayerRecordEntity(
                id = "${today}_isha",
                prayerDate = today,
                prayerName = "isha",
                status = "not_recorded"
            )
        )

        // Starter Religious Topics & Notes & Sources
        val topic1 = ReligiousTopicEntity(
            id = "topic_intention",
            name = "Intention & Sincerity (Ikhlas)",
            description = "Reflections on purifying intentions in daily work, learning, and service."
        )
        val topic2 = ReligiousTopicEntity(
            id = "topic_discipline",
            name = "Consistency & Istiqamah",
            description = "Remaining steadfast in prayer, character, and continuous knowledge."
        )
        religiousDao.insertTopic(topic1)
        religiousDao.insertTopic(topic2)

        val source1 = ReligiousSourceEntity(
            id = "src_bukhari_1",
            title = "Sahih al-Bukhari: Book of Revelation, Hadith 1",
            authorOrSpeaker = "Narrated by 'Umar bin Al-Khattab (RA)",
            publisherOrSite = "Sunnah.com",
            url = "https://sunnah.com/bukhari:1",
            userSummary = "Actions are judged by intentions. Every deed derives its ultimate value from the internal purpose behind it."
        )
        religiousDao.insertSource(source1)

        val note1 = ReligiousNoteEntity(
            id = "note_ikhlas_work",
            topicId = topic1.id,
            topicName = topic1.name,
            title = "Turning Daily Engineering into Worship via Intention",
            body = "When studying distributed systems, writing clean code, or building tools that empower users, renew the intention: to seek lawful sustenance, preserve security, help others with knowledge, and cultivate excellence (Ihsan). Even routine technical labor gains immense spiritual weight when framed with sincere purpose.",
            isPinned = true,
            tags = "intention, work, ikhlas, ihsan",
            sourceTitle = source1.title,
            sourceUrl = source1.url
        )
        religiousDao.insertNote(note1)
    }
}
