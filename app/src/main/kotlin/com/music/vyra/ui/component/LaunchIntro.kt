package vyra.music.nikk21.ui.component

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

private const val LaunchIntroDurationMs = 5_000
private const val LaunchIntroSafetyTimeoutMs = 6_500L

private val HoloRigEasing = CubicBezierEasing(0.45f, 0.05f, 0.55f, 0.95f)
private val HoloGlareEasing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)

private val BgTop = Color(0xFF0F1636)
private val BgMid = Color(0xFF070A1C)
private val BgBottom = Color(0xFF0C0620)

private val CyanGlow = Color(0xFF22D3EE)
private val CyanLight = Color(0xFF67E8F9)
private val SkyBlue = Color(0xFF38BDF8)
private val CyanDeep = Color(0xFF06B6D4)
private val IndigoGlow = Color(0xFF818CF8)
private val VioletGlow = Color(0xFFA855F7)
private val VioletLight = Color(0xFFC084FC)
private val FuchsiaGlow = Color(0xFFE879F9)
private val PinkGlow = Color(0xFFEC4899)
private val PinkLight = Color(0xFFF472B6)

private data class SparkSpec(
  val xFraction: Float,
  val yFraction: Float,
  val radiusDp: Float,
  val color: Color,
  val delayFraction: Float,
)

private data class EqBarSpec(
  val x: Float,
  val y: Float,
  val width: Float,
  val height: Float,
  val cornerRadius: Float,
  val delayFraction: Float,
  val keyframes: List<Pair<Float, Float>>,
)

private val LaunchSparks =
  listOf(
    SparkSpec(0.20f, 0.32f, 2.0f, CyanGlow, 0.3f / 5f),
    SparkSpec(0.82f, 0.38f, 1.5f, VioletLight, 1.4f / 5f),
    SparkSpec(0.28f, 0.72f, 2.5f, CyanGlow, 2.2f / 5f),
    SparkSpec(0.75f, 0.68f, 1.5f, PinkLight, 3.3f / 5f),
    SparkSpec(0.48f, 0.22f, 1.5f, CyanGlow, 4.0f / 5f),
  )

private val EqWaveOuter = listOf(0f to 0.75f, 0.20f to 1.40f, 0.42f to 0.85f, 0.60f to 1.60f, 0.80f to 0.90f, 1f to 0.75f)
private val EqWaveMid = listOf(0f to 0.68f, 0.22f to 1.32f, 0.44f to 0.80f, 0.60f to 1.45f, 0.82f to 0.82f, 1f to 0.68f)
private val EqWaveInner = listOf(0f to 0.74f, 0.24f to 1.20f, 0.46f to 0.86f, 0.60f to 1.35f, 0.84f to 0.86f, 1f to 0.74f)
private val EqWavePeak = listOf(0f to 0.80f, 0.24f to 1.16f, 0.46f to 0.90f, 0.60f to 1.28f, 0.84f to 0.92f, 1f to 0.80f)

private val EqBars =
  listOf(
    EqBarSpec(184f, 244f, 12f, 24f, 6.0f, 0.00f / 5f, EqWaveOuter),
    EqBarSpec(206f, 226f, 13f, 60f, 6.5f, 0.10f / 5f, EqWaveMid),
    EqBarSpec(229f, 206f, 14f, 100f, 7.0f, 0.20f / 5f, EqWaveInner),
    EqBarSpec(253f, 186f, 15f, 140f, 7.5f, 0.30f / 5f, EqWavePeak),
    EqBarSpec(278f, 210f, 14f, 92f, 7.0f, 0.20f / 5f, EqWaveInner),
    EqBarSpec(302f, 230f, 13f, 52f, 6.5f, 0.10f / 5f, EqWaveMid),
    EqBarSpec(325f, 246f, 11f, 20f, 5.5f, 0.00f / 5f, EqWaveOuter),
  )

/**
 * Full-screen native Jetpack Compose Holographic 3D App Logo startup animation (5.0s).
 *
 * Recreates the layered frosted icy-glass squircle, counter-rotating cyan & violet orbital rings,
 * crystalline 3D play triangle, 7 pulsing gradient equalizer bars, sweeping holographic sheen,
 * aurora ambient orbs, floating sparks, bottom progress bar, and interactive drag-to-tilt parallax.
 *
 * - Runs 100% offline with instant first frame (no WebView or video decoder overhead).
 * - Tap anywhere or press Back to skip immediately.
 * - Automatically finishes after 5.0s, on ON_STOP, or via the hard safety timeout.
 */
