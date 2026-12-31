package vyra.music.nikk21.echomusic.updater

import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class VyraGitHubUpdaterTest {

  private fun sampleReleaseJson(
    tagName: String = "v1.5.0",
    body: String = "versionCode: 180\nminSdk: 26\n## New Features\n- Fresh UI\n## Bug Fixes\n- Crash fixed\n## New Contributors\n- @someone made their first contribution",
    prerelease: Boolean = false,
    assetName: String = "vyra-music-v1.5.0-universal.apk",
    assetUrl: String = "https://github.com/jayanth36951/VYRA-MUSIC/releases/download/v1.5.0/vyra-music-v1.5.0-universal.apk",
    assetSize: Long = 52_428_800L,
  ): JSONObject =
    JSONObject()
      .put("tag_name", tagName)
      .put("name", "VYRA Music $tagName")
      .put("body", body)
      .put("published_at", "2026-12-30T10:00:00Z")
      .put("prerelease", prerelease)
      .put("draft", false)
      .put("html_url", "https://github.com/jayanth36951/VYRA-MUSIC/releases/tag/$tagName")
      .put(
        "assets",
        JSONArray().put(
          JSONObject()
            .put("name", assetName)
            .put("browser_download_url", assetUrl)
            .put("size", assetSize),
        ),
      )

  @Test
  fun rejectsUntrustedAndNonHttpsUrls() {
    assertTrue(VyraUpdateConfig.isTrustedUpdateUrl("https://github.com/jayanth36951/VYRA-MUSIC/releases/download/v1/app.apk"))
    assertTrue(VyraUpdateConfig.isTrustedUpdateUrl("https://objects.githubusercontent.com/abc/app.apk"))
    assertTrue(VyraUpdateConfig.isTrustedUpdateUrl("https://release-assets.githubusercontent.com/abc/app.apk"))
    assertFalse(VyraUpdateConfig.isTrustedUpdateUrl("http://github.com/jayanth36951/VYRA-MUSIC/releases/download/v1/app.apk"))
    assertFalse(VyraUpdateConfig.isTrustedUpdateUrl("https://evil.example.com/app.apk"))
    assertFalse(VyraUpdateConfig.isTrustedUpdateUrl("https://user:pass@github.com/a/b.apk"))
  }

  @Test
  fun detectsNewUpdateAndRejectsEqualOrLowerVersionCode() {
    val newer = parseGitHubReleaseJson(sampleReleaseJson(tagName = "v1.5.0"))!!
    val resultNew =
      evaluateReleaseCandidate(
        release = newer,
        installedVersionCode = 174L,
        installedVersionName = "1.4.13",
      )
    assertTrue(resultNew is VyraUpdateCheckResult.UpdateAvailable)

    val sameCode =
      evaluateReleaseCandidate(
        release = newer,
        installedVersionCode = 180L,
        installedVersionName = "1.4.13",
      )
    assertTrue(sameCode is VyraUpdateCheckResult.UpToDate)

    val lowerCode =
      evaluateReleaseCandidate(
        release = newer,
        installedVersionCode = 200L,
        installedVersionName = "1.4.13",
      )
    assertTrue(lowerCode is VyraUpdateCheckResult.UpToDate)
  }

  @Test
  fun respectsBetaPrereleaseChannel() {
    val beta = parseGitHubReleaseJson(sampleReleaseJson(tagName = "v2.0.0-beta.1", prerelease = true))!!
    assertTrue(evaluateReleaseCandidate(beta, 174L, "1.4.13", betaEnabled = false) is VyraUpdateCheckResult.UpToDate)
    assertTrue(evaluateReleaseCandidate(beta, 174L, "1.4.13", betaEnabled = true) is VyraUpdateCheckResult.UpdateAvailable)
  }

  @Test
  fun rejectsIncompatibleMinSdkAndDebugOrUntrustedAssets() {
    val highSdk = parseGitHubReleaseJson(sampleReleaseJson(body = "versionCode: 190\nminSdk: 35"))!!
    assertTrue(
      evaluateReleaseCandidate(highSdk, 174L, "1.4.13", deviceSdk = 28) is VyraUpdateCheckResult.MissingCompatibleAsset,
    )

    val debugApk =
      parseGitHubReleaseJson(
        sampleReleaseJson(assetName = "vyra-music-debug.apk"),
      )!!
    assertNull(debugApk.apkAsset)
    assertTrue(evaluateReleaseCandidate(debugApk, 174L, "1.4.13") is VyraUpdateCheckResult.MissingCompatibleAsset)

    val untrustedApk =
      parseGitHubReleaseJson(
        sampleReleaseJson(assetUrl = "https://untrusted.host/vyra.apk"),
      )!!
    assertNull(untrustedApk.apkAsset)
  }

  @Test
  fun selectsDeviceAbiMatchingAssetOverUniversal() {
    val assets =
      listOf(
        VyraReleaseAsset("vyra-universal.apk", "https://github.com/jayanth36951/VYRA-MUSIC/releases/download/v1/vyra-universal.apk", 50),
        VyraReleaseAsset("vyra-arm64-v8a.apk", "https://github.com/jayanth36951/VYRA-MUSIC/releases/download/v1/vyra-arm64-v8a.apk", 30),
        VyraReleaseAsset("vyra-armeabi-v7a.apk", "https://github.com/jayanth36951/VYRA-MUSIC/releases/download/v1/vyra-armeabi-v7a.apk", 28),
      )
    assertEquals("vyra-arm64-v8a.apk", selectBestApkAsset(assets, arrayOf("arm64-v8a"))?.name)
    assertEquals("vyra-armeabi-v7a.apk", selectBestApkAsset(assets, arrayOf("armeabi-v7a"))?.name)
    assertEquals("vyra-universal.apk", selectBestApkAsset(assets, arrayOf("mips"))?.name)
  }

  @Test
  fun organizesReleaseNotesAndStripsContributorsHtmlAndPromo() {
    val raw =
      """
      versionCode: 185
      <script>alert(1)</script>
      ## New Features
      - Added **VYRA Update Center**
      ## Improvements
      - Cleaner settings cards
      ## Bug Fixes
      - Fixed playback stutter
      ## Performance
      - Faster startup animation
      ## New Contributors
      - @someone made their first contribution in https://github.com/foo/bar/pull/1
      ## Community
      - Join discord.gg/example
      """.trimIndent()

    val notes = organizeReleaseNotes(raw)
    assertEquals(listOf("Added VYRA Update Center"), notes.features)
    assertEquals(listOf("Cleaner settings cards"), notes.improvements)
    assertEquals(listOf("Fixed playback stutter"), notes.bugFixes)
    assertEquals(listOf("Faster startup animation"), notes.performance)
    assertTrue(notes.otherChanges.none { it.contains("someone") || it.contains("discord") || it.contains("<script>") })
  }

  @Test
  fun validatesChecksumPackageVersionAndSigningCertificate() {
    val fakeFile = File("vyra_update_ready.apk")
    val goodHash = "a".repeat(64)
    val badHash = "b".repeat(64)
    val certA = setOf("1".repeat(64))
    val certB = setOf("2".repeat(64))

    assertTrue(
      VyraApkSecurity.validateMetadata(goodHash, goodHash, "vyra.music.nikk21", "vyra.music.nikk21", 174, 180, certA, certA, fakeFile, "1.5.0")
        is ApkVerificationResult.Valid,
    )
    assertTrue(
      VyraApkSecurity.validateMetadata(goodHash, badHash, "vyra.music.nikk21", "vyra.music.nikk21", 174, 180, certA, certA, fakeFile, "1.5.0")
        is ApkVerificationResult.ChecksumMismatch,
    )
    assertTrue(
      VyraApkSecurity.validateMetadata(goodHash, goodHash, "vyra.music.nikk21", "com.other.app", 174, 180, certA, certA, fakeFile, "1.5.0")
        is ApkVerificationResult.PackageMismatch,
    )
    assertTrue(
      VyraApkSecurity.validateMetadata(goodHash, goodHash, "vyra.music.nikk21", "vyra.music.nikk21", 180, 180, certA, certA, fakeFile, "1.5.0")
        is ApkVerificationResult.VersionNotNewer,
    )
    assertTrue(
      VyraApkSecurity.validateMetadata(goodHash, goodHash, "vyra.music.nikk21", "vyra.music.nikk21", 174, 180, certA, certB, fakeFile, "1.5.0")
        is ApkVerificationResult.SignatureMismatch,
    )
  }

  @Test
  fun cachesCheckIntervalAndRoundTripsJson() {
    val now = 10_000_000_000L
    assertTrue(isCheckDue(0L, now))
    assertFalse(isCheckDue(now - 60_000L, now))
    assertTrue(isCheckDue(now - VyraUpdateConfig.CHECK_INTERVAL_MS - 1L, now))

    val original = parseGitHubReleaseJson(sampleReleaseJson())!!
    val restored = VyraReleaseInfo.fromJson(original.toJson())
    assertNotNull(restored)
    assertEquals(original.tagName, restored!!.tagName)
    assertEquals(original.versionCode, restored.versionCode)
    assertEquals(original.apkAsset?.downloadUrl, restored.apkAsset?.downloadUrl)
  }
}
