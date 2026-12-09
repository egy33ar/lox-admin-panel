package com.lox.admin.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.WorkManager
import androidx.work.PeriodicWorkRequest
import com.lox.admin.util.Extensions.launch
import java.util.concurrent.TimeUnit

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || 
            intent.action == Intent.ACTION_QUICKBOOT_POWERON) {
            
            Log.d("BootReceiver", "Device booted, starting sync service")
            
            // Start foreground service
            val serviceIntent = Intent(context, SyncForegroundService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            
            // Schedule periodic work
            schedulePeriodicSync(context)
        }
    }

    private fun schedulePeriodicSync(context: Context) {
        val syncRequest = PeriodicWorkRequest.Builder(SyncWorker::class.java, 15, TimeUnit.MINUTES)
            .setConstraints(androidx.work.Constraints.Builder()
                .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build())
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "lox_periodic_sync",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}