@Composable
fun LaunchIntro(onFinished: () -> Unit, modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val activity = remember(context) { context as? Activity }
  val lifecycleOwner = LocalLifecycleOwner.current
  val currentOnFinished by rememberUpdatedState(onFinished)

  var finishing by remember { mutableStateOf(false) }
  val progress = remember { Animatable(0f) }

  var touchTiltX by remember { mutableFloatStateOf(0f) }
  var touchTiltY by remember { mutableFloatStateOf(0f) }

  val finish = remember {
    {
      if (!finishing) {
        finishing = true
        currentOnFinished()
      }
    }
  }

  // Drive the 5.0s choreographed startup timeline.
  LaunchedEffect(Unit) {
    progress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = LaunchIntroDurationMs, easing = LinearEasing),
    )
    finish()
  }

  // Hard safety timeout so nothing can stall app startup.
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

  HolographicLogoStage(
    t = progress.value,
    touchTiltX = touchTiltX,
    touchTiltY = touchTiltY,
    modifier =
      modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectTapGestures(onTap = { finish() })
        }
        .pointerInput(Unit) {
          detectDragGestures(
            onDragEnd = {
              touchTiltX = 0f
              touchTiltY = 0f
            },
            onDragCancel = {
              touchTiltX = 0f
              touchTiltY = 0f
            },
            onDrag = { change, _ ->
              change.consume()
              val nx = (change.position.x / size.width.coerceAtLeast(1) - 0.5f).coerceIn(-0.5f, 0.5f)
              val ny = (change.position.y / size.height.coerceAtLeast(1) - 0.5f).coerceIn(-0.5f, 0.5f)
              touchTiltY = nx * 36f
              touchTiltX = -ny * 36f
            },
          )
        },
  )
}

