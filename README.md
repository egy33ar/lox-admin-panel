# LOX Admin Panel - Android Application

A comprehensive Android admin panel for managing LOX SMS services, built with modern Android technologies.

## Features

- **Authentication**: Secure login with token-based auth, biometric support, offline token caching
- **Dashboard**: Real-time stats, quick actions, recent activity, system health monitoring
- **Agents Management**: Full CRUD for agents, bulk operations, status management, commissions
- **Numbers Management**: Phone numbers, blacklist, rate cards, allocation history
- **SMS Management**: Inbound SMS, message logs, statistics, test numbers
- **SMPP Management**: SMPP accounts, sessions, throughput, DLR, connection logs
- **Firewall**: Blocked IPs, events, statistics, bulk operations
- **Reports**: Business reports with date ranges, granularity, export
- **Payouts**: Rate management, payout requests, approval workflow
- **Users**: Users, clients, registration requests, login activity, audit logs, hierarchy
- **Settings**: General, appearance, notifications, sync, about

## Architecture

- **Clean Architecture** with MVVM
- **Hilt** for Dependency Injection
- **Room** for offline-first local database
- **DataStore** for preferences
- **Retrofit + OkHttp** for networking
- **Jetpack Compose** with Material3 for UI
- **Kotlin Coroutines + Flow** for async
- **WorkManager** for background sync
- **KSP** for code generation

## Requirements

- Android Studio Koala (2024.1.1) or later
- JDK 17
- Android SDK 34 (compile), min SDK 24
- Gradle 8.5+

## Setup

1. Clone the repository
2. Open in Android Studio
3. Copy `keystore.properties.template` to `keystore.properties` and configure signing
4. Update `ApiConstants.BASE_URL` in `app/src/main/java/com/lox/admin/data/api/ApiConstants.kt` with your API endpoint
5. Build and run

## Configuration

### API Base URL
Edit `ApiConstants.kt`:
```kotlin
const val BASE_URL = "https://your-api-endpoint.com/"
```

### Signing Config
Create `keystore.properties`:
```properties
storeFile=../keystore.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

### Theming
- Light theme: `res/values/themes.xml`, `res/values/colors.xml`
- Dark theme: `res/values-night/themes.xml`, `res/values-night/colors.xml`
- RTL/Arabic: All strings in `res/values/strings.xml`

## Building

### Debug
```bash
./gradlew assembleDebug
```

### Release
```bash
./gradlew bundleRelease
```

## Project Structure

```
app/
├── src/main/java/com/lox/admin/
│   ├── data/
│   │   ├── api/           # Retrofit service & models (100+ endpoints)
│   │   ├── local/         # Room database, DataStore
│   │   └── repository/    # Repository implementations
│   ├── domain/
│   │   ├── repository/    # Repository interfaces
│   │   └── usecase/       # Business logic use cases
│   ├── presentation/
│   │   ├── navigation/    # Navigation graph
│   │   ├── ui/            # Compose screens
│   │   └── viewmodel/     # ViewModels
│   ├── di/                # Hilt modules
│   ├── util/              # Extensions, helpers
│   └── service/           # Foreground service, WorkManager, BootReceiver
├── src/main/res/
│   ├── values/            # Strings, colors, themes (Arabic/RTL)
│   ├── values-night/      # Dark theme
│   ├── drawable/          # Vector drawables
│   └── mipmap-*/          # App icons
└── build.gradle.kts
```

## API Endpoints Covered

All 100+ LOX SMS API endpoints are mapped:
- Authentication (login, logout, profile, password, 2FA)
- Agents (CRUD, bulk, status, commissions, exports)
- Numbers (CRUD, bulk, blacklist, rates, ranges, exports)
- SMS (inbound, logs, stats, test numbers)
- SMPP (accounts, sessions, throughput, DLR, logs, server info)
- Firewall (block/unblock, events, stats)
- Reports (business reports)
- Payouts (rates, requests, approve/reject)
- Users (users, clients, registrations, activity, audit, hierarchy)
- Settings (settings, announcements, auto-reclaim, backup, CLI, info)

## License

Proprietary - LOX SMS Platform