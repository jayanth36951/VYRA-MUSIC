package vyra.music.nikk21.echomusic.updater

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.Locale

sealed interface ApkVerificationResult {
  data class Valid(
    val apkFile: File,
    val versionCode: Long,
    val versionName: String,
    val sha256: String,
  ) : ApkVerificationResult

  data class ChecksumMismatch(val expected: String, val actual: String) : ApkVerificationResult

  data class PackageMismatch(val expected: String, val actual: String) : ApkVerificationResult

  data class VersionNotNewer(val installedCode: Long, val apkCode: Long) : ApkVerificationResult

  data object SignatureMismatch : ApkVerificationResult

  data class CorruptApk(val reason: String) : ApkVerificationResult
}

object VyraApkSecurity {
  fun sha256OfFile(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    FileInputStream(file).use { input ->
      val buffer = ByteArray(16 * 1024)
      var read: Int
      while (input.read(buffer).also { read = it } != -1) {
        digest.update(buffer, 0, read)
      }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
  }

  fun sha256OfBytes(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

  fun constantTimeEqualsHex(a: String, b: String): Boolean {
    val normA = a.trim().lowercase(Locale.ROOT)
    val normB = b.trim().lowercase(Locale.ROOT)
    if (normA.length != normB.length || normA.isEmpty()) return false
    var diff = 0
    for (i in normA.indices) {
      diff = diff or (normA[i].code xor normB[i].code)
    }
    return diff == 0
  }

  @Suppress("DEPRECATION")
  fun packageVersionCode(info: PackageInfo): Long =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode
    else info.versionCode.toLong()

  @Suppress("DEPRECATION")
  fun getSigningCertDigests(info: PackageInfo): Set<String> {
    val rawSignatures =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val signingInfo = info.signingInfo ?: return emptySet()
        if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
        else signingInfo.signingCertificateHistory
      } else {
        info.signatures
      } ?: return emptySet()
    return rawSignatures.map { sha256OfBytes(it.toByteArray()) }.toSet()
  }

  /**
   * Pure check helper usable in unit tests without Android archive parsing.
   */
  fun validateMetadata(
    expectedSha256: String?,
    actualSha256: String,
    expectedPackageName: String,
    actualPackageName: String,
    installedVersionCode: Long,
    actualVersionCode: Long,
    installedCertDigests: Set<String>,
    actualCertDigests: Set<String>,
    apkFile: File,
    versionName: String,
  ): ApkVerificationResult {
    if (!expectedSha256.isNullOrBlank() && !constantTimeEqualsHex(expectedSha256, actualSha256)) {
      return ApkVerificationResult.ChecksumMismatch(expectedSha256.lowercase(Locale.ROOT), actualSha256)
    }
    if (actualPackageName != expectedPackageName) {
      return ApkVerificationResult.PackageMismatch(expectedPackageName, actualPackageName)
    }
    if (actualVersionCode <= installedVersionCode) {
      return ApkVerificationResult.VersionNotNewer(installedVersionCode, actualVersionCode)
    }
    if (
      installedCertDigests.isEmpty() ||
        actualCertDigests.isEmpty() ||
        installedCertDigests.intersect(actualCertDigests).isEmpty()
    ) {
      return ApkVerificationResult.SignatureMismatch
    }
    return ApkVerificationResult.Valid(
      apkFile = apkFile,
      versionCode = actualVersionCode,
      versionName = versionName,
      sha256 = actualSha256,
    )
  }

  @Suppress("DEPRECATION")
  fun verifyApkMetadataAndSignature(
    context: Context,
    apkFile: File,
    expectedSha256: String? = null,
    installedPackageName: String = context.packageName,
  ): ApkVerificationResult {
    if (!apkFile.exists() || apkFile.length() <= 0L) {
      return ApkVerificationResult.CorruptApk("Downloaded APK file is missing or empty.")
    }

    val actualSha256 =
      runCatching { sha256OfFile(apkFile) }.getOrElse {
        return ApkVerificationResult.CorruptApk("Could not compute SHA-256 digest: ${it.message}")
      }

    if (!expectedSha256.isNullOrBlank() && !constantTimeEqualsHex(expectedSha256, actualSha256)) {
      return ApkVerificationResult.ChecksumMismatch(expectedSha256.lowercase(Locale.ROOT), actualSha256)
    }

    val pm = context.packageManager
    val flags =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        PackageManager.GET_SIGNING_CERTIFICATES
      } else {
        PackageManager.GET_SIGNATURES
      }

    val installedInfo =
      runCatching { pm.getPackageInfo(installedPackageName, flags) }.getOrElse {
        return ApkVerificationResult.CorruptApk("Unable to inspect installed app signature.")
      }
    val archiveInfo =
      pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
        ?: return ApkVerificationResult.CorruptApk("The downloaded file is not a valid Android APK.")

    return validateMetadata(
      expectedSha256 = expectedSha256,
      actualSha256 = actualSha256,
      expectedPackageName = installedPackageName,
      actualPackageName = archiveInfo.packageName ?: "",
      installedVersionCode = packageVersionCode(installedInfo),
      actualVersionCode = packageVersionCode(archiveInfo),
      installedCertDigests = getSigningCertDigests(installedInfo),
      actualCertDigests = getSigningCertDigests(archiveInfo),
      apkFile = apkFile,
      versionName = archiveInfo.versionName ?: "",
    )
  }

  fun canInstallPackages(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      try {
        context.packageManager.canRequestPackageInstalls()
      } catch (_: SecurityException) {
        false
      }
    } else {
      true
    }

  fun createUnknownSourcesSettingsIntent(context: Context): Intent =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
        data = Uri.parse("package:${context.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    } else {
      Intent(Settings.ACTION_SECURITY_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    }

  fun createInstallIntent(context: Context, apkFile: File): Intent {
    val contentUri =
      FileProvider.getUriForFile(
        context,
        "${context.packageName}.FileProvider",
        apkFile,
      )
    return Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(contentUri, "application/vnd.android.package-archive")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
      putExtra(Intent.EXTRA_RETURN_RESULT, true)
    }
  }
}
