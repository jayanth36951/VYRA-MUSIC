package vyra.music.nikk21.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.vyra.music.BuildConfig
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import com.vyra.music.R
import vyra.music.nikk21.constants.UpdateAutoCheckKey
import vyra.music.nikk21.constants.UpdateBetaChannelKey
import vyra.music.nikk21.constants.UpdateCachedReleaseJsonKey
import vyra.music.nikk21.constants.UpdateLastCheckTimestampKey
import vyra.music.nikk21.constants.UpdateNotificationsEnabledKey
import vyra.music.nikk21.constants.UpdateViewNotesExpandedKey
import vyra.music.nikk21.constants.UpdateWifiOnlyKey
import vyra.music.nikk21.echomusic.updater.ApkVerificationResult
import vyra.music.nikk21.echomusic.updater.VyraApkSecurity
import vyra.music.nikk21.echomusic.updater.VyraReleaseInfo
import vyra.music.nikk21.echomusic.updater.VyraUpdateCheckResult
import vyra.music.nikk21.echomusic.updater.VyraUpdateConfig
import vyra.music.nikk21.echomusic.updater.autoClearOldApks
import vyra.music.nikk21.echomusic.updater.clearDownloadedApks
import vyra.music.nikk21.echomusic.updater.downloadmanager.cancelVyraUpdateDownload
import vyra.music.nikk21.echomusic.updater.downloadmanager.enqueueVyraUpdateDownload
import vyra.music.nikk21.echomusic.updater.fetchLatestVyraRelease
import vyra.music.nikk21.echomusic.updater.formatBytes
import vyra.music.nikk21.echomusic.updater.getDownloadedApkCount
import vyra.music.nikk21.echomusic.updater.getReadyUpdateApkFile
import vyra.music.nikk21.echomusic.updater.saveAutoUpdateCheckSetting
import vyra.music.nikk21.echomusic.updater.saveBetaUpdatesSetting
import vyra.music.nikk21.echomusic.updater.saveUpdateAvailableState
import vyra.music.nikk21.echomusic.updater.saveUpdateNotificationsSetting
import vyra.music.nikk21.ui.component.VyraThemedCard
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.ui.utils.backToMain
import vyra.music.nikk21.utils.rememberPreference
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class UpdateCenterPhase {
  UP_TO_DATE,
  AVAILABLE,
  CHECKING,
  DOWNLOADING,
  DOWNLOAD_COMPLETED,
  READY_TO_INSTALL,
  FAILED,
}

