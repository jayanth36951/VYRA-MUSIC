package echo.music.iad1tya.ui.component

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import echo.music.iad1tya.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LaunchIntroDurationMs = 3_200
private val LaunchIntroBlack = Color(0xFF020203)
private val LaunchIntroRed = Color(0xFFFF2447)
private val LaunchIntroCrimson = Color(0xFF8F0A26)

private fun reveal(value: Float): Float {
  val progress = value.coerceIn(0f, 1f)
  return progress * progress * (3f - 2f * progress)
}

@Composable
fun LaunchIntro(onFinished: () -> Unit, modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val activity = remember(context) { context as? Activity }
  val lifecycleOwner = LocalLifecycleOwner.current
  val currentOnFinished by rememberUpdatedState(onFinished)
  val animationProgress = remember { Animatable(0f) }
  var finishing by remember { mutableStateOf(false) }
  val finish = remember {
    {
      if (!finishing) {
        finishing = true
        currentOnFinished()
      }
    }
  }

  LaunchedEffect(finishing) {
    if (!finishing) {
      animationProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(LaunchIntroDurationMs, easing = LinearEasing),
      )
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

  BoxWithConstraints(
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
    val iconSize = minOf(maxWidth * 0.38f, maxHeight * 0.30f).coerceIn(144.dp, 240.dp)
    val iconCenterY = maxHeight * 0.43f
    val iconTop = iconCenterY - iconSize / 2f
    val titleTop = iconCenterY + iconSize / 2f + 24.dp
    val progress = animationProgress.value
    val logoReveal = reveal(progress / 0.16f)
    val symbolReveal = reveal((progress - 0.12f) / 0.28f)
    val waveReveal = reveal((progress - 0.22f) / 0.28f)
    val titleReveal = reveal((progress - 0.78f) / 0.14f)
    val grayscaleMatrix = remember { ColorMatrix().apply { setToSaturation(0f) } }

    Canvas(modifier = Modifier.fillMaxSize()) {
      val iconPx = iconSize.toPx()
      val center = Offset(size.width / 2f, size.height * 0.43f)
      val atmosphereRadius = iconPx * 2.3f
      val orbitReveal =
        reveal((progress - 0.38f) / 0.08f) * (1f - reveal((progress - 0.78f) / 0.18f))

      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                LaunchIntroCrimson.copy(alpha = 0.16f * symbolReveal),
                LaunchIntroRed.copy(alpha = 0.07f * symbolReveal),
                Color.Transparent,
              ),
            center = center,
            radius = iconPx * 0.92f,
          ),
        radius = iconPx * 0.92f,
        center = center,
      )
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF21060C).copy(alpha = 0.42f), Color.Transparent),
            center = center,
            radius = atmosphereRadius,
          ),
        radius = atmosphereRadius,
        center = center,
      )

      repeat(36) { index ->
        val xProgress = ((index * 37) % 101) / 100f
        val yProgress = (((index * 61) % 97) / 97f + progress * 0.055f) % 1f
        val flicker = (sin(progress * 5.2f + index * 2.1f) + 1f) * 0.5f
        drawCircle(
          color =
            LaunchIntroRed.copy(
              alpha = (0.025f + flicker * 0.085f) * (0.45f + orbitReveal * 0.55f),
            ),
          radius = (0.65f + flicker * 0.9f).dp.toPx(),
          center = Offset(size.width * xProgress, size.height * yProgress),
        )
      }

      val orbitRotation = progress * 720f
      for (trail in 0..2) {
        val radiusX = iconPx * (0.91f + trail * 0.06f)
        val radiusY = iconPx * (0.52f + trail * 0.045f)
        val startAngle = orbitRotation + trail * 119f
        val topLeft = Offset(center.x - radiusX, center.y - radiusY)
        val orbitSize = androidx.compose.ui.geometry.Size(radiusX * 2f, radiusY * 2f)
        drawArc(
          color = LaunchIntroRed.copy(alpha = orbitReveal * 0.15f),
          startAngle = startAngle,
          sweepAngle = 226f,
          useCenter = false,
          topLeft = topLeft,
          size = orbitSize,
          style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
          color = Color(0xFFFF8090).copy(alpha = orbitReveal * 0.84f),
          startAngle = startAngle + 4f,
          sweepAngle = 218f,
          useCenter = false,
          topLeft = topLeft,
          size = orbitSize,
          style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )
      }

      repeat(10) { index ->
        val angle = progress * (2f * PI.toFloat()) * 1.65f + index * (2f * PI.toFloat() / 10f)
        val radiusX = iconPx * 1.02f
        val radiusY = iconPx * 0.59f
        val sparkCenter =
          Offset(center.x + cos(angle) * radiusX, center.y + sin(angle) * radiusY)
        val sparkAlpha =
          orbitReveal * (0.28f + (sin(progress * 25f + index) + 1f) * 0.32f)
        drawCircle(
          color = LaunchIntroRed.copy(alpha = sparkAlpha * 0.38f),
          radius = 4.dp.toPx(),
          center = sparkCenter,
        )
        drawCircle(
          color = Color(0xFFFFC4CA).copy(alpha = sparkAlpha),
          radius = 1.1.dp.toPx(),
          center = sparkCenter,
        )
      }
    }

    Image(
      painter = painterResource(R.mipmap.ic_launcher_foreground),
      contentDescription = null,
      colorFilter = ColorFilter.colorMatrix(grayscaleMatrix),
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset(y = iconTop)
          .size(iconSize)
          .graphicsLayer {
            alpha = logoReveal * (1f - symbolReveal)
            scaleX = 0.82f + logoReveal * 0.18f
            scaleY = 0.82f + logoReveal * 0.18f
          },
    )
    Image(
      painter = painterResource(R.mipmap.ic_launcher_foreground),
      contentDescription = null,
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset(y = iconTop)
          .size(iconSize)
          .graphicsLayer {
            val pulse = sin(progress * 32f) * waveReveal * 0.012f
            alpha = logoReveal * symbolReveal
            scaleX = 0.82f + logoReveal * 0.18f + pulse
            scaleY = 0.82f + logoReveal * 0.18f + pulse
          },
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
      val iconPx = iconSize.toPx()
      val center = Offset(size.width / 2f, size.height * 0.43f)
      val pulse = 0.72f + 0.28f * sin(progress * 34f)
      val offsets = floatArrayOf(-0.16f, -0.08f, 0f, 0.08f, 0.16f)
      val heights = floatArrayOf(0.10f, 0.18f, 0.27f, 0.18f, 0.10f)

      offsets.forEachIndexed { index, horizontalOffset ->
        val barHeight = iconPx * heights[index] * pulse * waveReveal
        val x = center.x + iconPx * horizontalOffset
        val top = center.y - barHeight / 2f
        val bottom = center.y + barHeight / 2f
        drawLine(
          color = LaunchIntroRed.copy(alpha = waveReveal * 0.34f),
          start = Offset(x, top),
          end = Offset(x, bottom),
          strokeWidth = 6.dp.toPx(),
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color(0xFFFFA0AA).copy(alpha = waveReveal * 0.72f),
          start = Offset(x, top),
          end = Offset(x, bottom),
          strokeWidth = 1.5.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
    }

    Text(
      text = "VYRA MUSIC",
      style =
        MaterialTheme.typography.titleLarge.copy(
          fontSize = 20.sp,
          fontWeight = FontWeight.SemiBold,
          letterSpacing = 3.2.sp,
          shadow =
            Shadow(
              color = LaunchIntroRed.copy(alpha = titleReveal * 0.72f),
              offset = Offset.Zero,
              blurRadius = 20f,
            ),
        ),
      color = Color.White,
      modifier =
        Modifier.align(Alignment.TopCenter)
          .offset(y = titleTop)
          .graphicsLayer {
            alpha = titleReveal
            translationY = (1f - titleReveal) * 8.dp.toPx()
          },
    )
  }
}
