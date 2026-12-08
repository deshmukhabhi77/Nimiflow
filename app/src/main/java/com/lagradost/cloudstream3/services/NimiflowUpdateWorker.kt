package com.lagradost.cloudstream3.services

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.lagradost.cloudstream3.BuildConfig
import com.lagradost.cloudstream3.MainActivity
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.ui.settings.GithubReleases
import com.lagradost.cloudstream3.utils.NimiflowUpdateSecurity
import com.lagradost.cloudstream4.viewmodels.NoUpdateAvailableException
import kotlinx.coroutines.CancellationException
import java.util.concurrent.TimeUnit

/** Periodic discovery only. Download and installation always use the verified foreground updater. */
class NimiflowUpdateWorker(context: Context, parameters: WorkerParameters) :
    CoroutineWorker(context, parameters) {

    companion object {
        const val OPEN_UPDATE_CHECK = "com.dhiyugata.nimiflow.OPEN_UPDATE_CHECK"
        private const val WORK_NAME = "nimiflow_official_update_check"
        private const val CHANNEL_ID = "nimiflow.official_updates"
        private const val NOTIFICATION_ID = 938712911
        private const val LAST_NOTIFIED = "nimiflow_last_notified_code"
        private const val PERMISSION_REQUEST = 9431

        private fun enabled(context: Context) =
            PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean(context.getString(R.string.auto_update_key), true)

        private fun supported() = !BuildConfig.DEBUG && BuildConfig.FLAVOR == "stable"

        fun clearNotification(context: Context) {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }

        fun configure(context: Context, showUpdates: Boolean = enabled(context)) {
            val app = context.applicationContext
            val work = WorkManager.getInstance(app)
            val prefs = PreferenceManager.getDefaultSharedPreferences(app)
            if (!supported() || !showUpdates) {
                work.cancelUniqueWork(WORK_NAME)
                clearNotification(app)
                return
            }
            if (prefs.getInt(LAST_NOTIFIED, 0) <= BuildConfig.VERSION_CODE) clearNotification(app)
            val request = PeriodicWorkRequest.Builder(NimiflowUpdateWorker::class.java, 6, TimeUnit.HOURS)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .setInitialDelay(6, TimeUnit.HOURS)
                .build()
            work.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        fun requestNotifications(activity: Activity) {
            if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) {
                val prefs = PreferenceManager.getDefaultSharedPreferences(activity)
                if (!prefs.getBoolean("nimiflow_update_permission_requested", false) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
                ) {
                    prefs.edit().putBoolean("nimiflow_update_permission_requested", true).apply()
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.POST_NOTIFICATIONS), PERMISSION_REQUEST)
                    return
                }
            }
            val intent = if (Build.VERSION.SDK_INT >= 26) {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + activity.packageName))
            }
            activity.startActivity(intent)
        }
    }

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        val context = applicationContext
        if (!supported() || !enabled(context)) return Result.success()
        val prefs = PreferenceManager.getDefaultSharedPreferences(context)
        return try {
            val release = GithubReleases.getRelease(
                GithubReleases.APK_USERNAME, GithubReleases.APK_REPOSITORY, false,
                GithubReleases.APK_PRERELEASE, GithubReleases.APK_CONTENT_TYPE
            )
            val code = NimiflowUpdateSecurity.releaseVersion(release.downloadUrl) ?: return Result.failure()
            if (!enabled(context) || code <= BuildConfig.VERSION_CODE ||
                code <= prefs.getInt(LAST_NOTIFIED, 0) ||
                release.nodeId == prefs.getString(context.getString(R.string.skip_update_key), "")
            ) return Result.success()

            val notifications = NotificationManagerCompat.from(context)
            if (!notifications.areNotificationsEnabled() ||
                (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            ) return Result.success()

            if (Build.VERSION.SDK_INT >= 26) {
                val manager = context.getSystemService(NotificationManager::class.java)
                val channel = NotificationChannel(CHANNEL_ID, context.getString(R.string.nimiflow_update_channel), NotificationManager.IMPORTANCE_DEFAULT)
                channel.description = context.getString(R.string.nimiflow_update_channel_description)
                manager.createNotificationChannel(channel)
                if (manager.getNotificationChannel(CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) return Result.success()
            }
            val intent = Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(OPEN_UPDATE_CHECK, true)
            val pending = PendingIntent.getActivity(context, NOTIFICATION_ID, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val message = context.getString(R.string.nimiflow_update_notification_body, release.displayName)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.nimiflow_update_notification)
                .setContentTitle(context.getString(R.string.nimiflow_update_available))
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            if (!enabled(context)) return Result.success()
            notifications.notify(NOTIFICATION_ID, notification)
            prefs.edit().putInt(LAST_NOTIFIED, code).apply()
            Result.success()
        } catch (_: NoUpdateAvailableException) {
            clearNotification(context)
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Offline, rate limited, or malformed response: retry, never announce "latest".
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
