package vyra.music.nikk21.ui.component

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.net.Uri
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vyra.music.R
import kotlinx.coroutines.delay

private const val LaunchIntroSafetyTimeoutMs = 8_000L
private val LaunchIntroBlack = Color(0xFF000000)

/**
 * Plays the bundled VYRA Music startup logo animation video (`R.raw.launch_intro`).
 *
 * - Preserves the video's portrait aspect ratio inside screen bounds without stretching.
 * - Mutes audio while music is already playing or when the phone is on silent/vibrate.
 * - Tap anywhere or press Back to skip immediately.
 * - Automatically finishes on completion, error, stop lifecycle, or safety timeout.
 */
@Composable
fun LaunchIntro(onFinished: () -> Unit, modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val activity = remember(context) { context as? Activity }
  val lifecycleOwner = LocalLifecycleOwner.current
  val currentOnFinished by rememberUpdatedState(onFinished)

  var finishing by remember { mutableStateOf(false) }
  // Default 5:9 portrait aspect ratio matching the bundled startup-animation.mp4; updated on prepare.
  var videoAspectRatio by remember { mutableFloatStateOf(9f / 16f) }

  val finish = remember {
    {
      if (!finishing) {
        finishing = true
        currentOnFinished()
      }
    }
  }

  val shouldMute = remember(context) {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    audioManager == null ||
      audioManager.isMusicActive ||
      audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL
  }

  // Hard safety timeout so a decoder issue can never stall app startup.
  LaunchedEffect(finishing) {
    if (!finishing) {
      delay(LaunchIntroSafetyTimeoutMs)
      finish()
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer =
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_STOP) finish()
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  DisposableEffect(activity) {
    val window = activity?.window
    val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
    val rootInsets = window?.let { ViewCompat.getRootWindowInsets(it.decorView) }
    val statusBarWasVisible =
      rootInsets?.isVisible(WindowInsetsCompat.Type.statusBars()) ?: true
    val navigationBarWasVisible =
      rootInsets?.isVisible(WindowInsetsCompat.Type.navigationBars()) ?: true
    val previousBarsBehavior = controller?.systemBarsBehavior

    controller?.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    controller?.hide(WindowInsetsCompat.Type.systemBars())

    onDispose {
      if (controller != null) {
        if (statusBarWasVisible) controller.show(WindowInsetsCompat.Type.statusBars())
        else controller.hide(WindowInsetsCompat.Type.statusBars())
        if (navigationBarWasVisible) controller.show(WindowInsetsCompat.Type.navigationBars())
        else controller.hide(WindowInsetsCompat.Type.navigationBars())
        previousBarsBehavior?.let { controller.systemBarsBehavior = it }
      }
    }
  }

  BackHandler(enabled = !finishing) { finish() }

  val videoUri = remember(context) {
    Uri.parse("android.resource://${context.packageName}/${R.raw.launch_intro}")
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(LaunchIntroBlack)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = finish,
        ),
    contentAlignment = Alignment.Center,
  ) {
    AndroidView(
      factory = { ctx ->
        VideoView(ctx).apply {
          setBackgroundColor(android.graphics.Color.BLACK)
          setZOrderOnTop(false)
          setOnPreparedListener { mp ->
            if (mp.videoWidth > 0 && mp.videoHeight > 0) {
              videoAspectRatio = mp.videoWidth.toFloat() / mp.videoHeight.toFloat()
            }
            if (shouldMute) {
              mp.setVolume(0f, 0f)
            }
            mp.isLooping = false
            start()
          }
          setOnCompletionListener { finish() }
          setOnErrorListener { _, _, _ ->
            finish()
            true
          }
          setVideoURI(videoUri)
        }
      },
      onRelease = { view ->
        runCatching { view.stopPlayback() }
      },
      modifier = Modifier.aspectRatio(videoAspectRatio, matchHeightConstraintsFirst = true).fillMaxSize(),
    )
  }
}
