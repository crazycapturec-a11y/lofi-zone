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
  const val EXTRA_START_UPDATE_DOWNLOAD = "start_update_download"
  const val EXTRA_UPDATE_VERSION = "update_version"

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

    // Tapping the notification opens the app and starts the in-app download. Nothing is
    // downloaded until the user actually taps; silently fetching 200 MB from a notice they
    // have not acted on would be hostile, and Play policy treats it as such.
    val intent =
      Intent(context, echo.music.iad1tya.MainActivity::class.java).apply {
        action = Intent.ACTION_VIEW
        putExtra(EXTRA_START_UPDATE_DOWNLOAD, true)
        // The router in MainActivity consumes this and starts UpdateDownloadWorker.
        putExtra(EXTRA_UPDATE_VERSION, versionName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }

    val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    val pending = PendingIntent.getActivity(context, NOTIFICATION_ID, intent, flags)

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
