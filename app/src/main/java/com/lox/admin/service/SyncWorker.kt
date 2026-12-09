package com.lox.admin.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lox.admin.data.api.settings.SettingsModels.DashboardStatsDto
import com.lox.admin.data.repository.SettingsRepository
import com.lox.admin.domain.repository.SettingsRepository as DomainSettingsRepository
import dagger.hilt.android.scopes.Singleton
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val settingsRepository: DomainSettingsRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                // Fetch dashboard stats to trigger background sync
                val statsResult = settingsRepository.getDashboardStats()
                when (statsResult) {
                    is Result.Success -> {
                        // Stats fetched successfully, data is cached
                        Result.success()
                    }
                    is Result.Failure -> {
                        // Retry with exponential backoff
                        Result.retry()
                    }
                }
            } catch (e: Exception) {
                Result.retry()
            }
        }
    }
}