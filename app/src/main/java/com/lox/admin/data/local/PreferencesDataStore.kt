package com.lox.admin.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.rxjava3.RxPreferenceDataStoreBuilder
import androidx.datastore.rxjava3.RxDataStore
import com.lox.admin.data.api.BaseModels.EntityStatus
import com.lox.admin.data.api.BaseModels.UserRole
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.Singleton
import dagger.Module
import dagger.Provides
import io.reactivex.rxjava3.core.Completable
import io.reactivex.rxjava3.core.Flowable
import io.reactivex.rxjava3.core.Single
import javax.inject.Inject

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): RxDataStore<Preferences> {
        return RxPreferenceDataStoreBuilder(context, "lox_admin_prefs").build()
    }

    @Provides
    @Singleton
    fun providePreferencesManager(dataStore: RxDataStore<Preferences>): PreferencesManager {
        return PreferencesManager(dataStore)
    }
}

class PreferencesManager @Inject constructor(
    private val dataStore: RxDataStore<Preferences>
) {
    // Keys
    private val ACCESS_TOKEN = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    private val USER_ID = longPreferencesKey("user_id")
    private val USER_EMAIL = stringPreferencesKey("user_email")
    private val USER_NAME = stringPreferencesKey("user_name")
    private val USER_ROLE = stringPreferencesKey("user_role")
    private val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    
    // Settings
    private val SYNC_INTERVAL = intPreferencesKey("sync_interval_minutes")
    private val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
    private val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    private val THEME_MODE = intPreferencesKey("theme_mode") // 0=system, 1=light, 2=dark
    private val LANGUAGE = stringPreferencesKey("language")
    private val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
    
    // Dashboard
    private val LAST_DASHBOARD_SYNC = longPreferencesKey("last_dashboard_sync")
    private val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")

    // Token Management
    suspend fun getAccessToken(): String? = dataStore.data
        .map { it[ACCESS_TOKEN] }
        .firstOrNull()

    suspend fun setAccessToken(token: String) = dataStore.edit { it[ACCESS_TOKEN] = token }

    suspend fun getRefreshToken(): String? = dataStore.data
        .map { it[REFRESH_TOKEN] }
        .firstOrNull()

    suspend fun setRefreshToken(token: String) = dataStore.edit { it[REFRESH_TOKEN] = token }

    suspend fun clearTokens() = dataStore.edit {
        it[ACCESS_TOKEN] = null
        it[REFRESH_TOKEN] = null
    }

    // User Session
    suspend fun isLoggedIn(): Boolean = dataStore.data
        .map { it[IS_LOGGED_IN] ?: false }
        .firstOrNull() ?: false

    suspend fun setLoggedIn(loggedIn: Boolean) = dataStore.edit { it[IS_LOGGED_IN] = loggedIn }

    suspend fun getUserId(): Long? = dataStore.data
        .map { it[USER_ID] }
        .firstOrNull()

    suspend fun setUserId(id: Long) = dataStore.edit { it[USER_ID] = id }

    suspend fun getUserEmail(): String? = dataStore.data
        .map { it[USER_EMAIL] }
        .firstOrNull()

    suspend fun setUserEmail(email: String) = dataStore.edit { it[USER_EMAIL] = email }

    suspend fun getUserName(): String? = dataStore.data
        .map { it[USER_NAME] }
        .firstOrNull()

    suspend fun setUserName(name: String) = dataStore.edit { it[USER_NAME] = name }

    suspend fun getUserRole(): UserRole? = dataStore.data
        .map { it[USER_ROLE]?.let { UserRole.fromValue(it) } }
        .firstOrNull()

    suspend fun setUserRole(role: UserRole) = dataStore.edit { it[USER_ROLE] = role.value }

    suspend fun clearSession() = dataStore.edit {
        it[IS_LOGGED_IN] = false
        it[USER_ID] = null
        it[USER_EMAIL] = null
        it[USER_NAME] = null
        it[USER_ROLE] = null
    }

    // Settings
    suspend fun getSyncInterval(): Int = dataStore.data
        .map { it[SYNC_INTERVAL] ?: 15 }
        .firstOrNull() ?: 15

    suspend fun setSyncInterval(minutes: Int) = dataStore.edit { it[SYNC_INTERVAL] = minutes }

    suspend fun isAutoSyncEnabled(): Boolean = dataStore.data
        .map { it[AUTO_SYNC_ENABLED] ?: true }
        .firstOrNull() ?: true

    suspend fun setAutoSyncEnabled(enabled: Boolean) = dataStore.edit { it[AUTO_SYNC_ENABLED] = enabled }

    suspend fun areNotificationsEnabled(): Boolean = dataStore.data
        .map { it[NOTIFICATIONS_ENABLED] ?: true }
        .firstOrNull() ?: true

    suspend fun setNotificationsEnabled(enabled: Boolean) = dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }

    suspend fun getThemeMode(): Int = dataStore.data
        .map { it[THEME_MODE] ?: 0 }
        .firstOrNull() ?: 0

    suspend fun setThemeMode(mode: Int) = dataStore.edit { it[THEME_MODE] = mode }

    suspend fun getLanguage(): String = dataStore.data
        .map { it[LANGUAGE] ?: "ar" }
        .firstOrNull() ?: "ar"

    suspend fun setLanguage(lang: String) = dataStore.edit { it[LANGUAGE] = lang }

    suspend fun isBiometricEnabled(): Boolean = dataStore.data
        .map { it[BIOMETRIC_ENABLED] ?: false }
        .firstOrNull() ?: false

    suspend fun setBiometricEnabled(enabled: Boolean) = dataStore.edit { it[BIOMETRIC_ENABLED] = enabled }

    // Sync Timestamps
    suspend fun getLastDashboardSync(): Long = dataStore.data
        .map { it[LAST_DASHBOARD_SYNC] ?: 0L }
        .firstOrNull() ?: 0L

    suspend fun setLastDashboardSync(timestamp: Long) = dataStore.edit { it[LAST_DASHBOARD_SYNC] = timestamp }

    suspend fun getLastSyncTimestamp(): Long = dataStore.data
        .map { it[LAST_SYNC_TIMESTAMP] ?: 0L }
        .firstOrNull() ?: 0L

    suspend fun setLastSyncTimestamp(timestamp: Long) = dataStore.edit { it[LAST_SYNC_TIMESTAMP] = timestamp }

    // Flow-based getters for UI observation
    val accessTokenFlow: Flowable<String?> = dataStore.data.map { it[ACCESS_TOKEN] }
    val isLoggedInFlow: Flowable<Boolean> = dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    val syncIntervalFlow: Flowable<Int> = dataStore.data.map { it[SYNC_INTERVAL] ?: 15 }
    val autoSyncFlow: Flowable<Boolean> = dataStore.data.map { it[AUTO_SYNC_ENABLED] ?: true }
    val themeModeFlow: Flowable<Int> = dataStore.data.map { it[THEME_MODE] ?: 0 }
}