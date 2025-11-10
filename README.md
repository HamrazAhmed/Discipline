# Discipline — Personal Operating System for Daily Execution

A private, offline-first personal operating system built with **Android, Jetpack Compose, Kotlin Coroutines, and Room SQLite**.

Discipline brings your entire day into focus: daily tasks, continuous technical learning logs, creator and social channel operations, daily prayer tracking, and spiritual reflections — all in one unified, distraction-free app that respects your privacy.

---

## Why Discipline?

Most productivity setups are fragmented across five different apps: a to-do list, a Notion database for study notes, spreadsheets for social media channels, prayer reminder apps filled with ads, and random notepad files for reflections.

**Discipline solves this fragmentation:**
- **Zero Cloud Leaks:** Runs 100% locally on your phone. No tracking, no ads, no analytics, no subscription paywalls.
- **Directly Runnable Out of the Box:** Requires **no API keys** and **no backend server setup** to build and run.
- **Unified Daily Rhythm:** A central **Today Dashboard** aggregates your tasks, study logs, prayer checklists, and creator operations into a single glance.
- **Privacy by Design:** Social accounts and creator tools map email aliases for mental clarity without ever asking for or storing passwords.
- **Complete Data Sovereignty:** Export your entire life database to structured JSON with a single tap.

---

## Core Features & Pillars

### 1. Today Dashboard
- High-level bird's-eye view of your day: pending tasks, prayer completion, learning logged today, and social actions taken.
- Date navigation selector to review past logs or plan ahead.

### 2. Task Management & Daily Execution
- Create tasks with due dates, priorities (`Low`, `Medium`, `High`, `Urgent`), and customizable categories (`Dev`, `Study`, `Life`, `Health`).
- One-tap status toggling (`open` ↔ `completed`) with instant persistence and filtering.

### 3. Continuous Learning & Knowledge Base
- Structured study logs: record topic, sequence number (e.g., *Lesson 12 of Distributed Systems*), key concepts learned, and confidence level (1–5).
- Link external learning resources (documentation, course links, papers) directly to your session notes.

### 4. Creator Operations & Social Identity Mapping
- Keep track of YouTube channels, X/Twitter accounts, GitHub profiles, and blogs.
- Map which email identity and creator tools (e.g., video editors, AI tools, asset generators) belong to each niche.
- Ideation board: log content ideas from draft to production to publication.
- **Zero credential risk:** Never asks for or stores account passwords or OAuth tokens.

### 5. Daily Prayer Tracker
- Track the five daily prayers: **Fajr, Dhuhr, Asr, Maghrib, and Isha**.
- Supports statuses: `Prayed`, `Missed`, `Qaza` (made up), or `Not Recorded`.
- Add private reflection notes per prayer and navigate backward/forward across dates.

### 6. Spiritual Library & Reflections
- Organize reflections by topic (e.g., *Intention & Sincerity*, *Consistency & Istiqamah*).
- Attach verified references, authors, and source URLs with personal takeaways.
- Pin key notes to keep them visible.

### 7. Backup & Export Engine
- Export your entire database (tasks, learning entries, prayers, reflections, accounts) to a clean, standard JSON file anytime.
- **Google Drive Cloud Sync:** Zero-dependency REST v3 Google Drive cloud backup (`Discipline_Encrypted_Backup.pvault`) with military-grade AES-256-GCM encryption and offline snapshot persistence.

---

## Tech Stack & Architecture

- **Language:** Kotlin (100%)
- **UI Toolkit:** Jetpack Compose with Material 3 (Dynamic Light/Dark Themes)
- **Local Persistence:** Room SQLite Database with 17 structured entities and DAOs
- **Asynchronous Architecture:** Kotlin Coroutines & `StateFlow` (Unidirectional Data Flow)
- **Architecture Details:** See [SYSTEM_DESIGN.md](SYSTEM_DESIGN.md) and [ARCHITECTURE.md](ARCHITECTURE.md) for system design, diagrams, database schemas, and flow sequences.
- **User Guide:** See [USER_MANUAL.md](USER_MANUAL.md) for end-user instructions.

---

## Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (Ladybug / Iguana or newer recommended)
- Android SDK 34 (Android 14) or higher
- JDK 17 or higher
- A physical Android device (API 26+) or an Android Virtual Device (AVD) emulator

### Installation & Run

1. **Clone the repository:**
   ```bash
   git clone https://github.com/HamrazAhmed/Discipline.git
   cd Discipline
   ```

2. **Open in Android Studio:**
   - Launch Android Studio.
   - Select **Open** and choose the cloned `discipline-app` directory.
   - Allow Gradle to sync and download necessary dependencies.

3. **Run directly (Zero Setup Required):**
   - Click the green **Run** button (`Shift + F10`) or run from the terminal:
     ```bash
     ./gradlew installDebug
     ```
   - **No API keys or cloud credentials are required.** The app initializes an offline Room database preloaded with initial starter structures on first launch.

---

## Configuration & Environment

| Component | Status | Description |
| :--- | :--- | :--- |
| **Database** | Built-in | Pre-configured local Room SQLite database (`discipline_database`). |
| **API Keys** | **None Needed** | The application operates entirely offline with zero third-party dependencies. |
| **Signing** | Auto-fallback | Build scripts automatically use the Android SDK default debug keystore if no custom keystore is present. |

---

## Project Structure

```text
discipline-app/
├── app/
│   ├── build.gradle.kts         # Android application build configuration
│   └── src/main/java/com/example/
│       ├── MainActivity.kt      # Compose root and navigation scaffolding
│       ├── data/
│       │   ├── local/           # Room Database, DAOs, and 17 Domain Entities
│       │   └── repository/      # DisciplineRepository & JSON export engine
│       ├── ui/
│       │   ├── components/      # Top bars, bottom navigation, quick-add sheets
│       │   ├── screens/         # Today, Tasks, Learn, Social, Prayer, Library, Settings
│       │   ├── theme/           # Color palettes, typography, and Material 3 theme
│       │   └── viewmodel/       # DisciplineViewModel (UDF reactive state management)
│       └── res/                 # Vector drawables, mipmaps, and XML resources
├── SYSTEM_DESIGN.md             # Full technical system design and trade-offs
├── ARCHITECTURE.md              # Detailed architecture, UDF diagrams, and ER schemas
├── USER_MANUAL.md               # End-user guide
├── LICENSE                      # MIT License
└── README.md                    # Project documentation
```

---

## Data Privacy & Security

- **Local Storage Only:** Everything you record stays on your hardware.
- **No Third-Party Trackers:** No Google Analytics, no Firebase Crashlytics, no Facebook SDK.
- **Account Safety:** Creator and social modules are designed to organize workflows without storing sensitive credentials or tokens.

---

## License

This project is licensed under the [MIT License](LICENSE).
