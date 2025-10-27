# Architecture & Technical Design — Discipline

## 1. Architectural Philosophy & Overview

**Discipline** is engineered as a private, local-first **Personal Operating System (Life OS)** for Android. It unites daily task execution, technical study logging, social media operations, creator identity management, daily prayer tracking, and spiritual knowledge into a single unified workspace.

### Core Architectural Pillars
- **Zero Cloud Dependence (Local-First):** All user records are stored strictly in an encrypted/local SQLite database using Room. The application requires **zero external servers, accounts, or mandatory API keys** to run.
- **Unidirectional Data Flow (UDF):** Every UI component receives state through Kotlin Coroutines `StateFlow` and dispatches user actions back down through `DisciplineViewModel` to the repository.
- **Strict Privacy & Anti-Surveillance:** No telemetry, analytics, ad networks, or background scrapers. Creator tools and social accounts record email aliases for organizational clarity without ever requesting or storing account passwords.
- **Data Sovereignty:** Complete two-way portability with integrated full-database JSON export.

---

## 2. High-Level System Architecture

```mermaid
flowchart TD
    subgraph UI_Layer ["Jetpack Compose UI Layer"]
        MA[MainActivity]
        TodayScreen[Today Dashboard]
        TasksScreen[Task Manager]
        LearnScreen[Learning Log & Courses]
        SocialScreen[Creator & Social Operations]
        PrayerScreen[Daily Prayer Tracker]
        ReligiousScreen[Spiritual Notes Library]
        SettingsScreen[Settings & JSON Backup]
        GlobalSearch[Global Search Engine]
    end

    subgraph State_Layer ["State & ViewModel Layer"]
        VM[DisciplineViewModel]
        StateFlows["Reactive StateFlows (activeTasks, todayPrayers, etc.)"]
    end

    subgraph Repository_Layer ["Repository Layer"]
        Repo[DisciplineRepository]
        ExportEngine[JSON Serialization Engine]
    end

    subgraph Persistence_Layer ["Local Persistence (Room SQLite)"]
        DB[(DisciplineDatabase)]
        TaskDao[TaskDao]
        LearningDao[LearningDao]
        SocialDao[SocialDao]
        PrayerDao[PrayerDao]
        ReligiousDao[ReligiousDao]
        SettingsDao[SettingsDao]
    end

    MA --> VM
    TodayScreen --> VM
    TasksScreen --> VM
    LearnScreen --> VM
    SocialScreen --> VM
    PrayerScreen --> VM
    ReligiousScreen --> VM
    SettingsScreen --> VM
    GlobalSearch --> VM

    VM --> StateFlows
    VM --> Repo
    Repo --> ExportEngine
    Repo --> TaskDao
    Repo --> LearningDao
    Repo --> SocialDao
    Repo --> PrayerDao
    Repo --> ReligiousDao
    Repo --> SettingsDao

    TaskDao --> DB
    LearningDao --> DB
    SocialDao --> DB
    PrayerDao --> DB
    ReligiousDao --> DB
    SettingsDao --> DB
```

---

## 3. Data Flow & Reactive State Sequence

Whenever a user marks a task complete, logs a learning entry, or checks off a prayer, the update flows asynchronously through Kotlin coroutines to Room, immediately emitting fresh state to Compose:

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant Screen as Compose Screen (e.g. PrayerTracker)
    participant VM as DisciplineViewModel
    participant Repo as DisciplineRepository
    participant Dao as Room DAO (e.g. PrayerDao)
    participant DB as SQLite Storage

    User->>Screen: Tap "Prayed" on Dhuhr
    Screen->>VM: updatePrayerStatus("2026-11-21", "dhuhr", "prayed")
    VM->>Repo: updatePrayerStatus(...)
    Repo->>Dao: insertOrUpdatePrayerRecord(...)
    Dao->>DB: UPSERT INTO prayer_records
    DB-->>Dao: SQLite commit ok
    Dao-->>Repo: Flow<List<PrayerRecordEntity>> emits updated snapshot
    Repo-->>VM: StateFlow emits new list to collectors
    VM-->>Screen: Recompose with green checked badge
    Screen-->>User: Immediate UI confirmation
```

---

## 4. Database Schema & Domain Models

The database consists of 17 interconnected Room entities organized into five core functional modules:

```mermaid
erDiagram
    TaskEntity {
        string id PK
        string title
        string description
        string dueDate
        string priority
        string category
        string status
        long createdAt
        long completedAt
    }

    LearningEntryEntity {
        string id PK
        string sequenceLabel
        string title
        string entryDate
        string summary
        string conceptsLearned
        int confidence
        string seriesId FK
    }

    ResourceEntity {
        string id PK
        string learningEntryId FK
        string title
        string url
        string type
    }

    SocialAccountEntity {
        string id PK
        string platform
        string handle
        string emailIdentityId FK
        string niche
        string primaryToolId FK
    }

    SocialActionRecordEntity {
        string id PK
        string socialAccountId FK
        string actionDate
        string actionType
        string notes
    }

    PrayerRecordEntity {
        string id PK
        string prayerDate
        string prayerName
        string status
        long recordedAt
        string notes
    }

    ReligiousNoteEntity {
        string id PK
        string topicId FK
        string topicName
        string title
        string body
        string tags
        string sourceTitle
        string sourceUrl
        boolean isPinned
    }

    UserSettingsEntity {
        int id PK
        string theme
        string userName
        boolean notificationsEnabled
    }

    LearningEntryEntity ||--o{ ResourceEntity : "contains"
    SocialAccountEntity ||--o{ SocialActionRecordEntity : "records daily actions"
```

### Module Breakdown:
1. **Daily Execution:** `TaskEntity` supports priorities (`low`, `medium`, `high`, `urgent`), dates, categories, and binary or status transitions (`open`, `in_progress`, `completed`).
2. **Knowledge & Study:** `LearningAreaEntity`, `CourseEntity`, `LearningSeriesEntity`, `LearningEntryEntity`, and `ResourceEntity` track topics like Distributed Systems, Security, or Mobile Engineering, logging study sessions with confidence ratings (1–5) and linked research URLs.
3. **Creator Operations:** `SocialAccountEntity`, `EmailIdentityEntity`, and `CreatorToolEntity` allow mapping channels to specific aliases and toolsets without compromising login credentials. `ContentIdeaEntity` manages content production pipelines (`idea`, `scripting`, `produced`, `published`).
4. **Islamic Prayer Tracker:** `PrayerRecordEntity` tracks daily prayers (`fajr`, `dhuhr`, `asr`, `maghrib`, `isha`) across statuses (`prayed`, `missed`, `qaza`, `not_recorded`).
5. **Spiritual Library:** `ReligiousTopicEntity`, `ReligiousSourceEntity`, and `ReligiousNoteEntity` capture verified citations (e.g. Sahih al-Bukhari) and personal reflections.

---

## 5. Security, Privacy & Data Protection

| Security Vector | Implementation Detail |
| :--- | :--- |
| **Network Isolation** | Zero network calls are required for daily operations. The app runs 100% offline. |
| **Credential Hygiene** | Absolutely no account passwords, recovery tokens, or API secrets are stored for social accounts or email identities. |
| **Signing Safety** | Build scripts use conditional keystore detection: local `debug.keystore` is used if available, otherwise Android Studio's standard debug keystore is applied without failing the build. |
| **Data Sovereignty** | Integrated `exportDataAsJson()` serializes all Room tables into a clean, human-readable JSON payload for instant offloading or backups. |
