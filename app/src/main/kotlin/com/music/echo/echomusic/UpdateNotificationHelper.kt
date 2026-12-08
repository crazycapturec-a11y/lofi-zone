package echo.music.iad1tya.echomusic

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import echo.music.iad1tya.R

object UpdateNotificationHelper {
  private const val CHANNEL_ID = "updates"
  private const val NOTIFICATION_ID = 1001

  fun showUpdateNotification(context: Context, versionName: String) {
    val nm = context.getSystemService(NotificationManager::class.java)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          context.getString(R.string.app_updates_title),
          NotificationManager.IMPORTANCE_DEFAULT,
        )
      nm.createNotificationChannel(channel)
    }

    // Tapping the notification now downloads the APK in-app. Upstream opened its
    // website from here, which is why an "update" ended in a browser.
    val apkUrl =
      "https://github.com/crazycapturec-a11y/lofi-zone/releases/download/$versionName/loopify.apk"
    val constraints =
      androidx.work.Constraints.Builder()
        .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
        .build()
    val request =
      androidx.work.OneTimeWorkRequestBuilder<
          echo.music.iad1tya.echomusic.updater.downloadmanager.UpdateDownloadWorker
        >()
        .setInputData(
          androidx.work.workDataOf(
            "apk_url" to apkUrl,
            "version" to versionName,
            "file_size" to "",
          )
        )
        .setConstraints(constraints)
        .addTag("update_download")
        .build()

    val intent =
      Intent(context, echo.music.iad1tya.MainActivity::class.java).apply {
        action = Intent.ACTION_VIEW
        putExtra("start_update_download", true)
      }

    val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    val pending = PendingIntent.getActivity(context, NOTIFICATION_ID, intent, flags)

    // The tap is the consent, so start the download immediately rather than waiting for
    // another confirmation. The worker posts its own progress and completion notices.
    runCatching {
      androidx.work.WorkManager.getInstance(context)
        .enqueueUniqueWork(
          "update_download",
          androidx.work.ExistingWorkPolicy.REPLACE,
          request,
        )
    }

    val notif =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_nobg)
        .setContentTitle(context.getString(R.string.update_available_title))
        .setContentText(versionName)
        .setContentIntent(pending)
        .setAutoCancel(true)
        .build()

    if (
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
    ) {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notif)
    }
  }
}
