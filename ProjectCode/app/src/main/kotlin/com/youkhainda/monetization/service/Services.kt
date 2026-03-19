package com.youkhainda.monetization.service

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.provider.Settings
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.youkhainda.monetization.data.local.DailyEngagementDao
import com.youkhainda.monetization.data.local.TransactionDao
import com.youkhainda.monetization.data.local.UserDao
import com.youkhainda.monetization.data.model.DailyEngagementEntity
import com.youkhainda.monetization.data.model.TransactionEntity
import com.youkhainda.monetization.di.DatabaseModule
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Inject

// ==================== Ad Tracking Service ====================

@AndroidEntryPoint
class AdTrackingService : Service() {

    @Inject
    lateinit var userDao: UserDao

    @Inject
    lateinit var transactionDao: TransactionDao

    @Inject
    lateinit var dailyEngagementDao: DailyEngagementDao

    private val binder = AdTrackingBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())

    inner class AdTrackingBinder : Binder() {
        fun getService(): AdTrackingService = this@AdTrackingService
    }

    override fun onCreate() {
        super.onCreate()
        Timber.d("AdTrackingService created")
        initializeTracking()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("AdTrackingService started")
        startForegroundTracking()
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Timber.d("AdTrackingService destroyed")
    }

    private fun initializeTracking() {
        // Schedule periodic sync tasks
        schedulePeriodicDataSync()
    }

    private fun startForegroundTracking() {
        // Create notification for foreground service
        val notification = android.app.Notification.Builder(this, "ad_tracking_channel")
            .setContentTitle("Monetization App")
            .setContentText("Tracking your earnings...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        startForeground(1001, notification)
    }

    private fun schedulePeriodicDataSync() {
        val syncWork = PeriodicWorkRequestBuilder<DataSyncWorker>(
            15,
            TimeUnit.MINUTES
        ).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "ad_data_sync",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            syncWork
        )
    }

    suspend fun recordAdView(
        userId: String,
        adId: String,
        network: String,
        reward: Double,
        duration: Long
    ) {
        serviceScope.launch {
            try {
                val transactionId = "ad_${System.currentTimeMillis()}_${(Math.random() * 1000).toInt()}"
                val transaction = TransactionEntity(
                    transactionId = transactionId,
                    userId = userId,
                    type = "WATCHED_AD",
                    amount = reward,
                    description = "Watched $network ad",
                    adNetwork = network,
                    adId = adId,
                    timestamp = System.currentTimeMillis()
                )

                transactionDao.insertTransaction(transaction)
                userDao.incrementBalance(userId, reward)

                // Update daily engagement
                val today = getTodayTimestamp()
                val engagement = dailyEngagementDao.getEngagementForDate(userId, today)

                if (engagement != null) {
                    dailyEngagementDao.updateAdWatched(userId, today, duration, reward)
                } else {
                    val newEngagement = DailyEngagementEntity(
                        engagementId = "eng_${System.currentTimeMillis()}",
                        userId = userId,
                        date = today,
                        screenOnDuration = duration,
                        adsWatched = 1,
                        totalEarned = reward
                    )
                    dailyEngagementDao.insertEngagement(newEngagement)
                }

                Timber.d("Ad view recorded: $adId - Reward: $$reward")
            } catch (e: Exception) {
                Timber.e(e, "Error recording ad view")
            }
        }
    }

    private fun getTodayTimestamp(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        return calendar.timeInMillis
    }
}

// ==================== Engagement Tracking Service ====================

@AndroidEntryPoint
class EngagementTrackerService : Service() {

    @Inject
    lateinit var dailyEngagementDao: DailyEngagementDao

    private val binder = EngagementTrackerBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())

    inner class EngagementTrackerBinder : Binder() {
        fun getService(): EngagementTrackerService = this@EngagementTrackerService
    }

    override fun onCreate() {
        super.onCreate()
        Timber.d("EngagementTrackerService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("EngagementTrackerService started")
        startTracking()
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        Timber.d("EngagementTrackerService destroyed")
    }

    private fun startTracking() {
        val notification = android.app.Notification.Builder(this, "engagement_channel")
            .setContentTitle("Monetization App")
            .setContentText("Tracking engagement...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        startForeground(1002, notification)
    }

    suspend fun recordScreenTimeEvent(
        userId: String,
        screenOnDuration: Long
    ) {
        serviceScope.launch {
            try {
                val today = getTodayTimestamp()
                val engagement = dailyEngagementDao.getEngagementForDate(userId, today)

                if (engagement != null) {
                    dailyEngagementDao.updateEngagement(
                        engagement.copy(
                            screenOnDuration = engagement.screenOnDuration + screenOnDuration
                        )
                    )
                }
                Timber.d("Screen time recorded: ${screenOnDuration}ms")
            } catch (e: Exception) {
                Timber.e(e, "Error recording screen time")
            }
        }
    }

    private fun getTodayTimestamp(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        return calendar.timeInMillis
    }
}

// ==================== Lock Screen Service ====================

@AndroidEntryPoint
class LockScreenService : Service() {

    private val binder = LockScreenBinder()

    inner class LockScreenBinder : Binder() {
        fun getService(): LockScreenService = this@LockScreenService
    }

    override fun onCreate() {
        super.onCreate()
        Timber.d("LockScreenService created")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Timber.d("LockScreenService started")
        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder {
        return binder
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("LockScreenService destroyed")
    }
}

// ==================== Data Sync Worker ====================

class DataSyncWorker(
    context: android.content.Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            Timber.d("DataSyncWorker: Syncing data with backend")
            // TODO: Implement actual data sync with API
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "DataSyncWorker failed")
            Result.retry()
        }
    }
}

// ==================== Cleanup Worker ====================

class CleanupWorker(
    context: android.content.Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        return try {
            Timber.d("CleanupWorker: Cleaning up old data")
            // Delete old transactions older than 90 days
            val ninetyDaysAgo = System.currentTimeMillis() - (90 * 24 * 60 * 60 * 1000)
            // TODO: Implement cleanup using injected DAO
            Result.success()
        } catch (e: Exception) {
            Timber.e(e, "CleanupWorker failed")
            Result.retry()
        }
    }
}