@Composable
private fun HolographicLogoStage(
  t: Float,
  touchTiltX: Float,
  touchTiltY: Float,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current.density

  // Choreographed 3D camera motion (matches the HTML keyframes, settling upright at 100% for fade-out).
  val rotX =
    sampleKeyframes(
      t = t,
      points =
        listOf(
          0.00f to -18f,
          0.18f to 10f,
          0.38f to 5f,
          0.58f to -10f,
          0.78f to 8f,
          1.00f to 0f,
        ),
      segmentEasing = { HoloRigEasing.transform(it) },
    ) + touchTiltX
  val rotY =
    sampleKeyframes(
      t = t,
      points =
        listOf(
          0.00f to -28f,
          0.18f to 16f,
          0.38f to -14f,
          0.58f to 18f,
          0.78f to -8f,
          1.00f to 0f,
        ),
      segmentEasing = { HoloRigEasing.transform(it) },
    ) + touchTiltY
  val rotZ =
    sampleKeyframes(
      t = t,
      points =
        listOf(
          0.00f to -4.0f,
          0.18f to 2.0f,
          0.38f to -1.5f,
          0.58f to 1.8f,
          0.78f to -0.6f,
          1.00f to 0.0f,
        ),
      segmentEasing = { HoloRigEasing.transform(it) },
    )
  val rigScale =
    sampleKeyframes(
      t = t,
      points =
        listOf(
          0.00f to 0.82f,
          0.18f to 1.03f,
          0.38f to 1.05f,
          0.58f to 1.04f,
          0.78f to 1.00f,
          1.00f to 1.02f,
        ),
      segmentEasing = { HoloRigEasing.transform(it) },
    )
  val rigTranslateYDp =
    sampleKeyframes(
      t = t,
      points =
        listOf(
          0.00f to 18f,
          0.18f to -6f,
          0.38f to -10f,
          0.58f to -4f,
          0.78f to 4f,
          1.00f to 0f,
        ),
      segmentEasing = { HoloRigEasing.transform(it) },
    )

  // Normalized parallax factors derived from the active 3D tilt angle for true depth separation.
  val parallaxX = sin(rotY * PI / 180.0).toFloat()
  val parallaxY = -sin(rotX * PI / 180.0).toFloat()

  val rigLayer = rememberGraphicsLayer()

  Box(
    modifier =
      modifier.background(
        Brush.linearGradient(
          colorStops =
            arrayOf(
              0.00f to BgTop,
              0.48f to BgMid,
              1.00f to BgBottom,
            ),
        ),
      ),
    contentAlignment = Alignment.Center,
  ) {
    // Full-bleed Aurora Orbs & Floating Holographic Sparks behind the 3D logo.
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawAmbientBackdrop(t)
    }

    // 3D Layered Logo Rig (76% of the smaller viewport dimension so it fits portrait & landscape).
    Canvas(modifier = Modifier.fillMaxSize()) {
      val rigSizePx = (size.minDimension * 0.76f).roundToInt()
      if (rigSizePx > 0) {
        rigLayer.clip = false
        rigLayer.rotationX = rotX
        rigLayer.rotationY = rotY
        rigLayer.rotationZ = rotZ
        rigLayer.scaleX = rigScale
        rigLayer.scaleY = rigScale
        rigLayer.translationY = rigTranslateYDp * density
        rigLayer.cameraDistance = 14f * density
        rigLayer.pivotOffset = Offset(rigSizePx * 0.5f, rigSizePx * 0.5f)
        rigLayer.record(size = IntSize(rigSizePx, rigSizePx)) {
          // Layer 1: Translucent Frosted Icy-Glass Squircle Base + Glare Beam (Z = 0dp)
          drawSquircleGlassBase(t)

          // Layer 2: Counter-Rotating Orbital Ring A — Electric Cyan (Z = 16)
          withTransform({
            translate(
              left = parallaxX * 16f * density * 0.30f,
              top = parallaxY * 16f * density * 0.30f,
            )
            scale(scaleX = 1.01f, scaleY = 1.01f)
          }) {
            drawCyanOrbitalRing(t)
          }

          // Layer 3: Crystalline Play Triangle Ambient Shadow (Z = 20)
          withTransform({
            translate(
              left = parallaxX * 20f * density * 0.30f,
              top = parallaxY * 20f * density * 0.30f + 2f * density,
            )
          }) {
            drawTriangleDepthShadow()
          }

          // Layer 4: Elevated Crystalline 3D Play Triangle (Z = 42)
          withTransform({
            translate(
              left = parallaxX * 42f * density * 0.30f,
              top = parallaxY * 42f * density * 0.30f,
            )
            scale(scaleX = 1.03f, scaleY = 1.03f)
          }) {
            drawCrystalPlayTriangle()
          }

          // Layer 5: Floating 7 Gradient Equalizer Bars (Z = 66)
          withTransform({
            translate(
              left = parallaxX * 62f * density * 0.30f,
              top = parallaxY * 62f * density * 0.30f,
            )
            scale(scaleX = 1.04f, scaleY = 1.04f)
          }) {
            drawEqualizerBars(t)
          }

          // Layer 6: Counter-Rotating Orbital Ring B — Neon Violet / Magenta (Z = 56)
          withTransform({
            translate(
              left = parallaxX * 52f * density * 0.30f,
              top = parallaxY * 52f * density * 0.30f,
            )
            scale(scaleX = 1.03f, scaleY = 1.03f)
          }) {
            drawVioletOrbitalRing(t)
          }
        }
        translate(
          left = (size.width - rigSizePx) * 0.5f,
          top = (size.height - rigSizePx) * 0.5f,
        ) {
          drawLayer(rigLayer)
        }
      }
    }

    // Subtle Loop Progress Bar along the bottom edge.
    Box(
      modifier =
        Modifier
          .align(Alignment.BottomCenter)
          .navigationBarsPadding()
          .padding(bottom = 28.dp)
          .fillMaxWidth(0.44f)
          .height(3.dp)
          .clip(RoundedCornerShape(percent = 50))
          .background(Color.White.copy(alpha = 0.12f)),
    ) {
      Box(
        modifier =
          Modifier
            .fillMaxWidth(t.coerceIn(0f, 1f))
            .height(3.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(
              Brush.horizontalGradient(
                colors = listOf(CyanGlow, IndigoGlow, FuchsiaGlow),
              ),
            ),
      )
    }
  }
}

