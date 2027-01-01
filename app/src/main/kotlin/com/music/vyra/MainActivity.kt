package vyra.music.nikk21
import com.vyra.music.BuildConfig
import com.vyra.music.R

import android.Manifest
import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import vyra.music.nikk21.ui.component.cyberpunkScanlines
import vyra.music.nikk21.ui.theme.cyberpunk
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastAny
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.util.Consumer
import androidx.core.view.WindowCompat
import androidx.datastore.preferences.core.edit
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.toBitmap
import com.music.vyra.utils.HapticType
import com.music.vyra.utils.rememberHapticHelper
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import com.valentinilk.shimmer.LocalShimmerTheme
import dagger.hilt.android.AndroidEntryPoint
import vyra.music.nikk21.ai.AiRecommendationHelper
import vyra.music.nikk21.constants.*
import vyra.music.nikk21.constants.AiRecommendationsKey
import vyra.music.nikk21.constants.AlbumArtThemeRecoloringKey
import vyra.music.nikk21.constants.AppBarHeight
import vyra.music.nikk21.constants.AppLanguageKey
import vyra.music.nikk21.constants.CollapseNavBarOnScrollKey
import vyra.music.nikk21.constants.DarkModeKey
import vyra.music.nikk21.constants.DefaultOpenTabKey
import vyra.music.nikk21.constants.DisableScreenshotKey
import vyra.music.nikk21.constants.EnableHighRefreshRateKey
import vyra.music.nikk21.constants.FloatingToolbarBottomPadding
import vyra.music.nikk21.constants.FloatingToolbarHorizontalPadding
import vyra.music.nikk21.constants.IsMonochromeThemeKey
import vyra.music.nikk21.constants.LastAiRecommendationUpdateDayKey
import vyra.music.nikk21.constants.LaunchIntroKey
import vyra.music.nikk21.constants.LiquidGlassBlurRadiusKey
import vyra.music.nikk21.constants.LiquidGlassChromaticAberrationKey
import vyra.music.nikk21.constants.LiquidGlassDepthEffectKey
import vyra.music.nikk21.constants.LiquidGlassGlobalEnabledKey
import vyra.music.nikk21.constants.LiquidGlassLensAmountKey
import vyra.music.nikk21.constants.LiquidGlassLensHeightKey
import vyra.music.nikk21.constants.LiquidGlassMiniPlayerEnabledKey
import vyra.music.nikk21.constants.LiquidGlassNavBarEnabledKey
import vyra.music.nikk21.constants.LiquidGlassPlayerEnabledKey
import vyra.music.nikk21.constants.LiquidGlassSurfaceOpacityKey
import vyra.music.nikk21.constants.LiquidGlassSurfaceTintColorKey
import vyra.music.nikk21.constants.LiquidGlassTextColorKey
import vyra.music.nikk21.constants.LiquidGlassVibrancyKey
import vyra.music.nikk21.constants.ListenTogetherInTopBarKey
import vyra.music.nikk21.constants.ListenTogetherUsernameKey
import vyra.music.nikk21.constants.MiniPlayerBottomSpacing
import vyra.music.nikk21.constants.MiniPlayerHeight
import vyra.music.nikk21.constants.MusicFlowEnabledKey
import vyra.music.nikk21.constants.NavigationBarAnimationSpec
import vyra.music.nikk21.constants.NavigationBarHeight
import vyra.music.nikk21.constants.PauseListenHistoryKey
import vyra.music.nikk21.constants.PauseSearchHistoryKey
import vyra.music.nikk21.constants.PureBlackKey
import vyra.music.nikk21.constants.SYSTEM_DEFAULT
import vyra.music.nikk21.constants.SelectedThemeColorKey
import vyra.music.nikk21.constants.StopMusicOnTaskClearKey
import vyra.music.nikk21.constants.UseFloatingNavBarKey
import vyra.music.nikk21.constants.UseNewMiniPlayerDesignKey
import vyra.music.nikk21.db.MusicDatabase
import vyra.music.nikk21.db.entities.SearchHistory
import vyra.music.nikk21.echomusic.AudioDeviceBottomSheet
import vyra.music.nikk21.echomusic.UpdateNotificationHelper
import vyra.music.nikk21.echomusic.updater.getAutoUpdateCheckSetting
import vyra.music.nikk21.echomusic.updater.getUpdateNotificationsSetting
import vyra.music.nikk21.echomusic.updater.saveUpdateAvailableState
import vyra.music.nikk21.extensions.toEnum
import vyra.music.nikk21.models.toMediaMetadata
import vyra.music.nikk21.playback.DownloadUtil
import vyra.music.nikk21.playback.MusicService
import vyra.music.nikk21.playback.MusicService.MusicBinder
import vyra.music.nikk21.playback.PlayerConnection
import vyra.music.nikk21.playback.queues.ListQueue
import vyra.music.nikk21.playback.queues.YouTubeQueue
import vyra.music.nikk21.ui.component.*
import vyra.music.nikk21.ui.component.AppFloatingNavBar
import vyra.music.nikk21.ui.component.GlassEffectConfig
import vyra.music.nikk21.ui.component.LaunchIntro
import vyra.music.nikk21.ui.component.LocalAppBackdrop
import vyra.music.nikk21.ui.component.LocalGlassEffectConfig
import vyra.music.nikk21.ui.component.RingtoneProgressDialog
import vyra.music.nikk21.ui.component.RingtoneTrimmerDialog
import vyra.music.nikk21.ui.component.backdrop.backdrops.layerBackdrop
import vyra.music.nikk21.ui.component.backdrop.backdrops.rememberLayerBackdrop
import vyra.music.nikk21.ui.component.floatingtabbar.rememberFloatingTabBarScrollConnection
import vyra.music.nikk21.ui.component.shimmer.getShimmerTheme
import vyra.music.nikk21.ui.menu.YouTubeSongMenu
import vyra.music.nikk21.ui.player.BottomSheetPlayer
import vyra.music.nikk21.ui.screens.Screens
import vyra.music.nikk21.ui.screens.SettingDialoge
import vyra.music.nikk21.ui.screens.WelcomeDialog
import vyra.music.nikk21.ui.screens.navigationBuilder
import vyra.music.nikk21.ui.screens.settings.DarkMode
import vyra.music.nikk21.ui.screens.settings.NavigationTab
import vyra.music.nikk21.ui.screens.settings.RingtoneViewModel
import vyra.music.nikk21.ui.theme.ColorSaver
import vyra.music.nikk21.ui.theme.DefaultThemeColor
import vyra.music.nikk21.ui.theme.NothingRed
import vyra.music.nikk21.ui.theme.NothingTextStyles
import vyra.music.nikk21.ui.theme.echomusicTheme
import vyra.music.nikk21.ui.theme.nothing
import vyra.music.nikk21.ui.utils.appBarScrollBehavior
import vyra.music.nikk21.ui.utils.resetHeightOffset
import vyra.music.nikk21.utils.SyncUtils
import vyra.music.nikk21.utils.dataStore
import vyra.music.nikk21.utils.get
import vyra.music.nikk21.utils.onlinePlaylistRoute
import vyra.music.nikk21.utils.rememberEnumPreference
import vyra.music.nikk21.utils.rememberPreference
import vyra.music.nikk21.utils.reportException
import vyra.music.nikk21.utils.setAppLocale
import vyra.music.nikk21.utils.validOnlinePlaylistId
import vyra.music.nikk21.viewmodels.HomeViewModel
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.OnParticleSystemUpdateListener
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import timber.log.Timber

val EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)

