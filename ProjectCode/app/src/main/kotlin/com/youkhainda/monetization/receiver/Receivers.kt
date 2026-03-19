package com.youkhainda.monetization.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.youkhainda.monetization.service.AdTrackingService
import com.youkhainda.monetization.service.EngagementTrackerService
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

// ==================== Boot Complete Receiver ====================

@AndroidEntryPoint
class BootCompleteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return

        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED, "android.intent.action.QUICKBOOT_POWERON" -> {
                Timber.d("Device boot detected, starting services")
                startServices(context)
            }
        }
    }

    private fun startServices(context: Context) {
        try {
            // Start ad tracking service
            val adTrackingIntent = Intent(context, AdTrackingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(adTrackingIntent)
            } else {
                context.startService(adTrackingIntent)
            }

            // Start engagement tracker service
            val engagementIntent = Intent(context, EngagementTrackerService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(engagementIntent)
            } else {
                context.startService(engagementIntent)
            }

            Timber.d("Services started successfully")
        } catch (e: Exception) {
            Timber.e(e, "Error starting services")
        }
    }
}

// ==================== Screen State Receiver ====================

@AndroidEntryPoint
class ScreenStateReceiver : BroadcastReceiver() {

    private var screenOnTime: Long = 0

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return

        when (intent?.action) {
            Intent.ACTION_SCREEN_ON -> {
                onScreenOn(context)
            }
            Intent.ACTION_SCREEN_OFF -> {
                onScreenOff(context)
            }
            Intent.ACTION_USER_PRESENT -> {
                onUserPresent(context)
            }
        }
    }

    private fun onScreenOn(context: Context) {
        screenOnTime = System.currentTimeMillis()
        Timber.d("Screen turned ON at $screenOnTime")

        // TODO: Notify ad service about screen on
        // Could trigger ad serving or passive video feed
    }

    private fun onScreenOff(context: Context) {
        val screenOffTime = System.currentTimeMillis()
        val screenOnDuration = screenOffTime - screenOnTime

        Timber.d("Screen turned OFF. Duration: ${screenOnDuration}ms")

        // TODO: Record screen on duration
        // Send to engagement tracker
        val engagementIntent = Intent(context, EngagementTrackerService::class.java)
        engagementIntent.putExtra("screen_duration", screenOnDuration)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(engagementIntent)
            } else {
                context.startService(engagementIntent)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error starting engagement tracker")
        }
    }

    private fun onUserPresent(context: Context) {
        Timber.d("User is now unlocked the device")
        // Could trigger lock screen ad
    }
}

// ==================== Package Install Receiver ====================

class PackageInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return

        when (intent?.action) {
            Intent.ACTION_PACKAGE_ADDED -> {
                val packageName = intent.data?.schemeSpecificPart ?: return
                onPackageInstalled(context, packageName)
            }
            Intent.ACTION_PACKAGE_REMOVED -> {
                val packageName = intent.data?.schemeSpecificPart ?: return
                onPackageRemoved(context, packageName)
            }
        }
    }

    private fun onPackageInstalled(context: Context, packageName: String) {
        Timber.d("Package installed: $packageName")
        // TODO: Record app installation for task completion
    }

    private fun onPackageRemoved(context: Context, packageName: String) {
        Timber.d("Package removed: $packageName")
        // Could track uninstalls
    }
}

// ==================== Network Receiver ====================

class NetworkStateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null) return

        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
                as android.net.ConnectivityManager

        val activeNetwork = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            connectivityManager.activeNetwork
        } else {
            null
        }

        val isConnected = activeNetwork != null
        Timber.d("Network state changed - Connected: $isConnected")

        // Resume/pause data sync based on connection
        if (isConnected) {
            Timber.d("Network available - resuming sync")
            // Resume background syncing
        } else {
            Timber.d("Network unavailable - pausing sync")
            // Pause background syncing
        }
    }
}

// ==================== Connectivity Helper ====================

object ConnectivityHelper {
    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
                    as android.net.ConnectivityManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val activeNetwork = connectivityManager.activeNetwork
                val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
                networkCapabilities != null &&
                        (networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) ||
                                networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR) ||
                                networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET))
            } else {
                @Suppress("DEPRECATION")
                val networkInfo = connectivityManager.activeNetworkInfo
                networkInfo != null && networkInfo.isConnectedOrConnecting
            }
        } catch (e: Exception) {
            Timber.e(e, "Error checking network availability")
            false
        }
    }

    fun isWifiAvailable(context: Context): Boolean {
        return try {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE)
                    as android.net.ConnectivityManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val activeNetwork = connectivityManager.activeNetwork
                val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
                networkCapabilities != null &&
                        networkCapabilities.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)
            } else {
                @Suppress("DEPRECATION")
                val networkInfo = connectivityManager.activeNetworkInfo
                networkInfo != null && networkInfo.type == android.net.ConnectivityManager.TYPE_WIFI
            }
        } catch (e: Exception) {
            Timber.e(e, "Error checking WiFi availability")
            false
        }
    }
}