private fun DrawScope.drawAmbientBackdrop(t: Float) {
  // Subtle ambient radial accents matching the HTML body background.
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(CyanGlow.copy(alpha = 0.14f), Color.Transparent),
        center = Offset(size.width * 0.20f, size.height * 0.20f),
        radius = size.width * 0.85f,
      ),
    center = Offset(size.width * 0.20f, size.height * 0.20f),
    radius = size.width * 0.85f,
  )
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(VioletGlow.copy(alpha = 0.16f), Color.Transparent),
        center = Offset(size.width * 0.80f, size.height * 0.80f),
        radius = size.width * 0.90f,
      ),
    center = Offset(size.width * 0.80f, size.height * 0.80f),
    radius = size.width * 0.90f,
  )

  // Floating drifting Aurora Orbs.
  fun drawOrb(
    cxFraction: Float,
    cyFraction: Float,
    radius: Float,
    color: Color,
    peakAlpha: Float,
    phaseOffset: Float,
  ) {
    val wave = (0.5f - 0.5f * cos(2.0 * PI * (t + phaseOffset))).toFloat()
    val dx = 16.dp.toPx() * wave
    val dy = -18.dp.toPx() * wave
    val s = 1f + 0.12f * wave
    val alpha = peakAlpha * (0.48f + 0.24f * wave)
    val c = Offset(size.width * cxFraction + dx, size.height * cyFraction + dy)
    val r = radius * s
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(color.copy(alpha = alpha), Color.Transparent),
          center = c,
          radius = r,
        ),
      center = c,
      radius = r,
    )
  }

  drawOrb(0.14f, 0.24f, size.width * 0.58f, CyanGlow, 0.52f, 0.0f)
  drawOrb(0.86f, 0.76f, size.width * 0.64f, VioletGlow, 0.56f, 0.5f)
  drawOrb(0.48f, 0.52f, size.width * 0.42f, PinkGlow, 0.28f, 0.24f)

  // 5 Floating Holographic Sparks.
  LaunchSparks.forEach { spark ->
    val p = (t + 1f - spark.delayFraction) % 1f
    val alpha =
      when {
        p < 0.30f -> (p / 0.30f) * 0.90f
        p < 0.65f -> 0.90f - ((p - 0.30f) / 0.35f) * 0.35f
        else -> 0.55f * (1f - (p - 0.65f) / 0.35f)
      }.coerceIn(0f, 1f)
    val yOffset =
      when {
        p < 0.65f -> (12f - 36f * (p / 0.65f)).dp.toPx()
        else -> (-24f - 18f * ((p - 0.65f) / 0.35f)).dp.toPx()
      }
    val sparkScale =
      when {
        p < 0.65f -> 0.6f + 0.6f * (p / 0.65f)
        else -> 1.2f - 0.8f * ((p - 0.65f) / 0.35f)
      }
    val baseRadius = spark.radiusDp.dp.toPx() * sparkScale
    val center = Offset(size.width * spark.xFraction, size.height * spark.yFraction + yOffset)

    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color.White.copy(alpha = alpha), spark.color.copy(alpha = alpha * 0.65f), Color.Transparent),
          center = center,
          radius = baseRadius * 2.8f,
        ),
      center = center,
      radius = baseRadius * 2.8f,
    )
  }
}