@Suppress("DEPRECATION", "ASSIGNED_BUT_NEVER_ACCESSED_VARIABLE")
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  companion object {
    private const val EXTRA_VOICE_REQUEST_HANDLED = "echo.music.voice_request_handled"
    const val ACTION_SEARCH = "vyra.music.nikk21.action.SEARCH"
    const val ACTION_LIBRARY = "vyra.music.nikk21.action.LIBRARY"
    const val ACTION_RECOGNITION = "vyra.music.nikk21.action.RECOGNITION"
    const val ACTION_NOW_PLAYING = "vyra.music.nikk21.action.NOW_PLAYING"
    const val ACTION_QUEUE = "vyra.music.nikk21.action.QUEUE"
    const val ACTION_OUTPUT_SWITCHER = "vyra.music.nikk21.action.OUTPUT_SWITCHER"
    const val ACTION_SONG_OPTIONS = "vyra.music.nikk21.action.SONG_OPTIONS"
    const val ACTION_LYRICS = "vyra.music.nikk21.action.LYRICS"
    const val ACTION_MEDIA_OUTPUT = "com.android.settings.panel.action.MEDIA_OUTPUT"
    const val EXTRA_MEDIA_OUTPUT_PACKAGE_NAME = "com.android.settings.panel.extra.PACKAGE_NAME"
    const val EXTRA_AUTO_START_RECOGNITION = "auto_start_recognition"
  }

  @Inject lateinit var database: MusicDatabase
  @Inject lateinit var localTasteEngine: vyra.music.nikk21.generate.LocalTasteEngine

  @Inject lateinit var downloadUtil: DownloadUtil

  @Inject lateinit var syncUtils: SyncUtils

  @Inject
  lateinit var listenTogetherManager: vyra.music.nikk21.listentogether.ListenTogetherManager
  private lateinit var navController: NavHostController
  private var pendingIntent: Intent? = null

  private var playerConnection by mutableStateOf<PlayerConnection?>(null)

  /** Shows and hides the launch intro; set in onCreate. */
  private var launchIntroState = MutableTransitionState(false)

  /**
   * Whether the launch intro is on screen, also while it fades out. Startup dialogs and prompts
   * wait until it is false.
   */
  private val launchIntroShowing: Boolean
    get() = launchIntroState.currentState || launchIntroState.targetState

  /** Voice requests seen so far; only the latest one may start playback. */
  private var voiceRequestCount = 0

  private val serviceConnection =
    object : ServiceConnection {
      override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
        if (service is MusicBinder) {
          try {
            playerConnection =
              PlayerConnection(this@MainActivity, service, database, lifecycleScope)
            Timber.tag("MainActivity").d("PlayerConnection created successfully")

            listenTogetherManager.setPlayerConnection(playerConnection)
          } catch (e: Exception) {
            Timber.tag("MainActivity").e(e, "Failed to create PlayerConnection")

            lifecycleScope.launch {
              delay(500)
              try {
                playerConnection =
                  PlayerConnection(this@MainActivity, service, database, lifecycleScope)
                listenTogetherManager.setPlayerConnection(playerConnection)
              } catch (e2: Exception) {
                Timber.tag("MainActivity").e(e2, "Failed to create PlayerConnection on retry")
              }
            }
          }
        }
      }

      override fun onServiceDisconnected(name: ComponentName?) {

        listenTogetherManager.setPlayerConnection(null)
        playerConnection?.dispose()
        playerConnection = null
      }
    }

  override fun onStart() {
    super.onStart()

    if (!launchIntroShowing) requestNotificationPermission()

    bindService(Intent(this, MusicService::class.java), serviceConnection, BIND_AUTO_CREATE)
  }

  private fun requestNotificationPermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
          PackageManager.PERMISSION_GRANTED
      ) {
        ActivityCompat.requestPermissions(
          this,
          arrayOf(Manifest.permission.POST_NOTIFICATIONS),
          1000,
        )
      }
    }
  }

  /**
   * The intro plays only when the app is opened from its launcher icon, not from a link, widget,
   * shortcut or notification, and not when the system's animations are turned off.
   */
  private fun shouldPlayLaunchIntro(intent: Intent?): Boolean {
    if (
      intent == null ||
        intent.action != Intent.ACTION_MAIN ||
        !intent.hasCategory(Intent.CATEGORY_LAUNCHER)
    ) {
      return false
    }
    if (!dataStore.get(LaunchIntroKey, true)) return false
    val animatorScale =
      android.provider.Settings.Global.getFloat(
        contentResolver,
        android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      )
    return animatorScale > 0f
  }

  private fun onLaunchIntroGone() {
    // When the app was left during the intro, onStart asks once it is back.
    if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) requestNotificationPermission()
  }

  override fun onStop() {
    unbindService(serviceConnection)
    super.onStop()
  }

  override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
    com.dpi.DensityScaler.onConfigurationChanged(this, newConfig)
    super.onConfigurationChanged(newConfig)
  }

  override fun onDestroy() {
    super.onDestroy()
    val wasPlaying = playerConnection?.isPlaying?.value == true
    listenTogetherManager.setPlayerConnection(null)
    playerConnection?.dispose()
    if (dataStore.get(StopMusicOnTaskClearKey, false) && wasPlaying && isFinishing) {
      stopService(Intent(this, MusicService::class.java))
      playerConnection = null
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    if (::navController.isInitialized) {
      handleDeepLinkIntent(intent, navController)
      handleRecognitionIntent(intent, navController)
      handleAssistantSearchIntent(intent, navController)
    } else {
      pendingIntent = intent
    }
  }

  private var isPlaying = false

  override fun startForegroundService(service: Intent): android.content.ComponentName? {
    return try {
      super.startForegroundService(service)
    } catch (e: Exception) {
      if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          e is android.app.ForegroundServiceStartNotAllowedException
      ) {
        Timber.e(e, "Suppressed ForegroundServiceStartNotAllowedException in MainActivity")
        null
      } else {
        throw e
      }
    }
  }

  @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    super.onCreate(savedInstanceState)

    try {
      startService(Intent(this, vyra.music.nikk21.playback.MusicService::class.java))
    } catch (e: Exception) {
      timber.log.Timber.e(e, "Failed to pre-start MusicService for warmup")
    }

    window.decorView.layoutDirection = View.LAYOUT_DIRECTION_LTR
    WindowCompat.setDecorFitsSystemWindows(window, false)

    listenTogetherManager.initialize()

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      val locale =
        dataStore[AppLanguageKey]
          ?.takeUnless { it == SYSTEM_DEFAULT }
          ?.let { Locale.forLanguageTag(it) } ?: Locale.getDefault()
      setAppLocale(this, locale)
    }

    if (java.io.File(filesDir, "clear_export_state").exists()) {
      lifecycleScope.launch(Dispatchers.IO) {
        dataStore.edit { preferences ->
          preferences.remove(vyra.music.nikk21.constants.ExportingSongIdsKey)
          preferences.remove(vyra.music.nikk21.constants.ExportedSongIdsKey)
          preferences.remove(vyra.music.nikk21.constants.ExportProgressKey)
        }
        java.io.File(filesDir, "clear_export_state").delete()
      }
    }

    lifecycleScope.launch(Dispatchers.IO) {
      dataStore.data
        .map {
          (try {
            it[DisableScreenshotKey]
          } catch (e: Exception) {
            null
          }) ?: false
        }
        .distinctUntilChanged()
        .collectLatest { secure ->
          withContext(Dispatchers.Main) {
            if (secure) {
              window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE,
              )
            } else {
              window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
          }
        }
    }

    lifecycleScope.launch(Dispatchers.IO) {
      val aiRecommendationsEnabled =
        dataStore.data.map { it[AiRecommendationsKey] ?: false }.first()
      if (aiRecommendationsEnabled) {
        val lastUpdate = dataStore.data.map { it[LastAiRecommendationUpdateDayKey] ?: 0L }.first()
        val currentDay = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
        if (lastUpdate != currentDay) {
          dataStore.edit { it[LastAiRecommendationUpdateDayKey] = currentDay }
          AiRecommendationHelper.generateRecommendations(this@MainActivity)
        }
      }

      dataStore.data
        .map {
          (try {
            it[AiRecommendationsKey]
          } catch (e: Exception) {
            null
          }) ?: false
        }
        .distinctUntilChanged()
        .collectLatest { enabled ->
          try {
            val workManager = androidx.work.WorkManager.getInstance(this@MainActivity)
            if (enabled) {
              val request =
                androidx.work
                  .PeriodicWorkRequestBuilder<vyra.music.nikk21.ai.AiRecommendationWorker>(
                    1,
                    java.util.concurrent.TimeUnit.DAYS,
                  )
                  .setConstraints(
                    androidx.work.Constraints.Builder()
                      .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                      .build(),
                  )
                  .build()
              workManager.enqueueUniquePeriodicWork(
                "AiRecommendationWorker",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                request,
              )
            } else {
              workManager.cancelUniqueWork("AiRecommendationWorker")
            }
          } catch (e: Exception) {
            Timber.e(e, "Failed to update AiRecommendationWorker schedule")
          }
        }
    }

    val playLaunchIntro = savedInstanceState == null && shouldPlayLaunchIntro(intent)
    launchIntroState = MutableTransitionState(playLaunchIntro)

    setContent {
      Box(modifier = Modifier.fillMaxSize()) {
        echomusicApp(
          playerConnection = playerConnection,
          database = database,
          downloadUtil = downloadUtil,
          syncUtils = syncUtils,
        )
        // Over the app, which loads underneath, then fades out to show it.
        AnimatedVisibility(
          visibleState = launchIntroState,
          enter = fadeIn(),
          exit = fadeOut(animationSpec = tween(durationMillis = 300)),
        ) {
          LaunchIntro(onFinished = { launchIntroState.targetState = false })
        }
        if (playLaunchIntro) {
          LaunchedEffect(Unit) {
            snapshotFlow { launchIntroShowing }.first { !it }
            onLaunchIntroGone()
          }
        }
      }
    }
  }

  @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
  @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
  @Composable
  private fun echomusicApp(
    playerConnection: PlayerConnection?,
    database: MusicDatabase,
    downloadUtil: DownloadUtil,
    syncUtils: SyncUtils,
  ) {
    val enableAlbumArtThemeRecoloring by
      rememberPreference(AlbumArtThemeRecoloringKey, defaultValue = false)
    val isEffectivelyPlaying by
      playerConnection?.isEffectivelyPlaying?.collectAsState(initial = false)
        ?: remember { mutableStateOf(false) }
    val enableHighRefreshRate by rememberPreference(EnableHighRefreshRateKey, defaultValue = true)
    val context = LocalContext.current
    var showUpdateDialog by remember { androidx.compose.runtime.mutableStateOf(false) }
    var availableRelease by remember {
      androidx.compose.runtime.mutableStateOf<vyra.music.nikk21.echomusic.updater.VyraReleaseInfo?>(
        null,
      )
    }
    var pendingNavigateToUpdateCenter by remember {
      androidx.compose.runtime.mutableStateOf(
        intent?.getBooleanExtra(
          vyra.music.nikk21.echomusic.updater.VyraUpdateConfig.EXTRA_OPEN_UPDATE_CENTER,
          false,
        ) == true,
      )
    }
    var whatsNewInfo by remember {
      androidx.compose.runtime.mutableStateOf<vyra.music.nikk21.echomusic.updater.WhatsNewInfo?>(
        null,
      )
    }

    LaunchedEffect(Unit) {
      val currentVersion = BuildConfig.VERSION_NAME
      val lastSeenVersion =
        vyra.music.nikk21.echomusic.updater.getLastSeenChangelogVersion(context)

      if (lastSeenVersion.isEmpty() || lastSeenVersion != currentVersion) {
        // Run migrations for fresh installs and updates
        context.dataStore.edit { preferences ->
          preferences[vyra.music.nikk21.constants.ForceOpusKey] = true
          preferences[vyra.music.nikk21.constants.EnableCronetKey] = true
        }
      }

      if (lastSeenVersion.isEmpty()) {
        // Fresh install, not an update — nothing "new" to show, so mark this
        // version seen right away rather than waiting on a dialog dismissal.
        vyra.music.nikk21.echomusic.updater.saveLastSeenChangelogVersion(context, currentVersion)
      } else if (lastSeenVersion != currentVersion) {
        // Only mark the version seen once its changelog is actually shown (see
        // onDismiss below) — if the fetch fails here, retry on the next launch
        // instead of losing that version's release notes forever.
        whatsNewInfo = vyra.music.nikk21.echomusic.updater.fetchChangelogForVersion(currentVersion)
      }
    }

    LaunchedEffect(Unit) {
      val prefs = context.dataStore.data.first()
      val autoCheck =
        prefs[vyra.music.nikk21.constants.UpdateAutoCheckKey] ?: getAutoUpdateCheckSetting(context)
      if (!autoCheck) return@LaunchedEffect

      val lastCheckMs = prefs[vyra.music.nikk21.constants.UpdateLastCheckTimestampKey] ?: 0L
      val betaEnabled =
        prefs[vyra.music.nikk21.constants.UpdateBetaChannelKey]
          ?: vyra.music.nikk21.echomusic.updater.getBetaUpdatesSetting(context)
      val notificationsEnabled =
        prefs[vyra.music.nikk21.constants.UpdateNotificationsEnabledKey]
          ?: getUpdateNotificationsSetting(context)
      val dismissedVersionCode =
        prefs[vyra.music.nikk21.constants.UpdateDismissedVersionCodeKey] ?: 0L
      val notifiedVersionCode =
        prefs[vyra.music.nikk21.constants.UpdateNotifiedVersionCodeKey] ?: 0L

      val releaseToEvaluate =
        if (vyra.music.nikk21.echomusic.updater.isCheckDue(lastCheckMs)) {
          delay(2200L)
          when (
            val result =
              vyra.music.nikk21.echomusic.updater.fetchLatestVyraRelease(
                betaEnabled = betaEnabled,
                installedVersionCode = BuildConfig.VERSION_CODE.toLong(),
                installedVersionName = BuildConfig.VERSION_NAME,
              )
          ) {
            is vyra.music.nikk21.echomusic.updater.VyraUpdateCheckResult.UpdateAvailable -> {
              context.dataStore.edit { p ->
                p[vyra.music.nikk21.constants.UpdateLastCheckTimestampKey] =
                  System.currentTimeMillis()
                p[vyra.music.nikk21.constants.UpdateCachedReleaseJsonKey] = result.release.toJson()
              }
              saveUpdateAvailableState(context, true)
              result.release
            }
            is vyra.music.nikk21.echomusic.updater.VyraUpdateCheckResult.UpToDate -> {
              context.dataStore.edit { p ->
                p[vyra.music.nikk21.constants.UpdateLastCheckTimestampKey] =
                  System.currentTimeMillis()
                result.latestRelease?.let {
                  p[vyra.music.nikk21.constants.UpdateCachedReleaseJsonKey] = it.toJson()
                }
              }
              saveUpdateAvailableState(context, false)
              null
            }
            else -> {
              Log.w("UpdateCheck", "Startup GitHub update check returned: $result")
              null
            }
          }
        } else {
          // Reuse cached GitHub release metadata within the 6-hour interval
          val cached =
            prefs[vyra.music.nikk21.constants.UpdateCachedReleaseJsonKey]
              ?.let { vyra.music.nikk21.echomusic.updater.VyraReleaseInfo.fromJson(it) }
          cached?.takeIf { rel ->
            vyra.music.nikk21.echomusic.updater.evaluateReleaseCandidate(
              release = rel,
              installedVersionCode = BuildConfig.VERSION_CODE.toLong(),
              installedVersionName = BuildConfig.VERSION_NAME,
              betaEnabled = betaEnabled,
            ) is vyra.music.nikk21.echomusic.updater.VyraUpdateCheckResult.UpdateAvailable
          }
        }

      if (releaseToEvaluate != null) {
        val code = releaseToEvaluate.versionCode ?: releaseToEvaluate.versionName.hashCode().toLong()
        if (code != dismissedVersionCode) {
          availableRelease = releaseToEvaluate
          showUpdateDialog = true
        }
        if (notificationsEnabled && code != notifiedVersionCode) {
          UpdateNotificationHelper.showUpdateNotification(
            context = context,
            versionName = releaseToEvaluate.versionName,
            downloadSize = releaseToEvaluate.formattedSize,
          )
          context.dataStore.edit { p ->
            p[vyra.music.nikk21.constants.UpdateNotifiedVersionCodeKey] = code
          }
        }
      }
    }

    val HasShownBirthdayNotificationKey = remember {
      androidx.datastore.preferences.core.booleanPreferencesKey("has_shown_birthday_notification")
    }
    LaunchedEffect(Unit) {
      val today = java.time.LocalDate.now()
      if (today.month == java.time.Month.JUNE && today.dayOfMonth == 1) {
        val prefs = context.dataStore.data.first()
        val hasShown = prefs[HasShownBirthdayNotificationKey] ?: false
        if (!hasShown) {
          if (
            android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
              androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
              ) == android.content.pm.PackageManager.PERMISSION_GRANTED
          ) {

            val channelId = "birthday_channel"
            val notificationManager =
              context.getSystemService(android.app.NotificationManager::class.java)

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
              val channel =
                android.app.NotificationChannel(
                  channelId,
                  "Birthday",
                  android.app.NotificationManager.IMPORTANCE_HIGH,
                )
              notificationManager.createNotificationChannel(channel)
            }

            val bitmap =
              android.graphics.BitmapFactory.decodeResource(
                context.resources,
                R.drawable.birthday_image,
              )

            val notification =
              androidx.core.app.NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.echomusicnotification) // Use correct transparent echo icon
                .setContentTitle("Happy Birthday nikki!")
                .setContentText("Today is the developer's birthday!")
                .setLargeIcon(bitmap)
                .setStyle(
                  androidx.core.app.NotificationCompat.BigPictureStyle()
                    .bigPicture(bitmap)
                    .bigLargeIcon(null as android.graphics.Bitmap?),
                )
                .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()

            notificationManager.notify(1014, notification)

            context.dataStore.edit { preferences ->
              preferences[HasShownBirthdayNotificationKey] = true
            }
          }
        }
      }
    }

    LaunchedEffect(enableHighRefreshRate) {
      val window = this@MainActivity.window
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val layoutParams = window.attributes
        if (enableHighRefreshRate) {
          layoutParams.preferredDisplayModeId = 0
        } else {
          val modes = window.windowManager.defaultDisplay.supportedModes
          val mode60 =
            modes.firstOrNull { kotlin.math.abs(it.refreshRate - 60f) < 1f }
              ?: modes.minByOrNull { kotlin.math.abs(it.refreshRate - 60f) }

          if (mode60 != null) {
            layoutParams.preferredDisplayModeId = mode60.modeId
          }
        }
        window.attributes = layoutParams
      } else {
        val params = window.attributes
        if (enableHighRefreshRate) {
          params.preferredRefreshRate = 0f
        } else {
          params.preferredRefreshRate = 60f
        }
        window.attributes = params
      }
    }

    val darkTheme by rememberEnumPreference(DarkModeKey, defaultValue = DarkMode.AUTO)
    val isSystemInDarkTheme = isSystemInDarkTheme()
    val useDarkTheme =
      remember(darkTheme, isSystemInDarkTheme) {
        if (darkTheme == DarkMode.AUTO) isSystemInDarkTheme else darkTheme == DarkMode.ON
      }

    val vyraPresetId by
      rememberPreference(
        vyra.music.nikk21.constants.VyraThemePresetKey,
        vyra.music.nikk21.ui.theme.VyraThemePresets.MidnightBlack.id,
      )
    val vyraDynamicModeId by
      rememberPreference(
        vyra.music.nikk21.constants.VyraDynamicColorModeKey,
        vyra.music.nikk21.ui.theme.VyraDynamicColorMode.FIXED.id,
      )
    val vyraModeId by
      rememberPreference(
        vyra.music.nikk21.constants.VyraInterfaceModeKey,
        vyra.music.nikk21.ui.theme.VyraInterfaceMode.CLASSIC.id,
      )
    val activeVyraPreset =
      remember(vyraPresetId) { vyra.music.nikk21.ui.theme.VyraThemePresets.findById(vyraPresetId) }
    val activeDynamicMode =
      remember(vyraDynamicModeId, enableAlbumArtThemeRecoloring) {
        val parsed = vyra.music.nikk21.ui.theme.VyraDynamicColorMode.fromId(vyraDynamicModeId)
        if (parsed == vyra.music.nikk21.ui.theme.VyraDynamicColorMode.FIXED && enableAlbumArtThemeRecoloring) {
          vyra.music.nikk21.ui.theme.VyraDynamicColorMode.ALBUM_ART
        } else {
          parsed
        }
      }
    val pureBlackEnabled by rememberPreference(PureBlackKey, defaultValue = false)
    val isNothingTheme by rememberPreference(IsNothingThemeKey, defaultValue = false)
    val isCyberpunkTheme by
      rememberPreference(
        vyra.music.nikk21.constants.IsCyberpunkThemeKey,
        defaultValue = false,
      )
    val isIosTheme by rememberPreference(IsIosThemeKey, defaultValue = false)
    val vyraAnimationsEnabled by
      rememberPreference(vyra.music.nikk21.constants.VyraAnimationsEnabledKey, defaultValue = true)
    val vyraAnimationSpeed by
      rememberPreference(vyra.music.nikk21.constants.VyraAnimationSpeedKey, defaultValue = 1f)
    val vyraAnimationLevelId by
      rememberPreference(
        vyra.music.nikk21.constants.VyraAnimationLevelKey,
        defaultValue = vyra.music.nikk21.ui.theme.VyraAnimationLevel.BALANCED.id,
      )
    val vyraReducedMotion by
      rememberPreference(vyra.music.nikk21.constants.VyraReducedMotionKey, defaultValue = false)
    val systemAnimatorScale =
      remember(this@MainActivity) {
        runCatching {
            android.provider.Settings.Global.getFloat(
              contentResolver,
              android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
              1f,
            )
          }
          .getOrDefault(1f)
      }
    val navMotionState =
      remember(
        activeVyraPreset,
        vyraModeId,
        vyraAnimationsEnabled,
        vyraAnimationSpeed,
        vyraAnimationLevelId,
        vyraReducedMotion,
        systemAnimatorScale,
      ) {
        vyra.music.nikk21.ui.theme.VyraThemeRuntimeState(
          preset = activeVyraPreset,
          interfaceMode = vyra.music.nikk21.ui.theme.VyraInterfaceMode.fromId(vyraModeId),
          animationsEnabled = vyraAnimationsEnabled,
          animationSpeed = vyraAnimationSpeed,
          animationLevel =
            vyra.music.nikk21.ui.theme.VyraAnimationLevel.fromId(vyraAnimationLevelId),
          reducedMotion = vyraReducedMotion || systemAnimatorScale <= 0f,
        )
      }
    val effectiveDarkTheme =
      remember(activeVyraPreset, vyraModeId, isCyberpunkTheme, darkTheme, useDarkTheme) {
        when {
          isCyberpunkTheme -> useDarkTheme
          vyraModeId == vyra.music.nikk21.ui.theme.VyraInterfaceMode.AMOLED.id -> true
          darkTheme == DarkMode.AUTO -> useDarkTheme
          else -> darkTheme == DarkMode.ON
        }
      }

    LaunchedEffect(effectiveDarkTheme) { setSystemBarAppearance(effectiveDarkTheme) }
    val pureBlack =
      remember(pureBlackEnabled, effectiveDarkTheme, isNothingTheme, isCyberpunkTheme, vyraModeId) {
        (pureBlackEnabled ||
          isNothingTheme ||
          isCyberpunkTheme ||
          vyraModeId == vyra.music.nikk21.ui.theme.VyraInterfaceMode.AMOLED.id) &&
          effectiveDarkTheme
      }
    val isMonochrome by rememberPreference(IsMonochromeThemeKey, defaultValue = false)

    val (selectedThemeColorInt) =
      rememberPreference(SelectedThemeColorKey, defaultValue = DefaultThemeColor.toArgb())
    val selectedThemeColor = Color(selectedThemeColorInt)

    var themeColor by
      rememberSaveable(stateSaver = ColorSaver) { mutableStateOf(selectedThemeColor) }

    LaunchedEffect(
      playerConnection,
      activeDynamicMode,
      selectedThemeColor,
      activeVyraPreset,
    ) {
      val connection = playerConnection
      if (
        activeDynamicMode != vyra.music.nikk21.ui.theme.VyraDynamicColorMode.ALBUM_ART ||
          connection == null
      ) {
        themeColor =
          if (activeDynamicMode == vyra.music.nikk21.ui.theme.VyraDynamicColorMode.CUSTOM) {
            selectedThemeColor
          } else {
            DefaultThemeColor
          }
        return@LaunchedEffect
      }

      connection.service.currentMediaMetadata.collectLatest { song ->
        val artworkThemeColor =
          if (song?.thumbnailUrl != null) {
            try {
              withContext(Dispatchers.IO) {
                val result =
                  imageLoader.execute(
                    ImageRequest.Builder(this@MainActivity)
                      .data(song.thumbnailUrl)
                      .allowHardware(false)
                      .memoryCachePolicy(CachePolicy.ENABLED)
                      .diskCachePolicy(CachePolicy.ENABLED)
                      .networkCachePolicy(CachePolicy.ENABLED)
                      .crossfade(false)
                      .build(),
                  )
                result.image?.toBitmap()?.let { bmp ->
                  vyra.music.nikk21.ui.theme.VyraDynamicColorEngine.extractCached(song.id, bmp)
                    .firstOrNull()
                }
              }
            } catch (e: CancellationException) {
              throw e
            } catch (e: Exception) {
              null
            }
          } else {
            null
          }

        themeColor = artworkThemeColor ?: DefaultThemeColor
      }
    }

    echomusicTheme(
      darkTheme = effectiveDarkTheme,
      pureBlack = pureBlack,
      isMonochrome = isMonochrome,
      isNothingTheme = isNothingTheme,
      isCyberpunkTheme = isCyberpunkTheme,
      isIosTheme = isIosTheme,
      themeColor = themeColor,
    ) {
      val hapticHelper = rememberHapticHelper()

      // Dialogs wait for the launch intro so they don't open on top of it.
      if (!launchIntroShowing) {
        val pendingRelease = availableRelease
        if (showUpdateDialog && pendingRelease != null) {
          val wifiOnly by rememberPreference(
            vyra.music.nikk21.constants.UpdateWifiOnlyKey,
            defaultValue = false,
          )
          vyra.music.nikk21.echomusic.component.UpdateAvailableDialog(
            release = pendingRelease,
            onUpdateNow = {
              showUpdateDialog = false
              vyra.music.nikk21.echomusic.updater.downloadmanager.enqueueVyraUpdateDownload(
                context = context,
                release = pendingRelease,
                wifiOnly = wifiOnly,
              )
              pendingNavigateToUpdateCenter = true
            },
            onViewReleaseNotes = {
              showUpdateDialog = false
              pendingNavigateToUpdateCenter = true
            },
            onLater = {
              showUpdateDialog = false
              val code =
                pendingRelease.versionCode ?: pendingRelease.versionName.hashCode().toLong()
              lifecycleScope.launch {
                context.dataStore.edit { p ->
                  p[vyra.music.nikk21.constants.UpdateDismissedVersionCodeKey] = code
                }
              }
            },
          )
        } else {
          whatsNewInfo?.let { info ->
            vyra.music.nikk21.echomusic.updater.WhatsNewDialog(
              version = BuildConfig.VERSION_NAME,
              info = info,
              onDismiss = {
                vyra.music.nikk21.echomusic.updater.saveLastSeenChangelogVersion(
                  context,
                  BuildConfig.VERSION_NAME,
                )
                whatsNewInfo = null
              },
            )
          }
        }
      }
      val nothingTokens = MaterialTheme.nothing
      val cyberTokens = MaterialTheme.cyberpunk
      val scanlineModifier = if (isCyberpunkTheme) Modifier.cyberpunkScanlines() else Modifier
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxSize()
            .background(
              when {
                isCyberpunkTheme -> cyberTokens.canvas
                isNothingTheme -> nothingTokens.canvas
                pureBlack -> Color.Black
                else -> MaterialTheme.colorScheme.background
              },
            )
            .then(scanlineModifier)
            .pointerInput(hapticHelper) {
              if (hapticHelper.masterEnabled && hapticHelper.clickEnabled) {
                awaitPointerEventScope {
                  while (true) {
                    val event =
                      awaitPointerEvent(androidx.compose.ui.input.pointer.PointerEventPass.Initial)
                    if (event.changes.any { it.changedToDown() }) {
                      hapticHelper.performHaptic(HapticType.CLICK)
                    }
                  }
                }
              }
            },
      ) {
        if (!isCyberpunkTheme && !pureBlack) {
          vyra.music.nikk21.ui.component.VyraThemedBackground(modifier = Modifier.matchParentSize()) {}
        }
        val focusManager = LocalFocusManager.current
        val density = LocalDensity.current
        val configuration = LocalWindowInfo.current
        val cutoutInsets = WindowInsets.displayCutout
        val windowsInsets = WindowInsets.systemBars
        val bottomInset = with(density) { windowsInsets.getBottom(density).toDp() }
        val bottomInsetDp = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding()

        val navController = rememberNavController()
        val blockedArtists by
          dataStore.data
            .map { it[BlockedArtistsKey] ?: emptySet() }
            .collectAsState(initial = emptySet())
        LaunchedEffect(blockedArtists) {
          com.music.innertube.YouTube.blockedArtists = blockedArtists
        }
        val dislikedSongs by
          dataStore.data
            .map { it[DislikedSongsKey] ?: emptySet() }
            .collectAsState(initial = emptySet())
        LaunchedEffect(dislikedSongs) {
          com.music.innertube.YouTube.dislikedSongs = dislikedSongs
        }
        val homeViewModel: HomeViewModel = hiltViewModel()
        val accountImageUrl by homeViewModel.accountImageUrl.collectAsState()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        LaunchedEffect(pendingNavigateToUpdateCenter) {
          if (pendingNavigateToUpdateCenter) {
            pendingNavigateToUpdateCenter = false
            navController.navigate("settings/update") { launchSingleTop = true }
          }
        }
        val onRailSearchLongClick: () -> Unit =
          remember(navController) {
            {} // User requested to disable opening the recognize music page on long press
          }

        val (previousTab, setPreviousTab) = rememberSaveable { mutableStateOf("home") }

        val (listenTogetherInTopBar) =
          rememberPreference(ListenTogetherInTopBarKey, defaultValue = true)
        val navigationItems = remember { Screens.MainScreens }
        val (useNewMiniPlayerDesign) =
          rememberPreference(UseNewMiniPlayerDesignKey, defaultValue = true)
        val (musicFlowEnabled) = rememberPreference(MusicFlowEnabledKey, defaultValue = true)
        val defaultOpenTab = remember {
          dataStore[DefaultOpenTabKey].toEnum(defaultValue = NavigationTab.HOME)
        }
        val tabOpenedFromShortcut = remember {
          when (intent?.action) {
            ACTION_SEARCH -> NavigationTab.LIBRARY
            ACTION_LIBRARY -> NavigationTab.SEARCH
            else -> null
          }
        }

        val topLevelScreens = remember {
          listOf(
            Screens.Home.route,
            Screens.Discover.route,
            Screens.Search.route,
            Screens.Library.route,
            Screens.Profile.route,
            "settings",
          )
        }

        val (query, onQueryChange) =
          rememberSaveable(stateSaver = TextFieldValue.Saver) { mutableStateOf(TextFieldValue()) }

        val onSearch: (String) -> Unit = remember {
          { searchQuery ->
            if (searchQuery.isNotEmpty()) {
              navController.navigate("search/${URLEncoder.encode(searchQuery, "UTF-8")}")

              if (dataStore[PauseSearchHistoryKey] != true) {
                lifecycleScope.launch(Dispatchers.IO) {
                  database.query { insert(SearchHistory(query = searchQuery)) }
                }
              }
            }
          }
        }

        val currentRoute by remember { derivedStateOf { navBackStackEntry?.destination?.route } }

        val inSearchScreen by remember {
          derivedStateOf { currentRoute?.startsWith("search/") == true }
        }
        val navigationItemRoutes =
          remember(navigationItems) { navigationItems.map { it.route }.toSet() }

        val shouldShowNavigationBar =
          remember(currentRoute, navigationItemRoutes) {
            currentRoute == null ||
              navigationItemRoutes.contains(currentRoute) ||
              currentRoute!!.startsWith("search/") ||
              currentRoute!!.startsWith("album/") ||
              currentRoute!!.startsWith("online_playlist/") ||
              currentRoute!!.startsWith("local_playlist/") ||
              currentRoute!!.startsWith("spotify_playlist/") ||
              currentRoute!!.startsWith("auto_playlist/") ||
              currentRoute!!.startsWith("cache_playlist/") ||
              currentRoute!!.startsWith("top_playlist/") ||
              currentRoute!!.startsWith("bottom_playlist/") ||
              currentRoute!!.startsWith("artist/")
          }

        // Unified floating pill navigation toolbar across both portrait and landscape views
        val showRail = false

        val navPadding =
          if (shouldShowNavigationBar && !showRail) {
            NavigationBarHeight + FloatingToolbarBottomPadding
          } else {
            0.dp
          }

        val navigationBarHeight by
          animateDpAsState(
            targetValue = if (shouldShowNavigationBar && !showRail) NavigationBarHeight else 0.dp,
            animationSpec = NavigationBarAnimationSpec,
            label = "navBarHeight",
          )

        val (useFloatingNavBar) = rememberPreference(UseFloatingNavBarKey, defaultValue = false)
        val (collapseNavBarOnScroll) =
          rememberPreference(CollapseNavBarOnScrollKey, defaultValue = true)
        val floatingNavBarScrollConnection =
          rememberFloatingTabBarScrollConnection(scrollThreshold = 40.dp)
        val isDefaultNavCollapsed =
          collapseNavBarOnScroll &&
            !useFloatingNavBar &&
            !showRail &&
            shouldShowNavigationBar &&
            floatingNavBarScrollConnection.isInline

        val playerBottomSheetState =
          rememberBottomSheetState(
            dismissedBound = 0.dp,
            collapsedBound =
              if (useFloatingNavBar && !showRail && shouldShowNavigationBar) {
                0.dp
              } else if (isDefaultNavCollapsed) {
                bottomInset + FloatingToolbarBottomPadding + MiniPlayerHeight
              } else {
                bottomInset +
                  (if (!showRail && shouldShowNavigationBar) navPadding else 0.dp) +
                  (if (useNewMiniPlayerDesign) MiniPlayerBottomSpacing else 0.dp) +
                  MiniPlayerHeight
              },
            expandedBound = maxHeight,
            collapsedBoundAnimationSpec =
              if (!useFloatingNavBar && !showRail && shouldShowNavigationBar) {
                androidx.compose.animation.core.spring(
                  stiffness = 500f,
                  dampingRatio = 0.9f,
                )
              } else {
                NavigationBarAnimationSpec
              },
          )

        var expandQueueRequested by remember { mutableStateOf(false) }
        var showPlayerMenuRequested by remember { mutableStateOf(false) }
        var showAudioDeviceBottomSheet by remember { mutableStateOf(false) }
        var showLyricsRequested by remember { mutableStateOf(false) }

        val handleWidgetAction: (Intent) -> Unit = remember {
          { targetIntent ->
            when (targetIntent.action) {
              ACTION_NOW_PLAYING -> {
                playerBottomSheetState.expandSoft()
              }
              ACTION_QUEUE -> {
                playerBottomSheetState.expandSoft()
                expandQueueRequested = true
              }
              ACTION_SONG_OPTIONS -> {
                playerBottomSheetState.expandSoft()
                showPlayerMenuRequested = true
              }
              ACTION_OUTPUT_SWITCHER -> {
                var launchedSystemPanel = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                  try {
                    val panelIntent =
                      Intent(ACTION_MEDIA_OUTPUT).apply {
                        putExtra(EXTRA_MEDIA_OUTPUT_PACKAGE_NAME, packageName)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                      }
                    if (packageManager.resolveActivity(panelIntent, 0) != null) {
                      startActivity(panelIntent)
                      launchedSystemPanel = true
                    }
                  } catch (_: Exception) {}
                }
                if (!launchedSystemPanel) {
                  showAudioDeviceBottomSheet = true
                }
              }
              ACTION_LYRICS -> {
                playerBottomSheetState.expandSoft()
                showLyricsRequested = true
              }
            }
          }
        }

        val onShuffleClick: (() -> Unit)? =
          remember(playerConnection, playerBottomSheetState) {
            playerConnection?.let { connection ->
              {
                if (playerBottomSheetState.isExpanded) {
                  playerBottomSheetState.collapseSoft()
                }
                connection.player.shuffleModeEnabled = !connection.player.shuffleModeEnabled
              }
            }
          }
        val shuffleEnabled by
          playerConnection?.shuffleModeEnabled?.collectAsState()
            ?: remember { mutableStateOf(false) }

        val onMusicRecognitionClick: (() -> Unit) =
          remember(navController, playerBottomSheetState) {
            {
              if (playerBottomSheetState.isExpanded) {
                playerBottomSheetState.collapseSoft()
              }
              navController.navigate("recognition") { launchSingleTop = true }
            }
          }

        val mediaMetadata by
          playerConnection?.mediaMetadata?.collectAsState() ?: remember { mutableStateOf(null) }
        val hasDockedPlayerAccessory =
          useFloatingNavBar && mediaMetadata != null && !showRail && shouldShowNavigationBar

        val playerAwareWindowInsets =
          remember(
            bottomInset,
            shouldShowNavigationBar,
            playerBottomSheetState.isDismissed,
            showRail,
            hasDockedPlayerAccessory,
          ) {
            var bottom = bottomInset
            if (shouldShowNavigationBar && !showRail) {
              bottom += NavigationBarHeight
            }
            if (!playerBottomSheetState.isDismissed || hasDockedPlayerAccessory)
              bottom += MiniPlayerHeight
            windowsInsets
              .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
              .add(WindowInsets(top = AppBarHeight, bottom = bottom))
          }
        appBarScrollBehavior(
          canScroll = {
            !inSearchScreen &&
              (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
          },
        )

        val topAppBarScrollBehavior =
          appBarScrollBehavior(
            canScroll = {
              !inSearchScreen &&
                (playerBottomSheetState.isCollapsed || playerBottomSheetState.isDismissed)
            },
          )

        LaunchedEffect(navBackStackEntry) {
          if (inSearchScreen) {
            val searchQuery =
              withContext(Dispatchers.IO) {
                val rawQuery = navBackStackEntry?.arguments?.getString("query")!!
                try {
                  URLDecoder.decode(rawQuery, "UTF-8")
                } catch (e: IllegalArgumentException) {
                  rawQuery
                }
              }
            onQueryChange(TextFieldValue(searchQuery, TextRange(searchQuery.length)))
          } else if (
            navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route }
          ) {
            onQueryChange(TextFieldValue())
          }

          if (navigationItems.fastAny { it.route == navBackStackEntry?.destination?.route }) {
            if (navigationItems.fastAny { it.route == previousTab }) {
              topAppBarScrollBehavior.state.resetHeightOffset()
            }
          }

          topAppBarScrollBehavior.state.resetHeightOffset()

          navController.currentBackStackEntry?.destination?.route?.let { setPreviousTab(it) }
        }

        LaunchedEffect(mediaMetadata) {
          if (mediaMetadata == null) {
            if (!playerBottomSheetState.isDismissed) {
              playerBottomSheetState.dismiss()
            }
          } else {
            // Restored with its player open, the activity starts to dismiss it while it has no song
            // yet. With the service already playing (started by the car) the song comes before that
            // animation is over, and the player stayed hidden for the whole session.
            if (playerBottomSheetState.isDismissedOrDismissing) {
              playerBottomSheetState.collapseSoft()
            }
          }
        }

        var shouldShowTopBar by rememberSaveable { mutableStateOf(false) }

        LaunchedEffect(navBackStackEntry, listenTogetherInTopBar) {
          val currentRoute = navBackStackEntry?.destination?.route
          val isListenTogetherScreen =
            currentRoute == Screens.ListenTogether.route ||
              currentRoute == "listen_together_from_topbar"
          shouldShowTopBar =
            currentRoute in topLevelScreens &&
              currentRoute != Screens.Home.route &&
              currentRoute != "settings" &&
              !(isListenTogetherScreen && listenTogetherInTopBar)
        }

        val coroutineScope = rememberCoroutineScope()
        var sharedSong: SongItem? by remember { mutableStateOf(null) }
        val snackbarHostState = remember { SnackbarHostState() }
        var showSettingDialoge by remember { mutableStateOf(false) }

        var showWelcomeDialog by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
          val prefs = context.dataStore.data.first()
          val lastOpened = prefs[vyra.music.nikk21.constants.LastOpenedVersionCodeKey] ?: -1
          if (lastOpened < BuildConfig.VERSION_CODE) {
            showWelcomeDialog = true
          }
        }

        LaunchedEffect(Unit) {
          val activeIntent = pendingIntent ?: intent
          if (activeIntent != null) {
            handleWidgetAction(activeIntent)
          }
          if (pendingIntent != null) {
            handleDeepLinkIntent(pendingIntent!!, navController)
            handleRecognitionIntent(pendingIntent!!, navController)
            handleAssistantSearchIntent(pendingIntent!!, navController)
            pendingIntent = null
          } else if (
            intent != null &&
              (intent.action == Intent.ACTION_VIEW || intent.action == Intent.ACTION_SEND)
          ) {
            handleDeepLinkIntent(intent, navController)
          } else if (intent != null && intent.action == ACTION_RECOGNITION) {
            handleRecognitionIntent(intent, navController)
          } else if (
            intent != null &&
              intent.action == android.provider.MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH
          ) {
            handleAssistantSearchIntent(intent, navController)
          }
        }

        DisposableEffect(Unit) {
          val listener =
            Consumer<Intent> { newIntent ->
              handleWidgetAction(newIntent)
              if (
                newIntent.getBooleanExtra(
                  vyra.music.nikk21.echomusic.updater.VyraUpdateConfig.EXTRA_OPEN_UPDATE_CENTER,
                  false,
                )
              ) {
                pendingNavigateToUpdateCenter = true
              }
              if (
                newIntent.action == Intent.ACTION_VIEW || newIntent.action == Intent.ACTION_SEND
              ) {
                handleDeepLinkIntent(newIntent, navController)
              } else if (newIntent.action == ACTION_RECOGNITION) {
                handleRecognitionIntent(newIntent, navController)
              } else if (
                newIntent.action == android.provider.MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH
              ) {
                handleAssistantSearchIntent(newIntent, navController)
              }
            }

          addOnNewIntentListener(listener)
          onDispose { removeOnNewIntentListener(listener) }
        }

        val currentTitle =
          when (navBackStackEntry?.destination?.route) {
            Screens.Home.route -> "VYRA Music"
            Screens.Search.route -> stringResource(R.string.search)
            Screens.Library.route -> stringResource(R.string.filter_library)
            Screens.ListenTogether.route -> stringResource(R.string.together)
            Screens.Podcast.route -> stringResource(R.string.podcast)
            else -> ""
          }

        val pauseListenHistory by rememberPreference(PauseListenHistoryKey, defaultValue = false)
        val eventCount by database.eventCount().collectAsState(initial = 0)
        val showHistoryButton =
          remember(pauseListenHistory, eventCount) { !(pauseListenHistory && eventCount == 0) }

        val baseBg =
          when {
            isNothingTheme -> nothingTokens.canvas
            pureBlack -> Color.Black
            else -> MaterialTheme.colorScheme.surfaceContainer
          }

        val (liquidGlassGlobalEnabled) =
          rememberPreference(LiquidGlassGlobalEnabledKey, defaultValue = false)
        val (liquidGlassVibrancy) = rememberPreference(LiquidGlassVibrancyKey, defaultValue = 1f)
        val (liquidGlassBlurRadius) =
          rememberPreference(LiquidGlassBlurRadiusKey, defaultValue = 8f)
        val (liquidGlassLensHeight) =
          rememberPreference(LiquidGlassLensHeightKey, defaultValue = 0.5f)
        val (liquidGlassLensAmount) =
          rememberPreference(LiquidGlassLensAmountKey, defaultValue = 0.5f)
        val (liquidGlassChromaticAberration) =
          rememberPreference(LiquidGlassChromaticAberrationKey, defaultValue = true)
        val (liquidGlassDepthEffect) =
          rememberPreference(LiquidGlassDepthEffectKey, defaultValue = true)
        val (liquidGlassSurfaceTintColorInt) =
          rememberPreference(LiquidGlassSurfaceTintColorKey, defaultValue = 0)
        val (liquidGlassSurfaceOpacity) =
          rememberPreference(LiquidGlassSurfaceOpacityKey, defaultValue = 0.4f)
        val (liquidGlassTextColorInt) =
          rememberPreference(LiquidGlassTextColorKey, defaultValue = 0)
        val (liquidGlassPlayerEnabled) =
          rememberPreference(LiquidGlassPlayerEnabledKey, defaultValue = true)
        val (liquidGlassMiniPlayerEnabled) =
          rememberPreference(LiquidGlassMiniPlayerEnabledKey, defaultValue = true)
        val (liquidGlassNavBarEnabled) =
          rememberPreference(LiquidGlassNavBarEnabledKey, defaultValue = true)

        val glassEffectConfig =
          remember(
            isNothingTheme,
            liquidGlassGlobalEnabled,
            useFloatingNavBar,
            liquidGlassVibrancy,
            liquidGlassBlurRadius,
            liquidGlassLensHeight,
            liquidGlassLensAmount,
            liquidGlassChromaticAberration,
            liquidGlassDepthEffect,
            liquidGlassSurfaceTintColorInt,
            liquidGlassSurfaceOpacity,
            liquidGlassTextColorInt,
            liquidGlassPlayerEnabled,
            liquidGlassMiniPlayerEnabled,
            liquidGlassNavBarEnabled,
          ) {
            if (isNothingTheme) {
              GlassEffectConfig(
                globalEnabled = false,
                playerEnabled = false,
                miniPlayerEnabled = false,
                navBarEnabled = false,
              )
            } else {
              GlassEffectConfig(
                globalEnabled = liquidGlassGlobalEnabled,
                vibrancy = liquidGlassVibrancy,
                blurRadius = liquidGlassBlurRadius,
                lensHeight = liquidGlassLensHeight,
                lensAmount = liquidGlassLensAmount,
                chromaticAberration = liquidGlassChromaticAberration,
                depthEffect = liquidGlassDepthEffect,
                surfaceTintColor =
                  if (liquidGlassSurfaceTintColorInt == 0) Color.Unspecified
                  else Color(liquidGlassSurfaceTintColorInt),
                surfaceOpacity = liquidGlassSurfaceOpacity,
                textColor =
                  if (liquidGlassTextColorInt == 0) Color.Unspecified
                  else Color(liquidGlassTextColorInt),
                playerEnabled = liquidGlassPlayerEnabled,
                miniPlayerEnabled = liquidGlassMiniPlayerEnabled,
                navBarEnabled = liquidGlassNavBarEnabled,
              )
            }
          }

        val appBackdrop = rememberLayerBackdrop {
          drawRect(baseBg)
          drawContent()
        }

        val ringtoneViewModel: RingtoneViewModel = viewModel()
        val ringtoneUiState by ringtoneViewModel.uiState.collectAsState()

        val customHapticFeedback =
          remember(hapticHelper) {
            object : androidx.compose.ui.hapticfeedback.HapticFeedback {
              override fun performHapticFeedback(
                hapticFeedbackType: androidx.compose.ui.hapticfeedback.HapticFeedbackType,
              ) {
                when (hapticFeedbackType) {
                  androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress ->
                    hapticHelper.performHaptic(HapticType.LONG_PRESS)
                  androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove -> {
                    // Do not invoke hapticHelper for TextHandleMove
                  }
                  else -> hapticHelper.performHaptic(HapticType.CLICK)
                }
              }
            }
          }

        val expandPlayer =
          remember(playerBottomSheetState) { { playerBottomSheetState.expandSoft() } }
        val (lanSyncEnabled) =
          rememberPreference(vyra.music.nikk21.constants.LanSyncEnabledKey, defaultValue = true)
        val lanSyncManager =
          remember(context) { vyra.music.nikk21.lansync.LanSyncManager.getInstance(context) }
        LaunchedEffect(playerConnection) {
          lanSyncManager.attachPlayerConnection(playerConnection)
        }
        LaunchedEffect(lanSyncEnabled) {
          if (lanSyncEnabled) lanSyncManager.start() else lanSyncManager.stop()
        }

        CompositionLocalProvider(
          LocalHapticFeedback provides customHapticFeedback,
          LocalGlassEffectConfig provides glassEffectConfig,
          LocalAppBackdrop provides appBackdrop,
          LocalRingtoneViewModel provides ringtoneViewModel,
          LocalDatabase provides database,
          LocalContentColor provides
            when {
              isNothingTheme -> nothingTokens.textPrimary
              pureBlack -> Color.White
              else -> contentColorFor(MaterialTheme.colorScheme.surface)
            },
          LocalPlayerConnection provides playerConnection,
          LocalPlayerAwareWindowInsets provides playerAwareWindowInsets,
          LocalDownloadUtil provides downloadUtil,
          LocalShimmerTheme provides getShimmerTheme(),
          LocalSyncUtils provides syncUtils,
          LocalListenTogetherManager provides listenTogetherManager,
          LocalExpandPlayer provides expandPlayer,
        ) {
          Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
              AnimatedVisibility(
                visible = shouldShowTopBar,
                enter = fadeIn(animationSpec = tween(durationMillis = 300)),
                exit = fadeOut(animationSpec = tween(durationMillis = 200)),
              ) {
                Row {
                  TopAppBar(
                    title = {
                      if (isNothingTheme) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement =
                            androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                        ) {
                          Box(
                            modifier = Modifier.size(7.dp).clip(CircleShape).background(NothingRed),
                          )
                          Text(
                            text = currentTitle.uppercase(),
                            style = NothingTextStyles.screenTitle,
                            color = nothingTokens.textPrimary,
                          )
                        }
                      } else {
                        Text(
                          text = currentTitle,
                          style =
                            MaterialTheme.typography.titleLarge.copy(
                              fontWeight = FontWeight.Bold,
                              fontSize = 24.sp,
                            ),
                        )
                      }
                    },
                    actions = {
                      if (showHistoryButton) {
                        IconButton(onClick = { navController.navigate("history") }) {
                          Icon(
                            painter = painterResource(R.drawable.music_history),
                            contentDescription = stringResource(R.string.history),
                          )
                        }
                      }
                      IconButton(onClick = { navController.navigate("stats") }) {
                        Icon(
                          painter = painterResource(R.drawable.stats),
                          contentDescription = stringResource(R.string.stats),
                        )
                      }
                      if (listenTogetherInTopBar) {
                        IconButton(
                          onClick = { navController.navigate("listen_together_from_topbar") },
                        ) {
                          Icon(
                            painter = painterResource(R.drawable.group_outlined),
                            contentDescription = stringResource(R.string.together),
                          )
                        }
                      }
                      IconButton(onClick = { showSettingDialoge = true }) {
                        Box(
                          modifier = Modifier.size(34.dp),
                          contentAlignment = Alignment.Center,
                        ) {
                          Box(
                            modifier =
                              Modifier.fillMaxSize()
                                .border(
                                  width = 1.dp,
                                  color =
                                    if (isNothingTheme) nothingTokens.border
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                                  shape = CircleShape,
                                ),
                          )
                          if (accountImageUrl != null) {
                            AsyncImage(
                              model = accountImageUrl,
                              contentDescription = stringResource(R.string.account),
                              modifier = Modifier.size(24.dp).clip(CircleShape),
                            )
                          } else {
                            Icon(
                              painter = painterResource(R.drawable.settings),
                              contentDescription = stringResource(R.string.account),
                              modifier = Modifier.size(18.dp),
                              tint = MaterialTheme.colorScheme.onSurface,
                            )
                          }
                        }
                      }
                    },
                    scrollBehavior = topAppBarScrollBehavior,
                    colors =
                      TopAppBarDefaults.topAppBarColors(
                        containerColor =
                          if (isNothingTheme) nothingTokens.canvas
                          else MaterialTheme.colorScheme.surface,
                        scrolledContainerColor =
                          if (isNothingTheme) nothingTokens.canvas
                          else MaterialTheme.colorScheme.surfaceContainer,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      ),
                    windowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Top),
                    modifier =
                      Modifier.windowInsetsPadding(
                        if (showRail) {
                          WindowInsets(left = NavigationBarHeight)
                            .add(cutoutInsets.only(WindowInsetsSides.Start))
                        } else {
                          cutoutInsets.only(WindowInsetsSides.Start + WindowInsetsSides.End)
                        },
                      ),
                  )
                }
              }
            },
            bottomBar = {
              val onNavItemClick: (Screens, Boolean) -> Unit =
                remember(
                  navController,
                  coroutineScope,
                  topAppBarScrollBehavior,
                  playerBottomSheetState,
                ) {
                  { screen: Screens, isSelected: Boolean ->
                    if (playerBottomSheetState.isExpanded) {
                      playerBottomSheetState.collapseSoft()
                    }

                    if (isSelected && navController.currentDestination?.route == screen.route) {
                      navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("scrollToTop", true)
                      coroutineScope.launch { topAppBarScrollBehavior.state.resetHeightOffset() }
                    } else {
                      val popped = navController.popBackStack(screen.route, inclusive = false)
                      if (!popped) {
                        navController.navigate(screen.route) {
                          popUpTo(navController.graph.startDestinationId) { saveState = true }
                          launchSingleTop = true
                          restoreState = true
                        }
                      }
                    }
                  }
                }

              if (
                !showRail &&
                  currentRoute != "update" &&
                  currentRoute != "listen_together/chat" &&
                  currentRoute != "ambient_mode" &&
                  currentRoute != "music_flow" &&
                  currentRoute != "podcast_video" &&
                  currentRoute != "uptime" &&
                  currentRoute?.startsWith("settings") != true
              ) {
                Box {
                  BottomSheetPlayer(
                    state = playerBottomSheetState,
                    navController = navController,
                    pureBlack = pureBlack,
                    expandQueueRequested = expandQueueRequested,
                    onQueueExpanded = { expandQueueRequested = false },
                    showPlayerMenuRequested = showPlayerMenuRequested,
                    onPlayerMenuShown = { showPlayerMenuRequested = false },
                    showLyricsRequested = showLyricsRequested,
                    onLyricsShown = { showLyricsRequested = false },
                    isInlineWithNav = isDefaultNavCollapsed,
                  )

                  val navSlideDistance =
                    bottomInset + FloatingToolbarBottomPadding + NavigationBarHeight

                  val navOffsetY =
                    if (navigationBarHeight == 0.dp) {
                      navSlideDistance
                    } else {
                      val slideOffset =
                        navSlideDistance * playerBottomSheetState.progress.coerceIn(0f, 1f)
                      val hideOffset =
                        navSlideDistance *
                          (1 -
                            navigationBarHeight.coerceAtMost(NavigationBarHeight) /
                              NavigationBarHeight)
                      slideOffset + hideOffset
                    }

                  if (useFloatingNavBar) {
                    AppFloatingNavBar(
                      navigationItems = navigationItems,
                      currentRoute = currentRoute,
                      onItemClick = onNavItemClick,
                      scrollConnection = floatingNavBarScrollConnection,
                      pureBlack = pureBlack,
                      showPlayerAccessory = hasDockedPlayerAccessory,
                      onAccessoryClick = { playerBottomSheetState.expandSoft() },
                      onMusicRecognitionClick = onMusicRecognitionClick,
                      musicRecognitionContentDescription = stringResource(R.string.recognition),
                      onSearchLongClick = onRailSearchLongClick,
                      modifier =
                        Modifier.align(Alignment.BottomCenter)
                          .padding(horizontal = 16.dp)
                          .padding(bottom = bottomInset + 8.dp)
                          .graphicsLayer {
                            val hiddenOffset = size.height + (bottomInset + 8.dp).toPx()
                            val navBarHeightPx = navigationBarHeight.toPx()
                            translationY =
                              if (navBarHeightPx == 0f) {
                                hiddenOffset
                              } else {
                                val progress = playerBottomSheetState.progress.coerceIn(0f, 1f)
                                val slideOffset = hiddenOffset * progress
                                val hideOffset =
                                  hiddenOffset * (1 - navBarHeightPx / NavigationBarHeight.toPx())
                                slideOffset + hideOffset
                              }
                          },
                    )
                  } else {
                    Box(
                      modifier =
                        Modifier.align(Alignment.BottomCenter)
                          .zIndex(
                            if (
                              isDefaultNavCollapsed &&
                                !playerBottomSheetState.isExpanded &&
                                playerBottomSheetState.progress < 0.05f
                            ) {
                              2f
                            } else {
                              0f
                            },
                          )
                          .height(navSlideDistance)
                          .graphicsLayer {
                            val slidePx = navSlideDistance.toPx()
                            val navBarHeightPx = navigationBarHeight.toPx()
                            translationY =
                              if (navBarHeightPx == 0f) {
                                slidePx
                              } else {
                                val progress = playerBottomSheetState.progress.coerceIn(0f, 1f)
                                val slideOffset = slidePx * progress
                                val hideOffset =
                                  slidePx * (1f - navBarHeightPx / NavigationBarHeight.toPx())
                                slideOffset + hideOffset
                              }
                          },
                    ) {
                      FloatingNavigationToolbar(
                        items = navigationItems,
                        pureBlack = pureBlack,
                        onMusicFlowClick =
                          if (musicFlowEnabled) {
                            { navController.navigate("music_flow") { launchSingleTop = true } }
                          } else null,
                        musicFlowIconRes = R.drawable.swipe_vertical,
                        musicFlowContentDescription = stringResource(R.string.music_flow),
                        onShuffleClick = onShuffleClick,
                        shuffleEnabled = shuffleEnabled,
                        shuffleIconRes = R.drawable.shuffle,
                        shuffleContentDescription = stringResource(R.string.shuffle),
                        onMusicRecognitionClick = onMusicRecognitionClick,
                        musicRecognitionContentDescription = stringResource(R.string.recognition),
                        onAiHubClick = {
                          navController.navigate("settings/ai") { launchSingleTop = true }
                        },
                        aiHubIconRes = R.drawable.ai_pfp,
                        aiHubContentDescription = stringResource(R.string.ai_lyrics_translation),
                        onSearchLongClick = onRailSearchLongClick,
                        isCollapsed =
                          isDefaultNavCollapsed &&
                            !playerBottomSheetState.isExpanded &&
                            playerBottomSheetState.progress < 0.05f,
                        onExpandClick = { floatingNavBarScrollConnection.expand() },
                        isSelected = { screen ->
                          currentRoute == screen.route ||
                            currentRoute?.startsWith("${screen.route}/") == true
                        },
                        onItemClick = onNavItemClick,
                        modifier =
                          Modifier.align(Alignment.BottomCenter)
                            .padding(
                              start = FloatingToolbarHorizontalPadding,
                              end = FloatingToolbarHorizontalPadding,
                              bottom = bottomInset + FloatingToolbarBottomPadding,
                            )
                            .height(NavigationBarHeight),
                      )
                    }

                    Box(
                      modifier =
                        Modifier.fillMaxWidth()
                          .align(Alignment.BottomCenter)
                          .height(bottomInsetDp)
                          .graphicsLayer {
                            val progress = playerBottomSheetState.progress
                            alpha =
                              if (
                                progress > 0f ||
                                  useFloatingNavBar ||
                                  !shouldShowNavigationBar ||
                                  (useNewMiniPlayerDesign && !shouldShowNavigationBar)
                              )
                                0f
                              else 1f
                          }
                          .background(baseBg),
                    )
                  }
                }
              } else {
                if (
                  currentRoute != "update" &&
                    currentRoute != "listen_together/chat" &&
                    currentRoute != "ambient_mode" &&
                    currentRoute != "music_flow" &&
                    currentRoute != "podcast_video" &&
                    currentRoute != "uptime" &&
                    currentRoute?.startsWith("settings") != true
                ) {
                  BottomSheetPlayer(
                    state = playerBottomSheetState,
                    navController = navController,
                    pureBlack = pureBlack,
                    expandQueueRequested = expandQueueRequested,
                    onQueueExpanded = { expandQueueRequested = false },
                    showPlayerMenuRequested = showPlayerMenuRequested,
                    onPlayerMenuShown = { showPlayerMenuRequested = false },
                    showLyricsRequested = showLyricsRequested,
                    onLyricsShown = { showLyricsRequested = false },
                    isInlineWithNav = isDefaultNavCollapsed,
                  )
                }

                Box(
                  modifier =
                    Modifier.fillMaxWidth()
                      .align(Alignment.BottomCenter)
                      .height(bottomInsetDp)
                      .graphicsLayer {
                        val progress = playerBottomSheetState.progress
                        alpha =
                          if (
                            progress > 0f ||
                              useFloatingNavBar ||
                              !shouldShowNavigationBar ||
                              (useNewMiniPlayerDesign && !shouldShowNavigationBar)
                          )
                            0f
                          else 1f
                      }
                      .background(baseBg),
                )
              }
            },
            modifier =
              Modifier.fillMaxSize()
                .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection)
                .then(
                  if (!showRail && shouldShowNavigationBar) {
                    Modifier.nestedScroll(floatingNavBarScrollConnection)
                  } else {
                    Modifier
                  },
                ),
          ) {
            Row(Modifier.fillMaxSize()) {
              val onRailItemClick: (Screens, Boolean) -> Unit =
                remember(
                  navController,
                  coroutineScope,
                  topAppBarScrollBehavior,
                  playerBottomSheetState,
                ) {
                  { screen: Screens, isSelected: Boolean ->
                    if (playerBottomSheetState.isExpanded) {
                      playerBottomSheetState.collapseSoft()
                    }

                    if (isSelected && navController.currentDestination?.route == screen.route) {
                      navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("scrollToTop", true)
                      coroutineScope.launch { topAppBarScrollBehavior.state.resetHeightOffset() }
                    } else {
                      val popped = navController.popBackStack(screen.route, inclusive = false)
                      if (!popped) {
                        navController.navigate(screen.route) {
                          popUpTo(navController.graph.startDestinationId) { saveState = true }
                          launchSingleTop = true
                          restoreState = true
                        }
                      }
                    }
                  }
                }

              if (showRail && currentRoute != "update") {
                AppNavigationRail(
                  navigationItems = navigationItems,
                  currentRoute = currentRoute,
                  onItemClick = onRailItemClick,
                  pureBlack = pureBlack,
                  onSearchLongClick = onRailSearchLongClick,
                  onMusicRecognitionClick = onMusicRecognitionClick,
                  musicRecognitionContentDescription = stringResource(R.string.recognition),
                  onMusicFlowClick =
                    if (musicFlowEnabled) {
                      { navController.navigate("music_flow") { launchSingleTop = true } }
                    } else null,
                  musicFlowIconRes = R.drawable.swipe_vertical,
                  musicFlowContentDescription = stringResource(R.string.music_flow),
                  onShuffleClick = onShuffleClick,
                  shuffleEnabled = shuffleEnabled,
                  shuffleIconRes = R.drawable.shuffle,
                  shuffleContentDescription = stringResource(R.string.shuffle),
                  onAiHubClick = {
                    navController.navigate("settings/ai") { launchSingleTop = true }
                  },
                  aiHubIconRes = R.drawable.ai_pfp,
                  aiHubContentDescription = stringResource(R.string.ai_lyrics_translation),
                )
              }
              Box(Modifier.weight(1f)) {
                val navDuration = vyra.music.nikk21.ui.theme.VyraMotion.navDurationMs(navMotionState)
                val navSlideDiv = vyra.music.nikk21.ui.theme.VyraMotion.navSlideDivisor(navMotionState)
                val navScale = vyra.music.nikk21.ui.theme.VyraMotion.navScaleInitial(navMotionState)
                NavHost(
                  navController = navController,
                  startDestination =
                    when (tabOpenedFromShortcut ?: defaultOpenTab) {
                      NavigationTab.HOME -> Screens.Home
                      NavigationTab.LIBRARY -> Screens.Library
                      else -> Screens.Home
                    }.route,
                  enterTransition = {
                    if (!navMotionState.shouldAnimate || navDuration <= 0) {
                      EnterTransition.None
                    } else {
                      val currentRouteIndex = navigationItems.indexOfFirst {
                        it.route == targetState.destination.route
                      }
                      val previousRouteIndex = navigationItems.indexOfFirst {
                        it.route == initialState.destination.route
                      }
                      val forward = currentRouteIndex == -1 || currentRouteIndex > previousRouteIndex
                      val fade = fadeIn(tween(navDuration, easing = EmphasizedEasing))
                      val scale =
                        if (navScale < 1f) {
                          scaleIn(
                            initialScale = navScale,
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          )
                        } else {
                          EnterTransition.None
                        }
                      val slide =
                        if (navSlideDiv > 0) {
                          slideInHorizontally(
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          ) { if (forward) it / navSlideDiv else -it / navSlideDiv }
                        } else {
                          EnterTransition.None
                        }
                      slide + fade + scale
                    }
                  },
                  exitTransition = {
                    if (!navMotionState.shouldAnimate || navDuration <= 0) {
                      ExitTransition.None
                    } else {
                      val currentRouteIndex = navigationItems.indexOfFirst {
                        it.route == initialState.destination.route
                      }
                      val targetRouteIndex = navigationItems.indexOfFirst {
                        it.route == targetState.destination.route
                      }
                      val forward = targetRouteIndex == -1 || targetRouteIndex > currentRouteIndex
                      val fade = fadeOut(tween(navDuration, easing = EmphasizedEasing))
                      val scale =
                        if (navScale < 1f) {
                          scaleOut(
                            targetScale = navScale,
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          )
                        } else {
                          ExitTransition.None
                        }
                      val slide =
                        if (navSlideDiv > 0) {
                          slideOutHorizontally(
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          ) { if (forward) -it / navSlideDiv else it / navSlideDiv }
                        } else {
                          ExitTransition.None
                        }
                      slide + fade + scale
                    }
                  },
                  popEnterTransition = {
                    if (!navMotionState.shouldAnimate || navDuration <= 0) {
                      EnterTransition.None
                    } else {
                      val currentRouteIndex = navigationItems.indexOfFirst {
                        it.route == targetState.destination.route
                      }
                      val previousRouteIndex = navigationItems.indexOfFirst {
                        it.route == initialState.destination.route
                      }
                      val forward = previousRouteIndex != -1 && previousRouteIndex < currentRouteIndex
                      val fade = fadeIn(tween(navDuration, easing = EmphasizedEasing))
                      val scale =
                        if (navScale < 1f) {
                          scaleIn(
                            initialScale = navScale,
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          )
                        } else {
                          EnterTransition.None
                        }
                      val slide =
                        if (navSlideDiv > 0) {
                          slideInHorizontally(
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          ) { if (forward) it / navSlideDiv else -it / navSlideDiv }
                        } else {
                          EnterTransition.None
                        }
                      slide + fade + scale
                    }
                  },
                  popExitTransition = {
                    if (!navMotionState.shouldAnimate || navDuration <= 0) {
                      ExitTransition.None
                    } else {
                      val currentRouteIndex = navigationItems.indexOfFirst {
                        it.route == initialState.destination.route
                      }
                      val targetRouteIndex = navigationItems.indexOfFirst {
                        it.route == targetState.destination.route
                      }
                      val forward = currentRouteIndex != -1 && currentRouteIndex < targetRouteIndex
                      val fade = fadeOut(tween(navDuration, easing = EmphasizedEasing))
                      val scale =
                        if (navScale < 1f) {
                          scaleOut(
                            targetScale = navScale,
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          )
                        } else {
                          ExitTransition.None
                        }
                      val slide =
                        if (navSlideDiv > 0) {
                          slideOutHorizontally(
                            animationSpec = tween(navDuration, easing = EmphasizedEasing),
                          ) { if (forward) -it / navSlideDiv else it / navSlideDiv }
                        } else {
                          ExitTransition.None
                        }
                      slide + fade + scale
                    }
                  },
                  modifier =
                    Modifier.then(
                        if (
                          glassEffectConfig.isEnabledFor(
                            vyra.music.nikk21.ui.component.GlassComponent.NAV_BAR,
                          ) ||
                            glassEffectConfig.isEnabledFor(
                              vyra.music.nikk21.ui.component.GlassComponent.MINI_PLAYER,
                            ) ||
                            glassEffectConfig.isEnabledFor(
                              vyra.music.nikk21.ui.component.GlassComponent.PLAYER,
                            )
                        ) {
                          Modifier.layerBackdrop(appBackdrop)
                        } else {
                          Modifier
                        },
                      )
                      .nestedScroll(topAppBarScrollBehavior.nestedScrollConnection),
                ) {
                  navigationBuilder(
                    navController = navController,
                    scrollBehavior = topAppBarScrollBehavior,
                    activity = this@MainActivity,
                    snackbarHostState = snackbarHostState,
                  )
                }
              }
            }
          }

          BottomSheetMenu(
            state = LocalMenuState.current,
            modifier = Modifier.align(Alignment.BottomCenter),
          )

          BottomSheetPage(
            state = LocalBottomSheetPageState.current,
            modifier = Modifier.align(Alignment.BottomCenter),
          )

          if (showAudioDeviceBottomSheet) {
            AudioDeviceBottomSheet(onDismiss = { showAudioDeviceBottomSheet = false })
          }

          val incomingPair by lanSyncManager.incomingPairRequest.collectAsState()
          incomingPair?.let { pairReq ->
            var codeInput by remember(pairReq.peer.id, pairReq.expiresAtMs) { mutableStateOf("") }
            androidx.compose.material3.AlertDialog(
              onDismissRequest = { lanSyncManager.dismissIncomingPairRequest() },
              title = { Text("Pair with ${pairReq.peer.name}") },
              text = {
                Column(
                  verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                ) {
                  Text(
                    "Enter the 6-digit VYRA Connect code shown on ${pairReq.peer.name} to bind devices and sync.",
                  )
                  androidx.compose.material3.OutlinedTextField(
                    value = codeInput,
                    onValueChange = { next ->
                      if (next.length <= 6 && next.all { it.isDigit() }) {
                        codeInput = next
                      }
                    },
                    label = { Text("6-digit code") },
                    singleLine = true,
                    keyboardOptions =
                      androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                      ),
                    modifier = Modifier.fillMaxWidth(),
                  )
                  if (!pairReq.error.isNullOrBlank()) {
                    Text(
                      text = pairReq.error!!,
                      color = MaterialTheme.colorScheme.error,
                      style = MaterialTheme.typography.bodySmall,
                    )
                  }
                }
              },
              confirmButton = {
                androidx.compose.material3.Button(
                  onClick = { lanSyncManager.submitIncomingPairCode(codeInput) },
                  enabled = !pairReq.busy && codeInput.length == 6,
                ) {
                  Text(if (pairReq.busy) "Pairing..." else "Pair")
                }
              },
              dismissButton = {
                androidx.compose.material3.TextButton(
                  onClick = { lanSyncManager.dismissIncomingPairRequest() },
                ) {
                  Text("Cancel")
                }
              },
            )
          }

          sharedSong?.let { song ->
            playerConnection?.let {
              Dialog(
                onDismissRequest = { sharedSong = null },
                properties = DialogProperties(usePlatformDefaultWidth = false),
              ) {
                Surface(
                  modifier = Modifier.padding(24.dp),
                  shape = RoundedCornerShape(16.dp),
                  color = AlertDialogDefaults.containerColor,
                  tonalElevation = AlertDialogDefaults.TonalElevation,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    YouTubeSongMenu(
                      song = song,
                      navController = navController,
                      onDismiss = { sharedSong = null },
                    )
                  }
                }
              }
            }
          }

          RingtoneTrimmerDialog(
            isVisible = ringtoneUiState.showTrimmer,
            songId = ringtoneUiState.targetSongId,
            songTitle = ringtoneUiState.targetSongTitle,
            duration = ringtoneUiState.targetSongDuration,
            onDismiss = { ringtoneViewModel.hideTrimmer() },
            onResolveStreamUrl = { ringtoneViewModel.getStreamUrl(this@MainActivity, it) },
            onConfirm = { start, end ->
              ringtoneViewModel.setAsRingtone(this@MainActivity, start, end)
            },
          )

          if (ringtoneUiState.showProgress) {
            RingtoneProgressDialog(
              isVisible = ringtoneUiState.showProgress,
              progress = ringtoneUiState.progress,
              statusMessage = ringtoneUiState.statusMessage,
              isComplete = ringtoneUiState.isComplete,
              isSuccess = ringtoneUiState.isSuccess,
              onDismiss = { ringtoneViewModel.dismissProgress() },
              onOpenSettings = { ringtoneViewModel.openRingtoneSettings(this@MainActivity) },
            )
          }

          if (showSettingDialoge) {
            SettingDialoge(
              onDismissRequest = { showSettingDialoge = false },
              onNavigate = { route ->
                showSettingDialoge = false
                navController.navigate(route)
              },
              homeViewModel = homeViewModel,
            )
          }

          if (showWelcomeDialog && !launchIntroShowing) {
            WelcomeDialog(
              onDismissRequest = {
                showWelcomeDialog = false
                coroutineScope.launch {
                  context.dataStore.edit {
                    it[vyra.music.nikk21.constants.LastOpenedVersionCodeKey] =
                      BuildConfig.VERSION_CODE
                  }
                }
              },
            )
          }

          var showPartyBomb by remember {
            val today = java.time.LocalDate.now()
            mutableStateOf(today.month == java.time.Month.OCTOBER && today.dayOfMonth == 14)
          }
          if (showPartyBomb) {
            val parties = remember {
              listOf(
                Party(
                  speed = 30f,
                  maxSpeed = 70f,
                  damping = 0.9f,
                  angle = 270,
                  spread = 60,
                  colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
                  emitter = Emitter(duration = 300, TimeUnit.MILLISECONDS).max(300),
                  position = Position.Relative(0.5, 1.0),
                ),
                Party(
                  speed = 30f,
                  maxSpeed = 70f,
                  damping = 0.9f,
                  angle = 315,
                  spread = 45,
                  colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
                  emitter = Emitter(duration = 300, TimeUnit.MILLISECONDS).max(300),
                  position = Position.Relative(0.0, 1.0),
                ),
                Party(
                  speed = 30f,
                  maxSpeed = 70f,
                  damping = 0.9f,
                  angle = 225,
                  spread = 45,
                  colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
                  emitter = Emitter(duration = 300, TimeUnit.MILLISECONDS).max(300),
                  position = Position.Relative(1.0, 1.0),
                ),
              )
            }
            KonfettiView(
              modifier = Modifier.fillMaxSize(),
              parties = parties,
              updateListener =
                object : OnParticleSystemUpdateListener {
                  override fun onParticleSystemEnded(
                    system: nl.dionsegijn.konfetti.core.PartySystem,
                    activeSystems: Int,
                  ) {
                    if (activeSystems == 0) showPartyBomb = false
                  }
                },
            )
          }
        }
      }
    }
  }

  private fun handleDeepLinkIntent(intent: Intent, navController: NavHostController) {
    var uri = intent.data
    if (uri == null) {
      val extraText = intent.extras?.getString(Intent.EXTRA_TEXT)
      if (extraText != null) {
        val urlRegex = "(https?://[^\\s]+)".toRegex()
        val match = urlRegex.find(extraText)
        if (match != null) {
          uri = match.value.toUri()
        }
      }
    }
    if (uri == null) return

    intent.data = null
    intent.removeExtra(Intent.EXTRA_TEXT)
    val coroutineScope = lifecycle.coroutineScope

    val listenCode =
      uri.getQueryParameter("code")
        ?: uri.getQueryParameter("room")
        ?: uri.pathSegments.getOrNull(1)
    val isListenLink =
      uri.pathSegments.firstOrNull() == "listen" ||
        uri.host?.equals("listen", ignoreCase = true) == true
    if (!listenCode.isNullOrBlank() && isListenLink) {
      val username = dataStore.get(ListenTogetherUsernameKey, "").ifBlank { "Guest" }
      listenTogetherManager.joinRoom(listenCode, username)
      return
    }

    when (val path = uri.pathSegments.firstOrNull()) {
      "playlist" -> {
        val playlistId = validOnlinePlaylistId(uri.getQueryParameter("list"))
        if (playlistId == null) {
          android.widget.Toast.makeText(
              this,
              R.string.invalid_playlist_url,
              android.widget.Toast.LENGTH_SHORT,
            )
            .show()
        } else {
          if (playlistId.startsWith("OLAK5uy_")) {
            coroutineScope.launch(Dispatchers.IO) {
              YouTube.albumSongs(playlistId)
                .onSuccess { songs ->
                  songs.firstOrNull()?.album?.id?.let { browseId ->
                    withContext(Dispatchers.Main) {
                      navController.navigate("album/${URLEncoder.encode(browseId, "UTF-8")}")
                    }
                  }
                }
                .onFailure { reportException(it) }
            }
          } else {
            onlinePlaylistRoute(playlistId)?.let { navController.navigate(it) }
          }
        }
      }
      "browse" ->
        uri.lastPathSegment?.let { browseId ->
          navController.navigate("album/${URLEncoder.encode(browseId, "UTF-8")}")
        }
      "channel",
      "c" ->
        uri.lastPathSegment?.let { artistId ->
          navController.navigate("artist/${URLEncoder.encode(artistId, "UTF-8")}")
        }
      "search" -> {
        uri.getQueryParameter("q")?.let {
          navController.navigate("search/${URLEncoder.encode(it, "UTF-8")}")
        }
      }
      else -> {
        val videoId =
          when {
            path == "watch" -> uri.getQueryParameter("v")
            uri.host == "youtu.be" || uri.host == "share.echomusic.fun" ->
              uri.pathSegments.firstOrNull()
            else -> null
          }

        val playlistId = uri.getQueryParameter("list")

        if (videoId != null) {
          coroutineScope.launch(Dispatchers.IO) {
            YouTube.queue(listOf(videoId), playlistId)
              .onSuccess { queue ->
                withContext(Dispatchers.Main) {
                  var attempts = 0
                  while (playerConnection == null && attempts < 20) {
                    delay(100)
                    attempts++
                  }
                  playerConnection?.playQueue(
                    YouTubeQueue(
                      WatchEndpoint(videoId = queue.firstOrNull()?.id, playlistId = playlistId),
                      queue.firstOrNull()?.toMediaMetadata(),
                    ),
                  )
                }
              }
              .onFailure { reportException(it) }
          }
        } else if (playlistId != null) {
          coroutineScope.launch(Dispatchers.IO) {
            YouTube.queue(null, playlistId)
              .onSuccess { queue ->
                val firstItem = queue.firstOrNull()
                withContext(Dispatchers.Main) {
                  var attempts = 0
                  while (playerConnection == null && attempts < 20) {
                    delay(100)
                    attempts++
                  }
                  playerConnection?.playQueue(
                    YouTubeQueue(
                      WatchEndpoint(videoId = firstItem?.id, playlistId = playlistId),
                      firstItem?.toMediaMetadata(),
                    ),
                  )
                }
              }
              .onFailure { reportException(it) }
          }
        }
      }
    }
  }

  @SuppressLint("ObsoleteSdkInt")
  private fun setSystemBarAppearance(isDark: Boolean) {
    WindowCompat.getInsetsController(window, window.decorView.rootView).apply {
      isAppearanceLightStatusBars = !isDark
      isAppearanceLightNavigationBars = !isDark
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
      window.statusBarColor =
        (if (isDark) Color.Transparent else Color.Black.copy(alpha = 0.2f)).toArgb()
    }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      window.navigationBarColor =
        (if (isDark) Color.Transparent else Color.Black.copy(alpha = 0.2f)).toArgb()
    }
  }

  private fun handleRecognitionIntent(
    intent: Intent,
    navController: NavHostController,
  ) {
    if (intent.action != ACTION_RECOGNITION) return
    val autoStart = intent.getBooleanExtra(EXTRA_AUTO_START_RECOGNITION, false)

    intent.removeExtra(EXTRA_AUTO_START_RECOGNITION)
    navController.navigate(if (autoStart) "recognition?autoStart=true" else "recognition") {
      launchSingleTop = true
    }
  }

  private fun handleAssistantSearchIntent(
    intent: Intent,
    navController: NavHostController,
  ) {
    if (intent.action == android.provider.MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH) {
      // A recreated activity gets the same intent again: play it only once.
      if (intent.getBooleanExtra(EXTRA_VOICE_REQUEST_HANDLED, false)) return
      intent.putExtra(EXTRA_VOICE_REQUEST_HANDLED, true)
      val query = intent.getStringExtra(android.app.SearchManager.QUERY)
      val extras = intent.extras
      val request = ++voiceRequestCount
      lifecycleScope.launch {
        // On a cold start the voice request arrives before the service is connected.
        val connection = snapshotFlow { playerConnection }.filterNotNull().first()
        val queue =
          withContext(Dispatchers.IO) {
            runCatching {
                connection.service.mediaLibrarySessionCallback.voiceSearchQueue(query, extras)
              }
              .onFailure(::reportException)
              .getOrNull()
          }
        queue?.mediaItems?.getOrNull(queue.startIndex)?.let {
          connection.service.warmArtwork(it.mediaMetadata.artworkUri)
        }
        // A later request already took over.
        if (request != voiceRequestCount) return@launch
        when {
          queue != null ->
            connection.playQueue(
              ListQueue(
                items = queue.mediaItems,
                startIndex = queue.startIndex,
                position = queue.startPositionMs.coerceAtLeast(0L),
              ),
            )
          // Nothing to play: at least show what was asked for.
          !query.isNullOrBlank() ->
            navController.navigate("search/${URLEncoder.encode(query, "UTF-8")}")
        }
      }
    }
  }
}

val LocalDatabase = staticCompositionLocalOf<MusicDatabase> { error("No database provided") }
val LocalRingtoneViewModel =
  compositionLocalOf<RingtoneViewModel> { error("No RingtoneViewModel provided") }

val LocalPlayerConnection =
  staticCompositionLocalOf<PlayerConnection?> { error("No PlayerConnection provided") }

val LocalPlayerAwareWindowInsets =
  compositionLocalOf<WindowInsets> { error("No WindowInsets provided") }
val LocalDownloadUtil = staticCompositionLocalOf<DownloadUtil> { error("No DownloadUtil provided") }
val LocalSyncUtils = staticCompositionLocalOf<SyncUtils> { error("No SyncUtils provided") }
val LocalListenTogetherManager =
  staticCompositionLocalOf<vyra.music.nikk21.listentogether.ListenTogetherManager?> { null }
val LocalIsPlayerExpanded = compositionLocalOf { false }
val LocalExpandPlayer = staticCompositionLocalOf<() -> Unit> { {} }
