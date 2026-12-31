package vyra.music.nikk21.echomusic.updater

import android.os.Build
import com.vyra.music.BuildConfig
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object VyraUpdateConfig {
  val owner: String = BuildConfig.GITHUB_OWNER
  val repository: String = BuildConfig.GITHUB_REPOSITORY
  val latestReleaseApiUrl: String = BuildConfig.GITHUB_RELEASES_API
  val releasesListApiUrl: String =
    "https://api.github.com/repos/$owner/$repository/releases?per_page=15"
  val repoHtmlUrl: String = "https://github.com/$owner/$repository"
  val releasesHtmlUrl: String = "https://github.com/$owner/$repository/releases"

  const val CHECK_INTERVAL_MS: Long = 6L * 60L * 60L * 1000L // 6 hours
  const val UNIQUE_DOWNLOAD_WORK_NAME = "vyra_update_download"
  const val EXTRA_OPEN_UPDATE_CENTER = "vyra.music.nikk21.EXTRA_OPEN_UPDATE_CENTER"
  const val EXTRA_OPEN_RELEASE_NOTES = "vyra.music.nikk21.EXTRA_OPEN_RELEASE_NOTES"

  private val TRUSTED_HOSTS =
    setOf(
      "github.com",
      "api.github.com",
      "objects.githubusercontent.com",
      "release-assets.githubusercontent.com",
    )

  fun isTrustedUpdateUrl(rawUrl: String): Boolean {
    if (rawUrl.isBlank()) return false
    return runCatching {
      val uri = URI(rawUrl.trim())
      val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
      val host = uri.host?.lowercase(Locale.ROOT) ?: return false
      if (scheme != "https") return false
      if (!uri.rawUserInfo.isNullOrEmpty()) return false
      host in TRUSTED_HOSTS
    }.getOrDefault(false)
  }
}

data class VyraReleaseAsset(
  val name: String,
  val downloadUrl: String,
  val sizeBytes: Long,
)

data class VyraCategorizedNotes(
  val features: List<String> = emptyList(),
  val improvements: List<String> = emptyList(),
  val bugFixes: List<String> = emptyList(),
  val performance: List<String> = emptyList(),
  val otherChanges: List<String> = emptyList(),
) {
  val isEmpty: Boolean
    get() =
      features.isEmpty() &&
        improvements.isEmpty() &&
        bugFixes.isEmpty() &&
        performance.isEmpty() &&
        otherChanges.isEmpty()

  fun toSections(): List<Pair<String, List<String>>> =
    buildList {
      if (features.isNotEmpty()) add("New Features" to features)
      if (improvements.isNotEmpty()) add("Improvements" to improvements)
      if (bugFixes.isNotEmpty()) add("Bug Fixes" to bugFixes)
      if (performance.isNotEmpty()) add("Performance" to performance)
      if (otherChanges.isNotEmpty()) add("Other Changes" to otherChanges)
    }
}

