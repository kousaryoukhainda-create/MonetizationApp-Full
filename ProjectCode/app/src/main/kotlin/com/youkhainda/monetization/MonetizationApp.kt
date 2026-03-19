package com.youkhainda.monetization

import android.app.Application
import android.util.Log
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class MonetizationApp : Application() {

    override fun onCreate() {
        super.onCreate()
        initializeLogging()
        initializeGoogleAds()
        initializeAppLovin()
    }

    private fun initializeLogging() {
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(ReleaseTree())
        }
    }

    private fun initializeGoogleAds() {
        try {
            MobileAds.initialize(this) { initStatus ->
                Timber.d("Google Mobile Ads initialized: ${initStatus.adapterStatusMap}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize Google Mobile Ads")
        }
    }

    private fun initializeAppLovin() {
        try {
            // AppLovin initialization through AppLovinSdk
            com.applovin.sdk.AppLovinSdk.initializeSdk(this) {
                Timber.d("AppLovin SDK initialized successfully")
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to initialize AppLovin SDK")
        }
    }

    /**
     * Custom Timber Tree for production logging (without verbose output)
     */
    private inner class ReleaseTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            if (priority == Log.VERBOSE || priority == Log.DEBUG) {
                return
            }
            // Send to remote logging service if needed
            // FirebaseCrashlytics.getInstance().recordException(t)
        }
    }
}
