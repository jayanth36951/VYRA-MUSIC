package vyra.music.nikk21.echomusic.updater.downloadmanager

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.ForegroundInfo
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.vyra.music.R
import vyra.music.nikk21.echomusic.updater.ApkVerificationResult
import vyra.music.nikk21.echomusic.updater.VyraApkSecurity
import vyra.music.nikk21.echomusic.updater.VyraReleaseInfo
import vyra.music.nikk21.echomusic.updater.VyraUpdateConfig
import vyra.music.nikk21.echomusic.updater.getDownloadedApksDir
import vyra.music.nikk21.echomusic.updater.getPendingUpdateApkFile
import vyra.music.nikk21.echomusic.updater.getReadyUpdateApkFile
import vyra.music.nikk21.echomusic.updater.openTrustedHttpsConnection
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun enqueueVyraUpdateDownload(
  context: Context,
  release: VyraReleaseInfo,
  wifiOnly: Boolean,
) {
  val asset = release.apkAsset ?: return
  val constraints =
    Constraints.Builder()
      .setRequiredNetworkType(if (wifiOnly) NetworkType.UNMETERED else NetworkType.CONNECTED)
      .build()

  val data =
    workDataOf(
      "apk_url" to asset.downloadUrl,
      "version" to release.versionName,
      "version_code" to (release.versionCode ?: -1L),
      "file_size" to release.formattedSize,
      "expected_sha256" to (release.sha256Checksum ?: ""),
    )

  val request =
    OneTimeWorkRequestBuilder<UpdateDownloadWorker>()
      .setConstraints(constraints)
      .setInputData(data)
      .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
      .build()

  WorkManager.getInstance(context)
    .enqueueUniqueWork(
      VyraUpdateConfig.UNIQUE_DOWNLOAD_WORK_NAME,
      ExistingWorkPolicy.REPLACE,
      request,
    )
}

fun cancelVyraUpdateDownload(context: Context) {
  WorkManager.getInstance(context).cancelUniqueWork(VyraUpdateConfig.UNIQUE_DOWNLOAD_WORK_NAME)
  val pending = getPendingUpdateApkFile(context)
  if (pending.exists()) pending.delete()
  runCatching {
    DownloadNotificationManager.initialize(context)
    DownloadNotificationManager.cancelNotification()
  }
}