/**
 * VYRA Update Center — replaces legacy Update Settings / Contributors screen.
 * Connects directly to GitHub Releases (`BuildConfig.GITHUB_OWNER` / `BuildConfig.GITHUB_REPOSITORY`),
 * verifies SHA-256 checksums, package name, higher versionCode, and matching signing certificate,
 * and hands off verified APKs to Android's supported package installer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSettings(
  navController: NavController,
  scrollBehavior: TopAppBarScrollBehavior,
  highlightKey: String? = null,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val scope = rememberCoroutineScope()
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme

  val (autoCheckEnabled, onAutoCheckChange) = rememberPreference(UpdateAutoCheckKey, true)
  val (notificationsEnabled, onNotificationsChange) =
    rememberPreference(UpdateNotificationsEnabledKey, true)
  val (betaChannelEnabled, onBetaChannelChange) = rememberPreference(UpdateBetaChannelKey, false)
  val (wifiOnlyEnabled, onWifiOnlyChange) = rememberPreference(UpdateWifiOnlyKey, false)
  val (lastCheckMs, onLastCheckMsChange) = rememberPreference(UpdateLastCheckTimestampKey, 0L)
  val (cachedReleaseJson, onCachedReleaseJsonChange) =
    rememberPreference(UpdateCachedReleaseJsonKey, "")
  val (notesExpanded, onNotesExpandedChange) = rememberPreference(UpdateViewNotesExpandedKey, true)

  val installedVersionName = BuildConfig.VERSION_NAME
  val installedVersionCode = BuildConfig.VERSION_CODE.toLong()

  var latestRelease by remember(cachedReleaseJson) {
    mutableStateOf(VyraReleaseInfo.fromJson(cachedReleaseJson))
  }
  var phase by remember { mutableStateOf(UpdateCenterPhase.UP_TO_DATE) }
  var statusDetail by remember { mutableStateOf<String?>(null) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var downloadProgress by remember { mutableFloatStateOf(0f) }
  var downloadedBytes by remember { mutableLongStateOf(0L) }
  var totalBytes by remember { mutableLongStateOf(-1L) }
  var readyApkFile by remember { mutableStateOf<File?>(null) }
  var canInstallUnknownApps by remember { mutableStateOf(VyraApkSecurity.canInstallPackages(context)) }
  var cachedApkCount by remember { mutableStateOf(getDownloadedApkCount(context)) }

  // Re-check install permission automatically when returning from Android Settings
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        canInstallUnknownApps = VyraApkSecurity.canInstallPackages(context)
        cachedApkCount = getDownloadedApkCount(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Observe active WorkManager APK download via Flow (zero extra LiveData dependency)
  val workInfos by
    remember(context) {
      WorkManager.getInstance(context)
        .getWorkInfosForUniqueWorkFlow(VyraUpdateConfig.UNIQUE_DOWNLOAD_WORK_NAME)
    }.collectAsState(initial = emptyList())

  LaunchedEffect(workInfos) {
    val info = workInfos.firstOrNull() ?: return@LaunchedEffect
    when (info.state) {
      WorkInfo.State.ENQUEUED -> {
        phase = UpdateCenterPhase.DOWNLOADING
        statusDetail =
          if (wifiOnlyEnabled) "Waiting for Wi-Fi connection…" else "Queued for download…"
        errorMessage = null
      }
      WorkInfo.State.RUNNING -> {
        phase = UpdateCenterPhase.DOWNLOADING
        downloadProgress = info.progress.getFloat("progress", 0f)
        downloadedBytes = info.progress.getLong("downloaded_bytes", 0L)
        totalBytes = info.progress.getLong("total_bytes", -1L)
        statusDetail =
          if (totalBytes > 0L) {
            "${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes)}"
          } else if (downloadedBytes > 0L) {
            "Downloaded ${formatBytes(downloadedBytes)}"
          } else {
            "Connecting securely to GitHub…"
          }
        errorMessage = null
      }
      WorkInfo.State.SUCCEEDED -> {
        val filePath = info.outputData.getString("file_path")
        val f = filePath?.let { File(it) } ?: getReadyUpdateApkFile(context)
        if (f.exists() && f.length() > 0L) {
          readyApkFile = f
          cachedApkCount = getDownloadedApkCount(context)
          downloadProgress = 1f
          phase = UpdateCenterPhase.READY_TO_INSTALL
          statusDetail = "Checksum & signing certificate verified."
          errorMessage = null
        }
      }
      WorkInfo.State.FAILED -> {
        phase = UpdateCenterPhase.FAILED
        errorMessage = info.outputData.getString("error") ?: "Download or security verification failed."
        statusDetail = errorMessage
      }
      WorkInfo.State.CANCELLED -> {
        downloadProgress = 0f
        downloadedBytes = 0L
        phase = if (latestRelease != null) UpdateCenterPhase.AVAILABLE else UpdateCenterPhase.UP_TO_DATE
        statusDetail = "Download cancelled."
      }
      else -> {}
    }
  }

  fun performCheck(useBeta: Boolean = betaChannelEnabled) {
    phase = UpdateCenterPhase.CHECKING
    errorMessage = null
    statusDetail = "Querying GitHub Releases (${VyraUpdateConfig.owner}/${VyraUpdateConfig.repository})…"
    scope.launch {
      val result =
        fetchLatestVyraRelease(
          betaEnabled = useBeta,
          installedVersionCode = installedVersionCode,
          installedVersionName = installedVersionName,
        )
      onLastCheckMsChange(System.currentTimeMillis())
      when (result) {
        is VyraUpdateCheckResult.UpdateAvailable -> {
          latestRelease = result.release
          onCachedReleaseJsonChange(result.release.toJson())
          saveUpdateAvailableState(context, true)
          val existing = getReadyUpdateApkFile(context)
          val verified =
            if (existing.exists()) {
              withContext(Dispatchers.IO) {
                VyraApkSecurity.verifyApkMetadataAndSignature(
                  context = context,
                  apkFile = existing,
                  expectedSha256 = result.release.sha256Checksum,
                )
              }
            } else null
          if (verified is ApkVerificationResult.Valid) {
            readyApkFile = existing
            phase = UpdateCenterPhase.READY_TO_INSTALL
            statusDetail = "VYRA Music ${result.release.versionName} is verified and ready to install."
          } else {
            readyApkFile = null
            phase = UpdateCenterPhase.AVAILABLE
            statusDetail = "New compatible release found on GitHub."
          }
        }
        is VyraUpdateCheckResult.UpToDate -> {
          result.latestRelease?.let {
            latestRelease = it
            onCachedReleaseJsonChange(it.toJson())
          }
          saveUpdateAvailableState(context, false)
          readyApkFile = null
          phase = UpdateCenterPhase.UP_TO_DATE
          statusDetail =
            if (result.latestRelease == null) {
              "No published release found yet on GitHub (${VyraUpdateConfig.owner}/${VyraUpdateConfig.repository})."
            } else {
              "Running the latest ${if (useBeta) "beta/stable" else "stable"} release."
            }
        }
        is VyraUpdateCheckResult.MissingCompatibleAsset -> {
          latestRelease = result.release
          onCachedReleaseJsonChange(result.release.toJson())
          saveUpdateAvailableState(context, false)
          phase = UpdateCenterPhase.FAILED
          errorMessage = result.reason
          statusDetail = result.reason
        }
        is VyraUpdateCheckResult.RateLimited -> {
          phase = UpdateCenterPhase.FAILED
          errorMessage = result.message
          statusDetail = result.message
        }
        is VyraUpdateCheckResult.Error -> {
          phase = UpdateCenterPhase.FAILED
          errorMessage = result.message
          statusDetail = result.message
        }
      }
    }
  }

  // Initial cleanup + verify any existing ready APK + run check once
  LaunchedEffect(Unit) {
    withContext(Dispatchers.IO) {
      autoClearOldApks(context, installedVersionCode)
      val existing = getReadyUpdateApkFile(context)
      if (existing.exists()) {
        val check = VyraApkSecurity.verifyApkMetadataAndSignature(context, existing)
        if (check is ApkVerificationResult.Valid) {
          readyApkFile = existing
          phase = UpdateCenterPhase.READY_TO_INSTALL
          statusDetail = "VYRA Music ${check.versionName} is verified and ready to install."
        }
      }
    }
    cachedApkCount = getDownloadedApkCount(context)
    if (phase != UpdateCenterPhase.READY_TO_INSTALL && phase != UpdateCenterPhase.DOWNLOADING) {
      performCheck(betaChannelEnabled)
    }
  }

  val startInstallFlow: () -> Unit = {
    val file = readyApkFile ?: getReadyUpdateApkFile(context)
    if (!file.exists()) {
      readyApkFile = null
      phase = if (latestRelease != null) UpdateCenterPhase.AVAILABLE else UpdateCenterPhase.UP_TO_DATE
      Toast.makeText(context, "Update file missing. Please download again.", Toast.LENGTH_SHORT).show()
    } else if (!VyraApkSecurity.canInstallPackages(context)) {
      canInstallUnknownApps = false
      Toast.makeText(
        context,
        "Enable \"Install unknown apps\" for VYRA Music, then return to install.",
        Toast.LENGTH_LONG,
      ).show()
      context.startActivity(VyraApkSecurity.createUnknownSourcesSettingsIntent(context))
    } else {
      val verify = VyraApkSecurity.verifyApkMetadataAndSignature(
        context = context,
        apkFile = file,
        expectedSha256 = latestRelease?.sha256Checksum,
      )
      if (verify is ApkVerificationResult.Valid) {
        runCatching {
          context.startActivity(VyraApkSecurity.createInstallIntent(context, file))
        }.onFailure { err ->
          phase = UpdateCenterPhase.FAILED
          errorMessage = "Could not launch Android installer: ${err.message}"
        }
      } else {
        file.delete()
        readyApkFile = null
        phase = UpdateCenterPhase.FAILED
        errorMessage = "APK verification failed before installation. File removed for safety."
      }
    }
  }

  val statusTuple =
    when (phase) {
      UpdateCenterPhase.UP_TO_DATE ->
        Triple("You're up to date", Icons.Rounded.CheckCircle, colors.primary)
      UpdateCenterPhase.AVAILABLE ->
        Triple("New update available", Icons.Rounded.SystemUpdate, colors.primary)
      UpdateCenterPhase.CHECKING ->
        Triple("Checking for updates", Icons.Rounded.Refresh, colors.secondary)
      UpdateCenterPhase.DOWNLOADING ->
        Triple("Downloading update", Icons.Rounded.Download, colors.primary)
      UpdateCenterPhase.DOWNLOAD_COMPLETED ->
        Triple("Download completed", Icons.Rounded.CheckCircle, colors.primary)
      UpdateCenterPhase.READY_TO_INSTALL ->
        Triple("Ready to install", Icons.Rounded.InstallMobile, colors.primary)
      UpdateCenterPhase.FAILED ->
        Triple("Update failed", Icons.Rounded.ErrorOutline, colors.error)
    }

  val lastCheckedFormatted =
    remember(lastCheckMs) {
      if (lastCheckMs <= 0L) "Never"
      else SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(Date(lastCheckMs))
    }

  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("VYRA Update Center", fontWeight = FontWeight.Bold)
            Text(
              text = "Stay updated. Experience what's new.",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(painterResource(R.drawable.arrow_back), contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { performCheck(betaChannelEnabled) },
            enabled = phase != UpdateCenterPhase.CHECKING && phase != UpdateCenterPhase.DOWNLOADING,
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Check for updates")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = colors.background,
          ),
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(
            LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal),
          ),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = innerPadding.calculateTopPadding() + 10.dp,
          bottom =
            LocalPlayerAwareWindowInsets.current
              .only(WindowInsetsSides.Bottom)
              .asPaddingValues()
              .calculateBottomPadding() + 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 1. HERO STATUS CARD
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
          highlighted =
            phase == UpdateCenterPhase.AVAILABLE || phase == UpdateCenterPhase.READY_TO_INSTALL,
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  painter = painterResource(R.drawable.ic_launcher_nobg),
                  contentDescription = "VYRA Music",
                  colorFilter = ColorFilter.tint(colors.primary),
                  modifier = Modifier.size(34.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (vyra.isTerminal) "SYS.VYRA // UPDATE_CENTER" else "VYRA Music",
                  fontFamily = if (vyra.isTerminal) FontFamily.Monospace else null,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onSurface,
                )
                Text(
                  text = "Installed: v$installedVersionName ($installedVersionCode)",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
                Text(
                  text = "Source: ${VyraUpdateConfig.owner}/${VyraUpdateConfig.repository}",
                  style = MaterialTheme.typography.labelSmall,
                  color = colors.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Surface(
                shape = CircleShape,
                color = statusTuple.third.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusTuple.third.copy(alpha = 0.35f)),
              ) {
                Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                  if (phase == UpdateCenterPhase.CHECKING) {
                    CircularProgressIndicator(
                      strokeWidth = 2.dp,
                      color = statusTuple.third,
                      modifier = Modifier.size(18.dp),
                    )
                  } else {
                    Icon(
                      imageVector = statusTuple.second,
                      contentDescription = statusTuple.first,
                      tint = statusTuple.third,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }

            HorizontalDivider(color = colors.outline.copy(alpha = 0.16f))

            // Clear status heading + metadata
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text =
                  if (phase == UpdateCenterPhase.READY_TO_INSTALL) "UPDATE READY"
                  else statusTuple.first,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = statusTuple.third,
              )
              if (phase == UpdateCenterPhase.READY_TO_INSTALL) {
                val readyVer = latestRelease?.versionName ?: installedVersionName
                Text(
                  text = "VYRA Music version $readyVer is ready to install.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onSurface,
                )
              }
              statusDetail?.let {
                Text(
                  text = it,
                  style = MaterialTheme.typography.bodySmall,
                  color = if (phase == UpdateCenterPhase.FAILED) colors.error else colors.onSurfaceVariant,
                )
              }
            }

            // Latest version metadata grid
            latestRelease?.let { rel ->
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainer.copy(alpha = 0.72f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  MetadataColumn(
                    label = "Latest Version",
                    value =
                      buildString {
                        append("v${rel.versionName}")
                        rel.versionCode?.let { append(" ($it)") }
                      },
                  )
                  MetadataColumn(
                    label = "Release Date",
                    value = rel.formattedDate.ifBlank { "—" },
                  )
                  MetadataColumn(
                    label = "Download Size",
                    value = rel.formattedSize,
                  )
                }
              }
            }

            // Download progress bar
            if (phase == UpdateCenterPhase.DOWNLOADING) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (downloadProgress > 0f && totalBytes > 0L) {
                  LinearProgressIndicator(
                    progress = { downloadProgress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                  )
                  Text(
                    text = "${(downloadProgress * 100).toInt()}% complete",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold,
                  )
                } else {
                  LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                  )
                }
              }
            }

            // Unknown-app install permission banner when needed
            if (phase == UpdateCenterPhase.READY_TO_INSTALL && !canInstallUnknownApps) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.errorContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, colors.error.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Rounded.Security,
                    contentDescription = null,
                    tint = colors.error,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text =
                      "Permission required: Allow \"Install unknown apps\" for VYRA Music so Android's installer can apply this verified update.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                  )
                }
              }
            }

            // Action Buttons
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              when (phase) {
                UpdateCenterPhase.DOWNLOADING -> {
                  OutlinedButton(
                    onClick = { cancelVyraUpdateDownload(context) },
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cancel Download")
                  }
                }
                UpdateCenterPhase.READY_TO_INSTALL,
                UpdateCenterPhase.DOWNLOAD_COMPLETED -> {
                  Button(
                    onClick = startInstallFlow,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f),
                  ) {
                    Icon(
                      Icons.Rounded.InstallMobile,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (canInstallUnknownApps) "INSTALL UPDATE" else "Allow Install Permission")
                  }
                }
                UpdateCenterPhase.AVAILABLE -> {
                  Button(
                    onClick = {
                      val rel = latestRelease ?: return@Button
                      enqueueVyraUpdateDownload(context, rel, wifiOnlyEnabled)
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1.3f),
                  ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Download Update")
                  }
                  OutlinedButton(
                    onClick = { performCheck(betaChannelEnabled) },
                    shape = CircleShape,
                    modifier = Modifier.weight(0.9f),
                  ) {
                    Text("Refresh")
                  }
                }
                else -> {
                  Button(
                    onClick = { performCheck(betaChannelEnabled) },
                    enabled = phase != UpdateCenterPhase.CHECKING,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (phase == UpdateCenterPhase.CHECKING) "Checking…" else "Check for Updates")
                  }
                }
              }
            }

            if (lastCheckMs > 0L) {
              Text(
                text = "Last checked: $lastCheckedFormatted",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
              )
            }
          }
        }
      }

      // 2. ORGANIZED RELEASE NOTES
      latestRelease?.let { rel ->
        val sections = rel.notes.toSections()
        if (sections.isNotEmpty()) {
          item {
            VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Release Notes",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = colors.onSurface,
                    )
                    Text(
                      text = rel.title.ifBlank { "v${rel.versionName}" },
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                  IconButton(onClick = { onNotesExpandedChange(!notesExpanded) }) {
                    Icon(
                      imageVector =
                        if (notesExpanded) Icons.Rounded.KeyboardArrowUp
                        else Icons.Rounded.KeyboardArrowDown,
                      contentDescription = "Toggle release notes",
                    )
                  }
                }

                AnimatedVisibility(visible = notesExpanded) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    sections.forEach { (categoryTitle, items) ->
                      val catIcon =
                        when (categoryTitle) {
                          "New Features" -> Icons.Rounded.AutoAwesome
                          "Improvements" -> Icons.Rounded.Tune
                          "Bug Fixes" -> Icons.Rounded.BugReport
                          "Performance" -> Icons.Rounded.Speed
                          else -> Icons.Rounded.SystemUpdate
                        }
                      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          Icon(
                            imageVector = catIcon,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp),
                          )
                          Text(
                            text = categoryTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                          )
                        }
                        items.forEach { line ->
                          Text(
                            text = "• $line",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(start = 22.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }

      // 3. UPDATE SETTINGS (DataStore persisted)
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Update Settings",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onSurface,
            )

            // Release Channel selector: Stable vs Beta
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Release Channel",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                  selected = !betaChannelEnabled,
                  onClick = {
                    if (betaChannelEnabled) {
                      onBetaChannelChange(false)
                      saveBetaUpdatesSetting(context, false)
                      performCheck(false)
                    }
                  },
                  label = { Text("Stable Releases") },
                )
                FilterChip(
                  selected = betaChannelEnabled,
                  onClick = {
                    if (!betaChannelEnabled) {
                      onBetaChannelChange(true)
                      saveBetaUpdatesSetting(context, true)
                      performCheck(true)
                    }
                  },
                  label = { Text("Beta Releases") },
                )
              }
            }

            HorizontalDivider(color = colors.outline.copy(alpha = 0.14f))

            UpdateToggleRow(
              icon = Icons.Rounded.Refresh,
              title = "Automatically check for updates",
              subtitle = "Check GitHub Releases periodically when VYRA starts",
              checked = autoCheckEnabled,
              onCheckedChange = {
                onAutoCheckChange(it)
                saveAutoUpdateCheckSetting(context, it)
              },
            )

            UpdateToggleRow(
              icon = Icons.Rounded.Notifications,
              title = "Update notifications",
              subtitle = "Notify once when a newer compatible release is published",
              checked = notificationsEnabled,
              onCheckedChange = {
                onNotificationsChange(it)
                saveUpdateNotificationsSetting(context, it)
              },
            )

            UpdateToggleRow(
              icon = Icons.Rounded.Wifi,
              title = "Download over Wi-Fi only",
              subtitle = "Wait for an unmetered connection before downloading APKs",
              checked = wifiOnlyEnabled,
              onCheckedChange = onWifiOnlyChange,
            )

            HorizontalDivider(color = colors.outline.copy(alpha = 0.14f))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = "Current Application Version",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                  color = colors.onSurface,
                )
                Text(
                  text = "v$installedVersionName (versionCode $installedVersionCode)",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
              if (cachedApkCount > 0) {
                OutlinedButton(
                  onClick = {
                    clearDownloadedApks(context)
                    readyApkFile = null
                    cachedApkCount = 0
                    if (phase == UpdateCenterPhase.READY_TO_INSTALL) {
                      phase =
                        if (latestRelease != null) UpdateCenterPhase.AVAILABLE
                        else UpdateCenterPhase.UP_TO_DATE
                    }
                    Toast.makeText(context, "Cleared downloaded update APK", Toast.LENGTH_SHORT)
                      .show()
                  },
                  shape = CircleShape,
                ) {
                  Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(4.dp))
                  Text("Clear APK")
                }
              }
            }
          }
        }
      }

      // 4. OFFICIAL LINKS
      item {
        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Official Links",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onSurface,
            )
            Text(
              text = "All updates are downloaded exclusively from GitHub Releases. Update checks run on launch (6-hour cache) and manually here.",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
            )
            val links =
              listOf(
                Triple(
                  "Official GitHub Repository",
                  "${VyraUpdateConfig.owner}/${VyraUpdateConfig.repository}",
                  VyraUpdateConfig.repoHtmlUrl,
                ),
                Triple(
                  "Download Latest Version",
                  "github.com/${VyraUpdateConfig.owner}/${VyraUpdateConfig.repository}/releases/latest",
                  "${VyraUpdateConfig.releasesHtmlUrl}/latest",
                ),
                Triple(
                  "View Release Notes",
                  latestRelease?.tagName?.let { "Release $it" } ?: "All GitHub Releases",
                  latestRelease?.htmlUrl ?: VyraUpdateConfig.releasesHtmlUrl,
                ),
                Triple(
                  "Report a Bug",
                  "Open an issue on GitHub",
                  "${VyraUpdateConfig.repoHtmlUrl}/issues/new",
                ),
                Triple(
                  "Contact Developer",
                  "github.com/${VyraUpdateConfig.owner}",
                  "https://github.com/${VyraUpdateConfig.owner}",
                ),
              )
            links.forEachIndexed { idx, (label, sub, url) ->
              if (idx > 0) HorizontalDivider(color = colors.outline.copy(alpha = 0.12f))
              androidx.compose.material3.Surface(
                onClick = {
                  runCatching { uriHandler.openUri(url) }.onFailure {
                    Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
                  }
                },
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = label,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.Medium,
                      color = colors.onSurface,
                    )
                    Text(
                      text = sub,
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = "Open",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MetadataColumn(label: String, value: String) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun UpdateToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.primary,
      modifier = Modifier.size(20.dp),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