private fun DrawScope.drawSquircleGlassBase(t: Float) {
  val s = size.minDimension / 512f
  val rectLeft = 28f * s
  val rectTop = 28f * s
  val rectSize = 456f * s
  val corner = 116f * s

  // Soft outer ambient cyan shadow (feathered 10-step falloff with zero visible banding).
  for (i in 10 downTo 1) {
    val expand = i * 3.8f * s
    val falloff = (11 - i) / 10f
    drawRoundRect(
      color = Color(0xFF0EA5E9).copy(alpha = 0.018f * falloff * falloff),
      topLeft = Offset(rectLeft - expand, rectTop + 10f * s - expand),
      size = Size(rectSize + expand * 2f, rectSize + expand * 2f),
      cornerRadius = CornerRadius(corner + expand, corner + expand),
    )
  }

  val squirclePath =
    Path().apply {
      addRoundRect(
        RoundRect(
          rect = Rect(rectLeft, rectTop, rectLeft + rectSize, rectTop + rectSize),
          cornerRadius = CornerRadius(corner, corner),
        ),
      )
    }

  clipPath(squirclePath) {
    // Icy Frosted Glass Fill.
    drawRect(
      brush =
        Brush.linearGradient(
          colorStops =
            arrayOf(
              0.00f to Color(0xFFE0F2FE).copy(alpha = 0.28f),
              0.30f to Color(0xFF1E293B).copy(alpha = 0.55f),
              0.68f to Color(0xFF1E1B4B).copy(alpha = 0.62f),
              1.00f to Color(0xFF3B0764).copy(alpha = 0.55f),
            ),
          start = Offset(size.width * 0.08f, size.height * 0.06f),
          end = Offset(size.width * 0.92f, size.height * 0.94f),
        ),
    )

    // Inner Cyan Radial Glow.
    val cyanCenter = Offset(size.width * 0.25f, size.height * 0.22f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(CyanGlow.copy(alpha = 0.32f), Color.Transparent),
          center = cyanCenter,
          radius = size.width * 0.58f,
        ),
      center = cyanCenter,
      radius = size.width * 0.58f,
    )

    // Inner Violet Radial Glow.
    val violetCenter = Offset(size.width * 0.82f, size.height * 0.80f)
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(VioletLight.copy(alpha = 0.38f), Color.Transparent),
          center = violetCenter,
          radius = size.width * 0.56f,
        ),
      center = violetCenter,
      radius = size.width * 0.56f,
    )

    // Top frosted inner highlight line with smooth feathered ends.
    drawLine(
      brush =
        Brush.horizontalGradient(
          colorStops =
            arrayOf(
              0.00f to Color.Transparent,
              0.22f to Color.White.copy(alpha = 0.38f),
              0.50f to Color.White.copy(alpha = 0.48f),
              0.78f to Color.White.copy(alpha = 0.38f),
              1.00f to Color.Transparent,
            ),
          startX = 112f * s,
          endX = 400f * s,
        ),
      start = Offset(112f * s, 44f * s),
      end = Offset(400f * s, 44f * s),
      strokeWidth = 2.2f * s,
      cap = StrokeCap.Round,
    )

    // Sweeping Holographic Glass Sheen (8% to 58%).
    val glareAlpha =
      when {
        t < 0.08f -> 0f
        t < 0.18f -> (t - 0.08f) / 0.10f
        t < 0.48f -> 1f
        t < 0.58f -> 1f - (t - 0.48f) / 0.10f
        else -> 0f
      }.coerceIn(0f, 1f)
    if (glareAlpha > 0.01f) {
      val glareProgress = HoloGlareEasing.transform(((t - 0.08f) / 0.40f).coerceIn(0f, 1f))
      val beamWidth = rectSize * 0.62f
      val startX = rectLeft - beamWidth * 1.1f
      val endX = rectLeft + rectSize + beamWidth * 0.9f
      val beamX = startX + (endX - startX) * glareProgress
      rotate(degrees = 24f, pivot = Offset(beamX + beamWidth * 0.5f, size.height * 0.5f)) {
        drawRect(
          brush =
            Brush.horizontalGradient(
              colorStops =
                arrayOf(
                  0.00f to Color.Transparent,
                  0.32f to CyanGlow.copy(alpha = 0.14f * glareAlpha),
                  0.50f to Color.White.copy(alpha = 0.36f * glareAlpha),
                  0.66f to VioletLight.copy(alpha = 0.22f * glareAlpha),
                  0.78f to PinkLight.copy(alpha = 0.12f * glareAlpha),
                  1.00f to Color.Transparent,
                ),
              startX = beamX,
              endX = beamX + beamWidth,
            ),
          topLeft = Offset(beamX, -rectSize * 0.45f),
          size = Size(beamWidth, rectSize * 1.9f),
        )
      }
    }
  }

  // Iridescent Cyan-to-Magenta Beveled Rim.
  drawRoundRect(
    brush =
      Brush.linearGradient(
        colorStops =
          arrayOf(
            0.00f to CyanLight.copy(alpha = 0.95f),
            0.38f to IndigoGlow.copy(alpha = 0.72f),
            0.72f to FuchsiaGlow.copy(alpha = 0.90f),
            1.00f to CyanGlow.copy(alpha = 0.95f),
          ),
        start = Offset(0f, 0f),
        end = Offset(size.width, size.height),
      ),
    topLeft = Offset(29f * s, 29f * s),
    size = Size(454f * s, 454f * s),
    cornerRadius = CornerRadius(115f * s, 115f * s),
    style = Stroke(width = 4f * s),
  )
}

