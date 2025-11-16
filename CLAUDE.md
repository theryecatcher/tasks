# CLAUDE.md - Tasks Project Guide

## Project Overview

**Tasks** is an open-source Android task management and productivity application based on the discontinued Astrid app (acquired and discontinued in 2013). The app is available on Google Play and F-Droid, and serves as a feature-rich alternative for managing tasks, reminders, and to-do lists.

**Website**: [tasks.org](https://tasks.org)
**Repository**: [github.com/tasks/tasks](https://github.com/tasks/tasks)

## Key Features

- Task management with reminders and notifications
- Multiple synchronization backends (CalDAV, Google Tasks, EteSync, OpenTasks)
- Location-based reminders (Mapbox, Google Maps)
- Cloud backup (Google Drive)
- Tags and filters
- Recurring tasks
- Subtasks
- Voice input
- Wear OS support
- Extensive localization support via Weblate

## Technology Stack

### Core Technologies
- **Language**: Kotlin (with some legacy Java)
- **Build System**: Gradle (Kotlin DSL)
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: Latest Android version
- **Java Version**: Java 17

### Major Dependencies
- **UI Framework**: Jetpack Compose (migration in progress) + legacy View-based UI
- **Dependency Injection**: Dagger Hilt
- **Database**: Room (SQLite)
- **Async**: Kotlin Coroutines
- **Networking**: OkHttp, Retrofit (for CalDAV, Google APIs)
- **Firebase**: Crashlytics, Analytics (GooglePlay variant only)
- **Location**: Mapbox SDK, Google Maps/Places
- **Serialization**: Kotlin Serialization, Protobuf
- **Build Tools**: KSP (Kotlin Symbol Processing)

### Build Features
- View Binding & Data Binding enabled
- Jetpack Compose enabled
- Core library desugaring enabled
- Compose compiler metrics enabled

## Project Structure

```
tasks/
├── app/                          # Main application module
│   └── src/main/java/org/tasks/
│       ├── activities/           # Activity components
│       ├── caldav/              # CalDAV sync implementation
│       ├── compose/             # Jetpack Compose UI components
│       ├── data/                # Data models
│       ├── db/                  # Room database definitions
│       ├── drive/               # Google Drive backup
│       ├── etebase/             # EteSync integration
│       ├── filters/             # Task filtering logic
│       ├── fragments/           # Fragment components (legacy UI)
│       ├── gtasks/              # Google Tasks sync
│       ├── injection/           # Dagger Hilt modules
│       ├── jobs/                # Background job scheduling
│       ├── location/            # Location services
│       ├── notifications/       # Notification management
│       ├── preferences/         # Settings and preferences
│       ├── sync/                # Synchronization logic
│       ├── tasklist/            # Task list UI/logic
│       ├── themes/              # Theming
│       ├── ui/                  # UI components
│       ├── wear/                # Wear OS integration
│       └── widget/              # Home screen widgets
├── data/                        # Data layer module
├── kmp/                         # Kotlin Multiplatform module
├── wear/                        # Wear OS app module
├── wear-datalayer/              # Wear OS data layer
├── fastlane/                    # CI/CD automation
└── gradle/                      # Gradle configuration
```

## Build Variants

The project uses flavor dimensions for different app stores:

### Store Flavors
1. **googleplay**: Full-featured variant with Google Play Services
   - Firebase Crashlytics & Analytics
   - Google Tasks sync
   - Google Drive backup
   - Google Maps & Places

2. **fdroid**: Open-source variant without proprietary dependencies
   - No Google Play Services
   - No Firebase
   - Uses Mapbox instead of Google Maps
   - Available on F-Droid

3. **wear**: Wear OS variant

### Build Types
- **debug**: Development builds with debug tools
- **release**: Production builds with ProGuard/R8 optimization

## Development Setup

### Prerequisites
1. Android Studio Canary build (requires bleeding-edge features)
2. JDK 17
3. Android SDK with latest build tools

### Required API Keys

Create a `gradle.properties` file in your Gradle user home directory with:

```properties
# Mapbox (required for location features)
tasks_mapbox_key_debug=YOUR_MAPBOX_KEY
tasks_mapbox_key=YOUR_MAPBOX_KEY

# Google Maps & Places (googleplay variant only)
tasks_google_key_debug=YOUR_GOOGLE_API_KEY
tasks_google_key=YOUR_GOOGLE_API_KEY

# Release signing (release builds only)
tasksKeyAlias=YOUR_KEY_ALIAS
tasksStoreFile=/path/to/keystore
tasksStorePassword=YOUR_STORE_PASSWORD
tasksKeyPassword=YOUR_KEY_PASSWORD
```

### API Setup
1. **Mapbox**: Register at [mapbox.com](https://www.mapbox.com) for location services
2. **Google Tasks/Drive**: Enable APIs at [cloud.google.com](https://cloud.google.com)
   - Google Tasks API
   - Google Drive API
   - Create OAuth 2.0 credentials
3. **Google Maps/Places**: Enable at [cloud.google.com](https://cloud.google.com)
   - Google Maps SDK for Android
   - Google Places API

## Architecture Patterns

### Dependency Injection
- Uses Dagger Hilt throughout the application
- Module definitions in `app/src/main/java/org/tasks/injection/`
- ViewModels are injected with `@HiltViewModel`

### Database
- Room database with DAO pattern
- Database definitions in `app/src/main/java/org/tasks/db/`
- Migrations handled in database class

### UI Architecture
- **Legacy**: Fragment-based with ViewModels
- **Modern**: Jetpack Compose with ViewModels
- Gradual migration from XML layouts to Compose

### Synchronization
- Background sync using WorkManager
- CalDAV client implementation for standard CalDAV servers
- Google Tasks API for Google Tasks sync
- Etebase for encrypted sync

### Background Work
- WorkManager for scheduled tasks
- AlarmManager for time-sensitive reminders
- Foreground services for sync operations

## Important Files

- `app/build.gradle.kts`: Main app build configuration
- `settings.gradle.kts`: Project settings and module configuration
- `gradle/libs.versions.toml`: Centralized dependency version management
- `app/src/main/AndroidManifest.xml`: App permissions and components
- `CONTRIBUTING.md`: Contribution guidelines
- `CHANGELOG.md`: Version history

## Common Tasks

### Building the App
```bash
# Debug build (F-Droid variant)
./gradlew assembleFdroidDebug

# Debug build (Google Play variant)
./gradlew assembleGoogleplayDebug

# Release build
./gradlew assembleRelease
```

### Running Tests
```bash
# Unit tests
./gradlew test

# Instrumented tests
./gradlew connectedAndroidTest
```

### Code Quality
```bash
# Lint checks
./gradlew lint

# Generate dependency diff
./update_dependency_diff
```

## Translation

Translations are managed through [Weblate](https://hosted.weblate.org/projects/tasks/android). The project supports numerous languages with active community translation.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for detailed contribution guidelines including:
- Translation workflow
- Issue reporting guidelines
- Code contribution process
- Development environment setup

## Key Considerations

### Security
- Handles sensitive data (task content, sync credentials)
- Supports encrypted sync via Etebase
- OAuth 2.0 for Google services
- Secure credential storage using Android Keystore

### Performance
- Background sync optimization to preserve battery
- Efficient database queries with Room
- Lazy loading for large task lists
- Compose compiler metrics tracked for optimization

### Privacy
- F-Droid variant has no tracking or analytics
- Google Play variant uses Firebase Crashlytics/Analytics (opt-in)
- Local-first architecture with optional sync

## Build Distribution

The project generates dependency reports for different variants:
- `deps_fdroid.txt`: F-Droid variant dependencies
- `deps_googleplay.txt`: Google Play variant dependencies
- `deps_wear.txt`: Wear OS variant dependencies

These help track and audit the dependency tree for each variant.

## Resources

- **Documentation**: [tasks.org/docs](https://tasks.org/docs)
- **Discussions**: [GitHub Discussions](https://github.com/tasks/tasks/discussions)
- **Issue Tracker**: [GitHub Issues](https://github.com/tasks/tasks/issues)
- **Translations**: [Weblate](https://hosted.weblate.org/projects/tasks/android)

## License

See [LICENSE](LICENSE) file for details (GPLv3).
