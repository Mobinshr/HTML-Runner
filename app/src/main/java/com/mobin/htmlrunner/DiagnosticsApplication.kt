package com.mobin.htmlrunner

import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.Debug
import android.util.Log
import io.sentry.Sentry
import io.sentry.SentryLevel
import io.sentry.android.core.SentryAndroid

/**
 * Privacy-first diagnostics. Nothing is transmitted until a user explicitly
 * agrees, and only when a SENTRY_DSN is supplied by the release build.
 */
open class DiagnosticsApplication : Application() {
    private var consentPromptShown = false
    private var sentryStarted = false
    private var memoryWarningSent = false

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.SENTRY_DSN.isBlank()) return

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                val consent = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(KEY_CONSENT, false)
                if (consent) {
                    initializeMonitoring()
                } else if (!consentPromptShown) {
                    consentPromptShown = true
                    activity.window.decorView.post {
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            showConsentDialog(activity)
                        }
                    }
                }
            }

            override fun onActivityCreated(activity: Activity, state: Bundle?) = Unit
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    private fun showConsentDialog(activity: Activity) {
        AlertDialog.Builder(activity)
            .setTitle("گزارش خطا و بهبود عملکرد")
            .setMessage(
                "با موافقت شما، گزارش‌های فنی شامل خطاهای برنامه، نسخه اندروید، " +
                    "مدل دستگاه و هشدارهای کمبود حافظه برای عیب‌یابی ارسال می‌شود. " +
                    "هیچ فایل، متن، مکان یا محتوای شخصی ارسال نمی‌شود. " +
                    "ارسال گزارش کاملاً اختیاری است."
            )
            .setPositiveButton("موافقم") { _, _ ->
                getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putBoolean(KEY_CONSENT, true)
                    .apply()
                initializeMonitoring()
            }
            .setNegativeButton("فعلاً نه", null)
            .setCancelable(true)
            .show()
    }

    private fun initializeMonitoring() {
        if (sentryStarted || BuildConfig.SENTRY_DSN.isBlank()) return
        try {
            SentryAndroid.init(this) { options ->
                options.setDsn(BuildConfig.SENTRY_DSN)
                options.setEnvironment(BuildConfig.BUILD_TYPE)
                options.setRelease(
                    "${BuildConfig.APPLICATION_ID}@${BuildConfig.VERSION_NAME}+${BuildConfig.VERSION_CODE}"
                )
                options.setTracesSampleRate(0.10)
                options.setSendDefaultPii(false)
                options.setEnableAutoSessionTracking(true)
            }
            sentryStarted = true
            Sentry.addBreadcrumb("User opted in to Mobinshr diagnostics")
        } catch (error: Throwable) {
            Log.w(TAG, "Diagnostics initialization failed", error)
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (!sentryStarted || memoryWarningSent) return
        if (level != TRIM_MEMORY_RUNNING_LOW && level != TRIM_MEMORY_RUNNING_CRITICAL) return

        memoryWarningSent = true
        runCatching {
            val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memory = ActivityManager.MemoryInfo()
            manager.getMemoryInfo(memory)
            val processMemory = Debug.MemoryInfo()
            Debug.getMemoryInfo(processMemory)
            val message = "Android memory pressure: trimLevel=$level, " +
                "availableSystemMb=${memory.availMem / MB}, " +
                "totalSystemMb=${memory.totalMem / MB}, " +
                "processPssMb=${processMemory.totalPss / 1024}, " +
                "lowMemory=${memory.lowMemory}"
            Sentry.captureMessage(message, SentryLevel.WARNING)
        }.onFailure { Log.w(TAG, "Could not report memory pressure", it) }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        if (sentryStarted && !memoryWarningSent) {
            memoryWarningSent = true
            Sentry.captureMessage("Android reported low memory", SentryLevel.WARNING)
        }
    }

    private companion object {
        const val TAG = "MobinshrDiagnostics"
        const val PREFS = "mobinshr_diagnostics"
        const val KEY_CONSENT = "telemetry_consent"
        const val MB = 1024L * 1024L
    }
}
