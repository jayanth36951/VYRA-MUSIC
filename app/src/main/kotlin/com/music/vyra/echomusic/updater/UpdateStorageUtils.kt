package vyra.music.nikk21.echomusic.updater

import android.content.Context
import java.io.File

/**
 * Application-internal update storage directory (`filesDir/vyra_updates`),
 * exposed securely through FileProvider so other apps cannot tamper with APKs.
 */
fun getDownloadedApksDir(context: Context): File =
  File(context.filesDir, "vyra_updates").apply { if (!exists()) mkdirs() }

fun getReadyUpdateApkFile(context: Context): File =
  File(getDownloadedApksDir(context), "vyra_update_ready.apk")

fun getPendingUpdateApkFile(context: Context): File =
  File(getDownloadedApksDir(context), "vyra_update_pending.apk.part")

fun getDownloadedApkCount(context: Context): Int {
  val dir = getDownloadedApksDir(context)
  if (!dir.exists() || !dir.isDirectory) return 0
  return dir
    .listFiles { file -> file.isFile && file.name.endsWith(".apk", ignoreCase = true) }
    ?.size ?: 0
}

fun clearDownloadedApks(context: Context): Boolean {
  val dir = getDownloadedApksDir(context)
  if (!dir.exists() || !dir.isDirectory) return true
  var allDeleted = true
  dir.listFiles()?.forEach { file ->
    if (file.isFile && !file.delete()) {
      allDeleted = false
    }
  }
  return allDeleted
}

fun autoClearOldApks(context: Context, installedVersionCode: Long? = null) {
  val dir = getDownloadedApksDir(context)
  if (!dir.exists() || !dir.isDirectory) return
  val oneDayAgo = System.currentTimeMillis() - (24L * 60L * 60L * 1000L)
  dir.listFiles()?.forEach { file ->
    if (!file.isFile) return@forEach
    val isStalePart = file.name.endsWith(".part", ignoreCase = true) && file.lastModified() < oneDayAgo
    val isOldApk =
      file.name.endsWith(".apk", ignoreCase = true) &&
        (file.lastModified() < (oneDayAgo * 7L) ||
          (installedVersionCode != null &&
            VyraApkSecurity.verifyApkMetadataAndSignature(context, file) is ApkVerificationResult.VersionNotNewer))
    if (isStalePart || isOldApk) {
      file.delete()
    }
  }
}
