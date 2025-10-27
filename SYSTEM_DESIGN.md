# System Design — Discipline

**Discipline** is an offline-first Personal Operating System (Life OS) for Android built with **Kotlin, Jetpack Compose (Material 3), Kotlin Coroutines & `StateFlow`, Room SQLite (17 entities across 6 DAOs), and PBKDF2 + AES-256-GCM encrypted Google Drive cloud backup**.

---

## 1. System Goals & Design Principles

1. **Unified Local-First Architecture:** Eliminates context switching across separate task, study, creator operations, prayer tracking, and note-taking apps by unifying all domains under a single reactive SQLite database (`discipline_database`).
2. **Zero Mandatory External Dependencies:** Operates completely offline out of the box—requiring zero accounts, zero servers, and zero API keys.
3. **Unidirectional Data Flow (UDF):** Compose screens observe `StateFlow` projections exposed by `DisciplineViewModel` (`WhileSubscribed(5000)`), ensuring deterministic state consistency and automatic recomposition on DB mutations.
4. **End-to-End Encrypted Cloud Portability:** Combines transparent JSON sovereignty export with passphrase-derived **AES-256-GCM** encrypted Google Drive REST v3 backups (`Discipline_Encrypted_Backup.pvault`).

---

## 2. High-Level Component Architecture

```mermaid
flowchart TD
    subgraph UI["Presentation Layer (Jetpack Compose + Material 3)"]
        MA["MainActivity (Bottom Nav + QuickAddBottomSheet)"]
        TODAY["TodayScreen (Daily Rollup Dashboard)"]
        TASKS["TasksScreen & TaskDetailDialog"]
        LEARN["LearningScreen & LearningEntryDialog"]
        SOCIAL["SocialScreen & ContentIdeaDialog & SocialAccountDialog"]
        PRAYER["PrayerTrackerScreen"]
        REL["ReligiousLibraryScreen & ReligiousNoteDialog"]
        SEARCH["GlobalSearchScreen & InsightsScreen"]
        SET["SettingsScreen & ExportDialog"]
    end

    subgraph VM["State Management Layer"]
        DVM["DisciplineViewModel (Reactive StateFlows + Date Switching)"]
    end

    subgraph Data["Persistence & Cloud Sync Layer"]
        REPO["DisciplineRepository (CRUD, Seeding, JSON Export/Restore, Crypto)"]
        DB[("DisciplineDatabase (Room SQLite, 17 Entities, 6 DAOs)")]
        DRV["GoogleDriveSyncManager (OkHttp REST v3)"]
    end

    UI --> DVM --> REPO
    REPO --> DB & DRV
    DRV --> DriveAPI["Google Drive REST v3"]
```

---

## 3. Domain & Database Architecture (`DisciplineDatabase`)

`DisciplineDatabase` models five distinct life pillars across **17 entities and 6 DAOs**:

| Module | DAO | Entities | Responsibility |
|---|---|---|---|
| **Daily Execution** | `TaskDao` | `TaskEntity` | Priority-ranked tasks, due dates/times, estimates, and completion timestamps. |
| **Learning & Knowledge** | `LearningDao` | `LearningAreaEntity`, `CourseEntity`, `LearningSeriesEntity`, `LearningEntryEntity`, `ResourceEntity` | Structured curriculum logs, sequence tracking, confidence (`1–5`), and external reference links. |
| **Creator Operations** | `SocialDao` | `SocialAccountEntity`, `SocialActionRecordEntity`, `EmailIdentityEntity`, `CreatorToolEntity`, `ContentIdeaEntity`, `PublicationEntity` | Non-credential alias/tool mapping, content pipeline (`draft` -> published), and daily channel actions. |
| **Prayer Consistency** | `PrayerDao` | `PrayerRecordEntity` | Five daily prayers (`fajr`, `dhuhr`, `asr`, `maghrib`, `isha`) per date with status (`prayed`, `missed`, `qaza`, `not_recorded`) and notes. |
| **Spiritual Library** | `ReligiousDao` | `ReligiousTopicEntity`, `ReligiousSourceEntity`, `ReligiousNoteEntity` | Categorized reflections, verified source citations, pinning, and tagging. |
| **Configuration** | `SettingsDao` | `UserSettingsEntity` | Widget toggles, theme preference, IANA timezone (`UTC` default), and display preferences. |

---

## 4. Security, Portability & Google Drive Sync Flow

### 4.1 Credential & Manifest Hygiene
- Creator/social modules intentionally store only organizational metadata (handles, niche labels, email aliases) and **never store passwords or OAuth credentials**.
- `android:allowBackup="false"` blocks unencrypted ADB backup extraction of `discipline_database`.

### 4.2 Encrypted Vault Backup & Google Drive Flow (`DisciplineRepository` + `GoogleDriveSyncManager`)

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant UI as SettingsScreen
    participant VM as DisciplineViewModel
    participant Repo as DisciplineRepository
    participant DRV as GoogleDriveSyncManager

    User->>UI: Opens Google Drive Cloud Backup & enters Passphrase
    UI->>VM: pushBackupToGoogleDrive(context, passphrase, token)
    VM->>Repo: createEncryptedBackup(passphrase)
    Repo->>Repo: exportDataAsJson() [tasks, learning, prayers, notes, social]
    Repo->>Repo: PBKDF2WithHmacSHA256 (600k iters, 16B salt) + AES-256-GCM (12B IV)
    Repo->>Repo: Prepend magic "DSBK" + salt + IV + ciphertext -> Base64
    Repo->>DRV: uploadToGoogleDrive(base64Payload, token)
    DRV->>DRV: Cache locally (filesDir/Discipline_Encrypted_Backup.pvault)
    alt OAuth Token Provided
        DRV->>DRV: Multipart POST or media PATCH to /drive/v3/files
    end
    DRV-->>VM: Update syncStatus ("Synced to Drive")
```

---

## 5. Architectural Trade-Offs

- **Unified Local SQLite vs. Micro-Services:** Consolidating 17 entities into one local Room instance avoids network latency, cross-service auth overhead, and cloud storage costs, while exposing `GlobalSearchScreen` across tasks, learning entries, and spiritual notes simultaneously.
- **Schema Migration Strategy:** `DisciplineDatabase` uses `.fallbackToDestructiveMigration()` at `version = 1`; future schema evolutions should introduce explicit `Migration` scripts paired with automatic pre-migration JSON/encrypted backups.