private fun DrawScope.drawCyanOrbitalRing(t: Float) {
  val s = size.minDimension / 512f
  val pivot = Offset(256f * s, 256f * s)
  val pulse = (0.5f - 0.5f * cos(2.0 * PI * t)).toFloat()
  val ringAngle = -28f + 8f * pulse
  val ringScale = 1.0f + 0.04f * pulse

  val rx = 204f * s
  val ry = 74f * s
  val ellipsePath =
    Path().apply {
      addOval(Rect(pivot.x - rx, pivot.y - ry, pivot.x + rx, pivot.y + ry))
    }

  rotate(degrees = ringAngle, pivot = pivot) {
    scale(scale = ringScale, pivot = pivot) {
      // Soft outer cyan glow pass.
      drawPath(
        path = ellipsePath,
        color = CyanGlow.copy(alpha = 0.20f),
        style = Stroke(width = 14f * s),
      )
      // Base cyan ring stroke.
      drawPath(
        path = ellipsePath,
        brush =
          Brush.linearGradient(
            colorStops =
              arrayOf(
                0.0f to CyanDeep.copy(alpha = 0.70f),
                0.5f to CyanLight.copy(alpha = 0.35f),
                1.0f to SkyBlue.copy(alpha = 0.85f),
              ),
            start = Offset(pivot.x - rx, pivot.y + ry),
            end = Offset(pivot.x + rx, pivot.y - ry),
          ),
        style = Stroke(width = 4f * s),
        alpha = 0.72f,
      )
      // Flowing bright sweeping arc.
      drawSweepArc(
        ellipsePath = ellipsePath,
        startFraction = t,
        arcFraction = 0.24f,
        strokeWidth = 6.5f * s,
        glowColor = CyanGlow,
        midColor = CyanLight,
      )
      // Glowing particle node at (460, 256).
      drawGlowNode(Offset(460f * s, 256f * s), 5f * s, CyanGlow)
    }
  }
}

private fun DrawScope.drawVioletOrbitalRing(t: Float) {
  val s = size.minDimension / 512f
  val pivot = Offset(256f * s, 256f * s)
  val pulse = (0.5f - 0.5f * cos(2.0 * PI * t)).toFloat()
  val ringAngle = 32f - 8f * pulse
  val ringScale = 1.0f - 0.03f * pulse

  val rx = 184f * s
  val ry = 60f * s
  val ellipsePath =
    Path().apply {
      addOval(Rect(pivot.x - rx, pivot.y - ry, pivot.x + rx, pivot.y + ry))
    }

  rotate(degrees = ringAngle, pivot = pivot) {
    scale(scale = ringScale, pivot = pivot) {
      drawPath(
        path = ellipsePath,
        color = VioletLight.copy(alpha = 0.18f),
        style = Stroke(width = 13f * s),
      )
      drawPath(
        path = ellipsePath,
        brush =
          Brush.linearGradient(
            colorStops =
              arrayOf(
                0.0f to VioletLight.copy(alpha = 0.75f),
                0.5f to PinkLight.copy(alpha = 0.45f),
                1.0f to IndigoGlow.copy(alpha = 0.85f),
              ),
            start = Offset(pivot.x - rx, pivot.y - ry),
            end = Offset(pivot.x + rx, pivot.y + ry),
          ),
        style = Stroke(width = 3.5f * s),
        alpha = 0.68f,
      )
      // Counter-rotating sweeping arc.
      drawSweepArc(
        ellipsePath = ellipsePath,
        startFraction = (1f - t) % 1f,
        arcFraction = 0.22f,
        strokeWidth = 6f * s,
        glowColor = VioletLight,
        midColor = FuchsiaGlow,
      )
      // Glowing particle node at (72, 256).
      drawGlowNode(Offset(72f * s, 256f * s), 4.5f * s, VioletLight)
    }
  }
}