class UpdateDownloadWorker(private val context: Context, workerParams: WorkerParameters) :
  CoroutineWorker(context, workerParams) {

  override suspend fun doWork(): Result =
    withContext(Dispatchers.IO) {
      val apkUrl = inputData.getString("apk_url") ?: return@withContext Result.failure()
      val version = inputData.getString("version") ?: "update"
      val fileSize = inputData.getString("file_size") ?: ""
      val expectedSha256 =
        inputData.getString("expected_sha256")?.takeIf { it.isNotBlank() }

      DownloadNotificationManager.initialize(context)

      if (!VyraUpdateConfig.isTrustedUpdateUrl(apkUrl)) {
        val msg = "Blocked untrusted download URL."
        DownloadNotificationManager.showDownloadFailed(version, msg)
        return@withContext Result.failure(workDataOf("error" to msg))
      }

      try {
        val startingNotification =
          DownloadNotificationManager.getDownloadStartingNotification(version, fileSize)
        val foregroundInfo =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
              DownloadNotificationManager.NOTIFICATION_ID,
              startingNotification,
              ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
          } else {
            ForegroundInfo(DownloadNotificationManager.NOTIFICATION_ID, startingNotification)
          }
        setForeground(foregroundInfo)
      } catch (_: Exception) {
      }

      val downloadDir = getDownloadedApksDir(context)
      if (!downloadDir.exists()) downloadDir.mkdirs()
      val pendingFile = getPendingUpdateApkFile(context)
      val readyFile = getReadyUpdateApkFile(context)
      if (pendingFile.exists()) pendingFile.delete()

      var connection: java.net.HttpURLConnection? = null
      try {
        connection = openTrustedHttpsConnection(apkUrl)
        val responseCode = connection.responseCode
        if (responseCode != java.net.HttpURLConnection.HTTP_OK) {
          val msg = context.getString(R.string.server_error, responseCode.toString())
          DownloadNotificationManager.showDownloadFailed(version, msg)
          return@withContext if (responseCode >= 500) Result.retry()
          else Result.failure(workDataOf("error" to msg))
        }

        val totalBytes = connection.contentLengthLong
        if (totalBytes > 0L) {
          val requiredBytes = totalBytes + 32L * 1024L * 1024L
          if (downloadDir.usableSpace in 1L until requiredBytes) {
            val msg = "Not enough storage space to download this update. Free some space and retry."
            DownloadNotificationManager.showDownloadFailed(version, msg)
            return@withContext Result.failure(workDataOf("error" to msg))
          }
        }
        var bytesRead: Int
        var totalBytesRead = 0L
        var lastPercent = -1
        var lastNotifyMs = 0L

        connection.inputStream.use { input ->
          FileOutputStream(pendingFile).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (input.read(buffer).also { bytesRead = it } != -1) {
              if (isStopped) {
                pendingFile.delete()
                return@withContext Result.failure(workDataOf("error" to "Download cancelled"))
              }
              output.write(buffer, 0, bytesRead)
              totalBytesRead += bytesRead

              val now = System.currentTimeMillis()
              if (totalBytes > 0L) {
                val pct = ((totalBytesRead * 100L) / totalBytes).toInt().coerceIn(0, 100)
                if (pct > lastPercent && (now - lastNotifyMs >= 350L || pct == 100)) {
                  lastPercent = pct
                  lastNotifyMs = now
                  setProgress(
                    workDataOf(
                      "progress" to (pct / 100f),
                      "downloaded_bytes" to totalBytesRead,
                      "total_bytes" to totalBytes,
                    ),
                  )
                  val nm =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                  nm.notify(
                    DownloadNotificationManager.NOTIFICATION_ID,
                    DownloadNotificationManager.getDownloadProgressNotification(pct, version),
                  )
                }
              } else if (now - lastNotifyMs >= 750L) {
                lastNotifyMs = now
                setProgress(
                  workDataOf(
                    "progress" to -1f,
                    "downloaded_bytes" to totalBytesRead,
                    "total_bytes" to -1L,
                  ),
                )
              }
            }
            output.flush()
          }
        }

        // Verify SHA-256 checksum, package name, higher versionCode, and matching signing cert
        val verification =
          VyraApkSecurity.verifyApkMetadataAndSignature(
            context = context,
            apkFile = pendingFile,
            expectedSha256 = expectedSha256,
          )

        when (verification) {
          is ApkVerificationResult.Valid -> {
            if (readyFile.exists()) readyFile.delete()
            if (!pendingFile.renameTo(readyFile)) {
              pendingFile.copyTo(readyFile, overwrite = true)
              pendingFile.delete()
            }
            DownloadNotificationManager.showDownloadComplete(version, readyFile.absolutePath)
            Result.success(
              workDataOf(
                "file_path" to readyFile.absolutePath,
                "version_code" to verification.versionCode,
                "version_name" to verification.versionName,
                "sha256" to verification.sha256,
              ),
            )
          }
          is ApkVerificationResult.ChecksumMismatch -> {
            pendingFile.delete()
            val msg = "Integrity check failed (SHA-256 mismatch)."
            DownloadNotificationManager.showDownloadFailed(version, msg)
            Result.failure(workDataOf("error" to msg))
          }
          is ApkVerificationResult.PackageMismatch -> {
            pendingFile.delete()
            val msg =
              "Incompatible APK package (${verification.actual} != ${verification.expected})."
            DownloadNotificationManager.showDownloadFailed(version, msg)
            Result.failure(workDataOf("error" to msg))
          }
          is ApkVerificationResult.VersionNotNewer -> {
            pendingFile.delete()
            val msg =
              "Downloaded APK versionCode (${verification.apkCode}) is not newer than installed (${verification.installedCode})."
            DownloadNotificationManager.showDownloadFailed(version, msg)
            Result.failure(workDataOf("error" to msg))
          }
          is ApkVerificationResult.SignatureMismatch -> {
            pendingFile.delete()
            val msg = "Security check failed: APK signing certificate does not match VYRA Music."
            DownloadNotificationManager.showDownloadFailed(version, msg)
            Result.failure(workDataOf("error" to msg))
          }
          is ApkVerificationResult.CorruptApk -> {
            pendingFile.delete()
            DownloadNotificationManager.showDownloadFailed(version, verification.reason)
            Result.failure(workDataOf("error" to verification.reason))
          }
        }
      } catch (e: kotlinx.coroutines.CancellationException) {
        if (pendingFile.exists()) pendingFile.delete()
        throw e
      } catch (e: SecurityException) {
        if (pendingFile.exists()) pendingFile.delete()
        val msg = e.message ?: "Blocked untrusted download source."
        DownloadNotificationManager.showDownloadFailed(version, msg)
        Result.failure(workDataOf("error" to msg))
      } catch (e: IOException) {
        if (pendingFile.exists()) pendingFile.delete()
        val rawMsg = e.message.orEmpty()
        val msg =
          if (rawMsg.contains("ENOSPC", ignoreCase = true) || rawMsg.contains("No space left", ignoreCase = true)) {
            "Not enough storage space to finish downloading the update."
          } else {
            rawMsg.ifBlank { context.getString(R.string.download_failed) }
          }
        DownloadNotificationManager.showDownloadFailed(version, msg)
        Result.failure(workDataOf("error" to msg))
      } catch (e: Exception) {
        if (pendingFile.exists()) pendingFile.delete()
        val msg = e.message ?: context.getString(R.string.download_failed)
        DownloadNotificationManager.showDownloadFailed(version, msg)
        Result.failure(workDataOf("error" to msg))
      } finally {
        connection?.disconnect()
      }
    }
}