data class VyraReleaseInfo(
  val tagName: String,
  val versionName: String,
  val versionCode: Long?,
  val title: String,
  val rawBody: String,
  val notes: VyraCategorizedNotes,
  val publishedAtIso: String,
  val formattedDate: String,
  val isPrerelease: Boolean,
  val apkAsset: VyraReleaseAsset?,
  val sha256Checksum: String?,
  val minSdk: Int?,
  val htmlUrl: String = VyraUpdateConfig.releasesHtmlUrl,
) {
  val formattedSize: String
    get() = formatBytes(apkAsset?.sizeBytes ?: 0L)

  fun toJson(): String {
    val obj = JSONObject()
    obj.put("tagName", tagName)
    obj.put("versionName", versionName)
    if (versionCode != null) obj.put("versionCode", versionCode)
    obj.put("title", title)
    obj.put("rawBody", rawBody)
    obj.put("publishedAtIso", publishedAtIso)
    obj.put("formattedDate", formattedDate)
    obj.put("isPrerelease", isPrerelease)
    if (sha256Checksum != null) obj.put("sha256Checksum", sha256Checksum)
    if (minSdk != null) obj.put("minSdk", minSdk)
    obj.put("htmlUrl", htmlUrl)
    apkAsset?.let { asset ->
      obj.put(
        "apkAsset",
        JSONObject()
          .put("name", asset.name)
          .put("downloadUrl", asset.downloadUrl)
          .put("sizeBytes", asset.sizeBytes),
      )
    }
    return obj.toString()
  }

  companion object {
    fun fromJson(json: String): VyraReleaseInfo? {
      if (json.isBlank()) return null
      return runCatching {
        val obj = JSONObject(json)
        val rawBody = obj.optString("rawBody", "")
        val assetObj = obj.optJSONObject("apkAsset")
        val asset =
          assetObj?.let {
            val url = it.optString("downloadUrl", "")
            if (VyraUpdateConfig.isTrustedUpdateUrl(url)) {
              VyraReleaseAsset(
                name = it.optString("name", "vyra-music.apk"),
                downloadUrl = url,
                sizeBytes = it.optLong("sizeBytes", 0L),
              )
            } else null
          }
        VyraReleaseInfo(
          tagName = obj.getString("tagName"),
          versionName = obj.getString("versionName"),
          versionCode = if (obj.has("versionCode")) obj.getLong("versionCode") else null,
          title = obj.optString("title", obj.getString("tagName")),
          rawBody = rawBody,
          notes = organizeReleaseNotes(rawBody),
          publishedAtIso = obj.optString("publishedAtIso", ""),
          formattedDate = obj.optString("formattedDate", ""),
          isPrerelease = obj.optBoolean("isPrerelease", false),
          apkAsset = asset,
          sha256Checksum = obj.optString("sha256Checksum").takeIf { it.isNotBlank() },
          minSdk = if (obj.has("minSdk")) obj.getInt("minSdk") else null,
          htmlUrl = obj.optString("htmlUrl", VyraUpdateConfig.releasesHtmlUrl),
        )
      }.getOrNull()
    }
  }
}

sealed interface VyraUpdateCheckResult {
  data class UpToDate(
    val installedVersionName: String,
    val installedVersionCode: Long,
    val latestRelease: VyraReleaseInfo? = null,
  ) : VyraUpdateCheckResult

  data class UpdateAvailable(val release: VyraReleaseInfo) : VyraUpdateCheckResult

  data class RateLimited(val message: String) : VyraUpdateCheckResult

  data class MissingCompatibleAsset(val release: VyraReleaseInfo, val reason: String) :
    VyraUpdateCheckResult

  data class Error(val message: String) : VyraUpdateCheckResult
}

fun isCheckDue(
  lastCheckMs: Long,
  nowMs: Long = System.currentTimeMillis(),
  intervalMs: Long = VyraUpdateConfig.CHECK_INTERVAL_MS,
): Boolean {
  if (lastCheckMs <= 0L) return true
  if (nowMs < lastCheckMs) return true
  return (nowMs - lastCheckMs) >= intervalMs
}

fun formatBytes(bytes: Long): String {
  if (bytes <= 0L) return "Unknown size"
  val kb = bytes / 1024.0
  val mb = kb / 1024.0
  return if (mb >= 1.0) String.format(Locale.US, "%.1f MB", mb)
  else String.format(Locale.US, "%.0f KB", kb)
}

fun formatGitHubReleaseDate(isoDate: String): String {
  if (isoDate.isBlank()) return ""
  return runCatching {
    val instant = Instant.parse(isoDate)
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
      .withZone(ZoneId.systemDefault())
      .format(instant)
  }.getOrElse { isoDate.take(10) }
}

private val VERSION_CODE_BODY_REGEX =
  Regex(
    """(?:version[\s_-]*code|build[\s_-]*code|build[\s_-]*number)\s*[:=]\s*(\d+)""",
    RegexOption.IGNORE_CASE,
  )
private val VERSION_CODE_TAG_REGEX =
  Regex("""(?:\+|[-_]build\.?|[-_]b)(\d+)$""", RegexOption.IGNORE_CASE)