private fun DrawScope.drawSweepArc(
  ellipsePath: Path,
  startFraction: Float,
  arcFraction: Float,
  strokeWidth: Float,
  glowColor: Color,
  midColor: Color,
) {
  val pm = PathMeasure()
  pm.setPath(ellipsePath, true)
  val total = pm.length
  if (total <= 0f) return

  val segLen = total * arcFraction
  val startDist = (startFraction % 1f) * total
  val endDist = startDist + segLen

  val segPath = Path()
  if (endDist <= total) {
    pm.getSegment(startDist, endDist, segPath, true)
  } else {
    pm.getSegment(startDist, total, segPath, true)
    pm.getSegment(0f, endDist - total, segPath, true)
  }

  val startPos = pm.getPosition(startDist % total)
  val endPos = pm.getPosition(endDist % total)

  // Soft outer glow pass.
  drawPath(
    path = segPath,
    color = glowColor.copy(alpha = 0.35f),
    style = Stroke(width = strokeWidth * 2.2f, cap = StrokeCap.Round),
  )
  // Core gradient sweep pass.
  drawPath(
    path = segPath,
    brush =
      Brush.linearGradient(
        colorStops =
          arrayOf(
            0.00f to glowColor.copy(alpha = 0f),
            0.50f to midColor.copy(alpha = 0.92f),
            0.85f to Color.White,
            1.00f to glowColor.copy(alpha = 0.15f),
          ),
        start = startPos,
        end = endPos,
      ),
    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
  )
}

private fun DrawScope.drawGlowNode(center: Offset, radius: Float, glowColor: Color) {
  drawCircle(
    brush =
      Brush.radialGradient(
        colors = listOf(glowColor.copy(alpha = 0.75f), Color.Transparent),
        center = center,
        radius = radius * 3.6f,
      ),
    center = center,
    radius = radius * 3.6f,
  )
  drawCircle(color = Color.White, center = center, radius = radius)
}

private fun buildPlayTrianglePath(s: Float): Path =
  Path().apply {
    moveTo(164f * s, 136f * s)
    cubicTo(164f * s, 114f * s, 188f * s, 102f * s, 208f * s, 113f * s)
    lineTo(382f * s, 216f * s)
    cubicTo(402f * s, 228f * s, 402f * s, 284f * s, 382f * s, 296f * s)
    lineTo(208f * s, 399f * s)
    cubicTo(188f * s, 410f * s, 164f * s, 398f * s, 164f * s, 376f * s)
    close()
  }

