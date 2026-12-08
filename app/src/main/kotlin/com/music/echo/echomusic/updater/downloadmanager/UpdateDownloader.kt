package echo.music.iad1tya.echomusic.updater.downloadmanager

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

/**
 * Single entry point for "the user said yes to an update".
 *
 * Upstream handled updates by opening `echomusic.fun` in a browser. Both Loopify callers (the
 * update dialog and the update notification) go through here instead, so the behaviour can never
 * drift apart again: the APK is downloaded by [UpdateDownloadWorker], which shows progress and,
 * once the file is on disk, opens the system installer. Android does not allow a silent install,
 * so the final "Install" tap stays with the user.
 */
internal object UpdateDownloader {
  const val WORK_NAME = "update_download"
  private const val RELEASE_BASE =
    "https://github.com/crazycapturec-a11y/lofi-zone/releases/download"

  fun apkUrl(version: String): String = "$RELEASE_BASE/$version/loopify.apk"

  fun start(context: Context, version: String) {
    val request =
      OneTimeWorkRequestBuilder<UpdateDownloadWorker>()
        .setInputData(
          workDataOf(
            "apk_url" to apkUrl(version),
            "version" to version,
            // The worker treats an empty size as "unknown" and skips the progress fraction.
            "file_size" to "",
          )
        )
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
        .addTag(WORK_NAME)
        .build()

    WorkManager.getInstance(context.applicationContext)
      .enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
  }
}