private val MIN_SDK_REGEX =
  Regex("""min[\s_-]*sdk\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE)
private val SHA256_HEX_REGEX = Regex("""\b([a-fA-F0-9]{64})\b""")
private val SHA256_LABELED_REGEX =
  Regex("""sha-?256\s*[:=]\s*`?([a-fA-F0-9]{64})`?""", RegexOption.IGNORE_CASE)
private val HTML_TAG_REGEX = Regex("""<[^>]+>""")
private val MARKDOWN_IMAGE_REGEX = Regex("""!\[[^\]]*]\([^)]*\)""")
private val MARKDOWN_LINK_REGEX = Regex("""\[([^\]]+)]\([^)]*\)""")

fun extractVersionCode(tagName: String, body: String, metadataJson: JSONObject? = null): Long? {
  metadataJson?.let { meta ->
    if (meta.has("versionCode")) return meta.optLong("versionCode").takeIf { it > 0L }
    if (meta.has("version_code")) return meta.optLong("version_code").takeIf { it > 0L }
  }
  VERSION_CODE_BODY_REGEX.find(body)?.groupValues?.getOrNull(1)?.toLongOrNull()?.let {
    if (it > 0L) return it
  }
  VERSION_CODE_TAG_REGEX.find(tagName.trim())?.groupValues?.getOrNull(1)?.toLongOrNull()?.let {
    if (it > 0L) return it
  }
  return null
}

fun extractMinSdk(body: String, metadataJson: JSONObject? = null): Int? {
  metadataJson?.let { meta ->
    if (meta.has("minSdk")) return meta.optInt("minSdk").takeIf { it > 0 }
    if (meta.has("min_sdk")) return meta.optInt("min_sdk").takeIf { it > 0 }
  }
  return MIN_SDK_REGEX.find(body)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 }
}

fun extractSha256Checksum(
  body: String,
  assetName: String? = null,
  checksumAssetText: String? = null,
): String? {
  if (!checksumAssetText.isNullOrBlank()) {
    val lines = checksumAssetText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (!assetName.isNullOrBlank()) {
      lines.firstOrNull { it.contains(assetName, ignoreCase = true) }?.let { line ->
        SHA256_HEX_REGEX.find(line)?.groupValues?.getOrNull(1)?.let {
          return it.lowercase(Locale.ROOT)
        }
      }
    }
    lines.firstOrNull()?.let { firstLine ->
      SHA256_HEX_REGEX.find(firstLine)?.groupValues?.getOrNull(1)?.let {
        return it.lowercase(Locale.ROOT)
      }
    }
  }
  SHA256_LABELED_REGEX.find(body)?.groupValues?.getOrNull(1)?.let {
    return it.lowercase(Locale.ROOT)
  }
  return null
}

fun cleanVersionName(tagName: String): String =
  tagName
    .trim()
    .removePrefix("vyra-")
    .removePrefix("VYRA-")
    .removePrefix("v")
    .removePrefix("V")
    .removePrefix("b")
    .substringBefore("+")
    .trim()

fun compareSemver(a: String, b: String): Int {
  val cleanA = cleanVersionName(a).substringBefore("-")
  val cleanB = cleanVersionName(b).substringBefore("-")
  val partsA = cleanA.split(".").map { it.toIntOrNull() ?: 0 }
  val partsB = cleanB.split(".").map { it.toIntOrNull() ?: 0 }
  val maxLen = maxOf(partsA.size, partsB.size)
  for (i in 0 until maxLen) {
    val va = partsA.getOrElse(i) { 0 }
    val vb = partsB.getOrElse(i) { 0 }
    if (va != vb) return va.compareTo(vb)
  }
  return 0
}

/**
 * Selects the safest compatible release APK asset matching the device ABI.
 * Rejects debug APKs, unsigned APKs, and untrusted non-HTTPS download URLs.
 */
fun selectBestApkAsset(
  assets: List<VyraReleaseAsset>,
  supportedAbis: Array<String> = Build.SUPPORTED_ABIS,
): VyraReleaseAsset? {
  val candidates =
    assets.filter { asset ->
      val lower = asset.name.lowercase(Locale.ROOT)
      lower.endsWith(".apk") &&
        !lower.contains("debug") &&
        !lower.contains("unsigned") &&
        !lower.contains("foss") &&
        VyraUpdateConfig.isTrustedUpdateUrl(asset.downloadUrl)
    }
  if (candidates.isEmpty()) return null

  val abiKeywords =
    supportedAbis.mapNotNull { abi ->
      when (abi.lowercase(Locale.ROOT)) {
        "arm64-v8a" -> listOf("arm64-v8a", "arm64")
        "armeabi-v7a" -> listOf("armeabi-v7a", "armeabi", "armv7")
        "x86_64" -> listOf("x86_64")
        "x86" -> listOf("x86")
        else -> null
      }
    }

  for (keywords in abiKeywords) {
    candidates.firstOrNull { asset ->
      val lower = asset.name.lowercase(Locale.ROOT)
      keywords.any { kw -> lower.contains(kw) && !(kw == "x86" && lower.contains("x86_64")) }
    }?.let { return it }
  }

  // Universal fallback (preferred when explicitly named "universal" or no ABI token is present)
  candidates.firstOrNull { it.name.lowercase(Locale.ROOT).contains("universal") }?.let { return it }

  val nonAbiSpecific =
    candidates.firstOrNull { asset ->
      val lower = asset.name.lowercase(Locale.ROOT)
      !lower.contains("arm64") &&
        !lower.contains("armeabi") &&
        !lower.contains("armv7") &&
        !lower.contains("x86")
    }
  return nonAbiSpecific
}

/**
 * Safely cleans untrusted HTML, removes contributor/social promo sections, and
 * organizes release notes into the 5 VYRA Update Center categories.
 */
fun organizeReleaseNotes(rawBody: String): VyraCategorizedNotes {
  if (rawBody.isBlank()) return VyraCategorizedNotes()

  val features = mutableListOf<String>()
  val improvements = mutableListOf<String>()
  val bugFixes = mutableListOf<String>()
  val performance = mutableListOf<String>()
  val other = mutableListOf<String>()

  var activeBucket: MutableList<String> = other
  var skippingSection = false

  val lines = rawBody.replace("\r\n", "\n").lines()
  for (rawLine in lines) {
    val noImages = MARKDOWN_IMAGE_REGEX.replace(rawLine, "")
    val noHtml = HTML_TAG_REGEX.replace(noImages, "")
    val cleanLine = MARKDOWN_LINK_REGEX.replace(noHtml, "$1").trim()
    if (cleanLine.isEmpty()) continue

    // Skip metadata lines like versionCode / SHA-256 checksum
    if (
      cleanLine.startsWith("versionCode", ignoreCase = true) ||
        cleanLine.startsWith("version code", ignoreCase = true) ||
        cleanLine.startsWith("sha256", ignoreCase = true) ||
        cleanLine.startsWith("sha-256", ignoreCase = true) ||
        cleanLine.startsWith("minSdk", ignoreCase = true)
    ) {
      continue
    }

    val isHeading = cleanLine.startsWith("#") || (cleanLine.startsWith("**") && cleanLine.endsWith("**") && cleanLine.length < 48)
    if (isHeading) {
      val headingText =
        cleanLine.trimStart('#').trim().removeSurrounding("**").trimEnd(':').lowercase(Locale.ROOT)
      skippingSection =
        headingText.contains("contributor") ||
          headingText.contains("new contributors") ||
          headingText.contains("full changelog") ||
          headingText.contains("discord") ||
          headingText.contains("special thanks") ||
          headingText.contains("community") ||
          headingText.contains("download") ||
          headingText.contains("checksum")
      if (skippingSection) continue

      activeBucket =
        when {
          headingText.contains("feature") || headingText.contains("what's new") || headingText.contains("added") -> features
          headingText.contains("bug") || headingText.contains("fix") -> bugFixes
          headingText.contains("perf") || headingText.contains("speed") || headingText.contains("optim") -> performance
          headingText.contains("improv") || headingText.contains("enhanc") || headingText.contains("updat") || headingText.contains("ui") -> improvements
          else -> other
        }
      continue
    }

    if (skippingSection) continue

    val lower = cleanLine.lowercase(Locale.ROOT)
    // Skip GitHub auto-generated contributor / PR attribution lines
    if (
      lower.contains("made their first contribution") ||
        lower.contains("discord.gg") ||
        lower.contains("echomusic.fun") ||
        lower.contains("full changelog:") ||
        Regex("""^[-*]?\s*@[a-z0-9_-]+\s*(made|fixed|added|updated|in https)""", RegexOption.IGNORE_CASE)
          .containsMatchIn(cleanLine)
    ) {
      continue
    }

    val bullet =
      cleanLine
        .removePrefix("- ")
        .removePrefix("* ")
        .removePrefix("• ")
        .replace(Regex("""\*\*(.*?)\*\*"""), "$1")
        .replace("`", "")
        .trim()

    if (bullet.isBlank()) continue
    if (bullet !in activeBucket) {
      activeBucket.add(bullet)
    }
  }

  return VyraCategorizedNotes(
    features = features,
    improvements = improvements,
    bugFixes = bugFixes,
    performance = performance,
    otherChanges = other,
  )
}

fun parseGitHubReleaseJson(
  releaseObj: JSONObject,
  metadataJson: JSONObject? = null,
  checksumAssetText: String? = null,
  supportedAbis: Array<String> = Build.SUPPORTED_ABIS,
): VyraReleaseInfo? {
  if (releaseObj.optBoolean("draft", false)) return null
  val tagName = releaseObj.optString("tag_name").takeIf { it.isNotBlank() } ?: return null
  val rawBody = releaseObj.optString("body", "")
  val publishedAt = releaseObj.optString("published_at", "")
  val htmlUrl =
    releaseObj.optString("html_url").takeIf { VyraUpdateConfig.isTrustedUpdateUrl(it) }
      ?: VyraUpdateConfig.releasesHtmlUrl

  val assetsArray = releaseObj.optJSONArray("assets") ?: JSONArray()
  val allAssets = buildList {
    for (i in 0 until assetsArray.length()) {
      val a = assetsArray.optJSONObject(i) ?: continue
      val url = a.optString("browser_download_url", "")
      if (url.isBlank()) continue
      add(
        VyraReleaseAsset(
          name = a.optString("name", ""),
          downloadUrl = url,
          sizeBytes = a.optLong("size", 0L),
        ),
      )
    }
  }
  val apkAsset = selectBestApkAsset(allAssets, supportedAbis)
  val checksum = extractSha256Checksum(rawBody, apkAsset?.name, checksumAssetText)
  val versionCode = extractVersionCode(tagName, rawBody, metadataJson)
  val minSdk = extractMinSdk(rawBody, metadataJson)

  return VyraReleaseInfo(
    tagName = tagName,
    versionName = cleanVersionName(tagName),
    versionCode = versionCode,
    title = releaseObj.optString("name").takeIf { it.isNotBlank() } ?: tagName,
    rawBody = rawBody,
    notes = organizeReleaseNotes(rawBody),
    publishedAtIso = publishedAt,
    formattedDate = formatGitHubReleaseDate(publishedAt),
    isPrerelease = releaseObj.optBoolean("prerelease", false),
    apkAsset = apkAsset,
    sha256Checksum = checksum,
    minSdk = minSdk,
    htmlUrl = htmlUrl,
  )
}

fun evaluateReleaseCandidate(
  release: VyraReleaseInfo,
  installedVersionCode: Long,
  installedVersionName: String,
  deviceSdk: Int = Build.VERSION.SDK_INT,
  betaEnabled: Boolean = false,
): VyraUpdateCheckResult {
  if (release.isPrerelease && !betaEnabled) {
    return VyraUpdateCheckResult.UpToDate(installedVersionName, installedVersionCode, release)
  }

  val isNewer =
    if (release.versionCode != null) {
      release.versionCode > installedVersionCode
    } else {
      compareSemver(release.versionName, installedVersionName) > 0
    }

  if (!isNewer) {
    return VyraUpdateCheckResult.UpToDate(installedVersionName, installedVersionCode, release)
  }

  if (release.minSdk != null && deviceSdk < release.minSdk) {
    return VyraUpdateCheckResult.MissingCompatibleAsset(
      release = release,
      reason = "Requires Android API ${release.minSdk} or newer (this device is API $deviceSdk).",
    )
  }

  if (release.apkAsset == null) {
    return VyraUpdateCheckResult.MissingCompatibleAsset(
      release = release,
      reason = "No compatible signed release APK asset was found for this device architecture.",
    )
  }

  return VyraUpdateCheckResult.UpdateAvailable(release)
}

fun openTrustedHttpsConnection(rawUrl: String): HttpURLConnection {
  var currentUrl = rawUrl
  repeat(5) {
    if (!VyraUpdateConfig.isTrustedUpdateUrl(currentUrl)) {
      throw SecurityException("Untrusted update URL blocked: $currentUrl")
    }
    val conn =
      (URL(currentUrl).openConnection() as HttpURLConnection).apply {
        instanceFollowRedirects = false
        connectTimeout = 15_000
        readTimeout = 20_000
        setRequestProperty("User-Agent", "VYRA-Music/${BuildConfig.VERSION_NAME}")
        setRequestProperty("Accept", "application/vnd.github+json")
      }
    val code = conn.responseCode
    if (code in 300..399) {
      val location = conn.getHeaderField("Location")
      conn.disconnect()
      if (location.isNullOrBlank()) throw IOException("Redirect without Location header")
      currentUrl = URI(currentUrl).resolve(location).toString()
    } else {
      return conn
    }
  }
  throw IOException("Too many redirects while fetching update")
}

private fun fetchOptionalTextAsset(
  assetsArray: JSONArray?,
  matcher: (String) -> Boolean,
): String? {
  if (assetsArray == null) return null
  for (i in 0 until assetsArray.length()) {
    val obj = assetsArray.optJSONObject(i) ?: continue
    val name = obj.optString("name", "")
    val url = obj.optString("browser_download_url", "")
    if (!matcher(name.lowercase(Locale.ROOT))) continue
    if (!VyraUpdateConfig.isTrustedUpdateUrl(url)) continue
    if (obj.optLong("size", 0L) > 256 * 1024L) continue // Never read oversized metadata
    return runCatching {
      val conn = openTrustedHttpsConnection(url)
      try {
        if (conn.responseCode in 200..299) {
          conn.inputStream.bufferedReader().use { it.readText() }
        } else null
      } finally {
        conn.disconnect()
      }
    }.getOrNull()
  }
  return null
}

suspend fun fetchLatestVyraRelease(
  betaEnabled: Boolean,
  installedVersionCode: Long = BuildConfig.VERSION_CODE.toLong(),
  installedVersionName: String = BuildConfig.VERSION_NAME,
  deviceSdk: Int = Build.VERSION.SDK_INT,
  supportedAbis: Array<String> = Build.SUPPORTED_ABIS,
): VyraUpdateCheckResult =
  withContext(Dispatchers.IO) {
    val endpoint =
      if (betaEnabled) VyraUpdateConfig.releasesListApiUrl
      else VyraUpdateConfig.latestReleaseApiUrl

    var conn: HttpURLConnection? = null
    try {
      conn = openTrustedHttpsConnection(endpoint)
      val code = conn.responseCode
      if (code == 403 || code == 429) {
        val remaining = conn.getHeaderField("X-RateLimit-Remaining")
        if (code == 429 || remaining == "0") {
          return@withContext VyraUpdateCheckResult.RateLimited(
            "GitHub API rate limit reached. Please try again later.",
          )
        }
      }
      if (code == 404) {
        return@withContext VyraUpdateCheckResult.UpToDate(installedVersionName, installedVersionCode)
      }
      if (code !in 200..299) {
        return@withContext VyraUpdateCheckResult.Error(
          "GitHub returned HTTP $code while checking for updates.",
        )
      }

      val bodyText = conn.inputStream.bufferedReader().use { it.readText() }
      val releaseObj =
        if (betaEnabled) {
          val arr = JSONArray(bodyText)
          var best: JSONObject? = null
          for (i in 0 until arr.length()) {
            val candidate = arr.optJSONObject(i) ?: continue
            if (candidate.optBoolean("draft", false)) continue
            best = candidate
            break
          }
          best ?: return@withContext VyraUpdateCheckResult.UpToDate(
            installedVersionName,
            installedVersionCode,
          )
        } else {
          JSONObject(bodyText)
        }

      val assetsArr = releaseObj.optJSONArray("assets")
      val metadataText =
        fetchOptionalTextAsset(assetsArr) { it == "release.json" || it == "version.json" }
      val metadataJson = metadataText?.let { runCatching { JSONObject(it) }.getOrNull() }
      val checksumText =
        fetchOptionalTextAsset(assetsArr) { it.endsWith(".sha256") || it.contains("checksum") }

      val releaseInfo =
        parseGitHubReleaseJson(
          releaseObj = releaseObj,
          metadataJson = metadataJson,
          checksumAssetText = checksumText,
          supportedAbis = supportedAbis,
        )
          ?: return@withContext VyraUpdateCheckResult.UpToDate(
            installedVersionName,
            installedVersionCode,
          )

      evaluateReleaseCandidate(
        release = releaseInfo,
        installedVersionCode = installedVersionCode,
        installedVersionName = installedVersionName,
        deviceSdk = deviceSdk,
        betaEnabled = betaEnabled,
      )
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (e: SecurityException) {
      VyraUpdateCheckResult.Error(e.message ?: "Blocked untrusted update source.")
    } catch (e: java.net.UnknownHostException) {
      VyraUpdateCheckResult.Error("No internet connection. Connect to the network and retry.")
    } catch (e: java.net.SocketTimeoutException) {
      VyraUpdateCheckResult.Error("Connection to GitHub timed out. Please try again.")
    } catch (e: Exception) {
      VyraUpdateCheckResult.Error(e.message ?: "Failed to check GitHub for updates.")
    } finally {
      conn?.disconnect()
    }
  }