private fun DrawScope.drawTriangleDepthShadow() {
  val s = size.minDimension / 512f
  val tri = buildPlayTrianglePath(s)
  drawPath(
    path = tri,
    color = SkyBlue.copy(alpha = 0.14f),
  )
  drawPath(
    path = tri,
    color = Color(0xFF0F172A).copy(alpha = 0.35f),
    style = Stroke(width = 24f * s, join = StrokeJoin.Round),
  )
  drawPath(
    path = tri,
    color = Color(0xFF0F172A).copy(alpha = 0.45f),
    style = Stroke(width = 14f * s, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawCrystalPlayTriangle() {
  val s = size.minDimension / 512f
  val tri = buildPlayTrianglePath(s)

  // Outer soft cyan-violet aura (layered).
  drawPath(
    path = tri,
    color = SkyBlue.copy(alpha = 0.10f),
    style = Stroke(width = 36f * s, join = StrokeJoin.Round),
  )
  drawPath(
    path = tri,
    color = SkyBlue.copy(alpha = 0.18f),
    style = Stroke(width = 24f * s, join = StrokeJoin.Round),
  )

  // Translucent crystalline glass triangle fill.
  drawPath(
    path = tri,
    brush =
      Brush.linearGradient(
        colorStops =
          arrayOf(
            0.00f to Color.White.copy(alpha = 0.28f),
            0.40f to CyanGlow.copy(alpha = 0.18f),
            1.00f to Color(0xFF9333EA).copy(alpha = 0.22f),
          ),
        start = Offset(size.width * 0.18f, size.height * 0.12f),
        end = Offset(size.width * 0.82f, size.height * 0.88f),
      ),
  )

  // Tight glow stroke underneath iridescent edge.
  drawPath(
    path = tri,
    color = CyanLight.copy(alpha = 0.30f),
    style = Stroke(width = 20f * s, join = StrokeJoin.Round),
  )

  // Iridescent crystalline border stroke.
  drawPath(
    path = tri,
    brush =
      Brush.linearGradient(
        colorStops =
          arrayOf(
            0.00f to Color.White.copy(alpha = 0.98f),
            0.30f to CyanLight.copy(alpha = 0.95f),
            0.68f to VioletGlow.copy(alpha = 0.95f),
            1.00f to PinkLight.copy(alpha = 0.92f),
          ),
        start = Offset(size.width * 0.12f, size.height * 0.10f),
        end = Offset(size.width * 0.88f, size.height * 0.88f),
      ),
    style = Stroke(width = 14f * s, join = StrokeJoin.Round),
  )

  // Crisp top-left specular rim highlight.
  val specularPath =
    Path().apply {
      moveTo(165f * s, 212f * s)
      lineTo(165f * s, 138f * s)
      cubicTo(165f * s, 117f * s, 188f * s, 105f * s, 207f * s, 116f * s)
      lineTo(288f * s, 164f * s)
    }
  drawPath(
    path = specularPath,
    color = Color.White.copy(alpha = 0.92f),
    style = Stroke(width = 6f * s, cap = StrokeCap.Round),
  )
}

private fun DrawScope.drawEqualizerBars(t: Float) {
  val s = size.minDimension / 512f
  val barBrush =
    Brush.verticalGradient(
      colorStops =
        arrayOf(
          0.00f to Color.White,
          0.28f to CyanLight,
          0.62f to IndigoGlow,
          1.00f to FuchsiaGlow,
        ),
      startY = 180f * s,
      endY = 335f * s,
    )

  EqBars.forEach { bar ->
    val phase = (t + 1f - bar.delayFraction) % 1f
    val scaleY = sampleKeyframes(phase, bar.keyframes) { easeInOutSine(it) }
    val w = bar.width * s
    val h = bar.height * s * scaleY
    val cx = (bar.x + bar.width * 0.5f) * s
    val cy = (bar.y + bar.height * 0.5f) * s
    val r = bar.cornerRadius * s
    val left = cx - w * 0.5f
    val top = cy - h * 0.5f

    // Soft outer glow halo around each equalizer bar.
    drawRoundRect(
      color = CyanGlow.copy(alpha = 0.24f),
      topLeft = Offset(left - 4f * s, top - 4f * s),
      size = Size(w + 8f * s, h + 8f * s),
      cornerRadius = CornerRadius(r + 4f * s, r + 4f * s),
    )
    drawRoundRect(
      brush = barBrush,
      topLeft = Offset(left, top),
      size = Size(w, h),
      cornerRadius = CornerRadius(r, r),
    )
  }
}

private fun sampleKeyframes(
  t: Float,
  points: List<Pair<Float, Float>>,
  segmentEasing: (Float) -> Float,
): Float {
  val clamped = t.coerceIn(0f, 1f)
  if (points.isEmpty()) return 0f
  if (clamped <= points.first().first) return points.first().second
  for (i in 0 until points.lastIndex) {
    val (t0, v0) = points[i]
    val (t1, v1) = points[i + 1]
    if (clamped in t0..t1) {
      val local = if (t1 > t0) (clamped - t0) / (t1 - t0) else 0f
      val eased = segmentEasing(local)
      return v0 + (v1 - v0) * eased
    }
  }
  return points.last().second
}

private fun easeInOutSine(x: Float): Float = (0.5 - 0.5 * cos(PI * x.coerceIn(0f, 1f))).toFloat()

@Preview(name = "Holographic 3D Logo Intro (Mid-Animation)", widthDp = 360, heightDp = 640)
@Composable
private fun LaunchIntroPreview() {
  HolographicLogoStage(
    t = 0.34f,
    touchTiltX = 0f,
    touchTiltY = 0f,
    modifier = Modifier.fillMaxSize(),
  )
}
