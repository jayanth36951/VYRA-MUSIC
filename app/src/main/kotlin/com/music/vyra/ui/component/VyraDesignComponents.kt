package vyra.music.nikk21.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.ui.theme.NothingFonts
import vyra.music.nikk21.ui.theme.NothingRed
import vyra.music.nikk21.ui.theme.VyraMotion
import vyra.music.nikk21.ui.theme.VyraArtworkShape
import vyra.music.nikk21.ui.theme.VyraCardStyle
import vyra.music.nikk21.ui.theme.VyraDesignSystem
import vyra.music.nikk21.ui.theme.VyraThemeRuntimeState
import vyra.music.nikk21.utils.makeTimeString
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun VyraThemeRuntimeState.cardShape(): Shape =
  when (effectiveCardStyle) {
    VyraCardStyle.BORDERED ->
      if (isTerminal) RoundedCornerShape(8.dp) else RoundedCornerShape(cornerRadiusDp.dp)
    else -> RoundedCornerShape(cornerRadiusDp.coerceIn(4f, 32f).dp)
  }

fun VyraThemeRuntimeState.artworkShape(): Shape =
  when (effectiveArtworkShape) {
    VyraArtworkShape.CIRCLE,
    VyraArtworkShape.VINYL -> CircleShape
    VyraArtworkShape.SHARP -> RoundedCornerShape(4.dp)
    else -> RoundedCornerShape(cornerRadiusDp.coerceIn(8f, 28f).dp)
  }

/**
 * Full-screen ambient background driven by the active [VyraDesignSystem].
 * Applies subtle atmospheric motion, speaker dots, terminal grids, pastel bokeh,
 * or frosted glass depth while respecting reduced-motion & speed controls.
 */
@Composable
fun VyraThemedBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  val animate = vyra.shouldAnimate
  val durationMs = (5500 / vyra.animationSpeed).toInt().coerceIn(2000, 12000)

  val phase =
    if (animate) {
      val infinite = rememberInfiniteTransition(label = "vyraBgMotion")
      infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "bgPhase",
      ).value
    } else {
      0.35f
    }

  Box(modifier = modifier.fillMaxSize().background(colors.background)) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val intensity = vyra.gradientIntensity.coerceIn(0f, 1f)
      val stops = vyra.preset.gradientColors

      when (vyra.designSystem) {
        VyraDesignSystem.RADIO_STUDIO -> {
          drawRect(
            brush =
              Brush.verticalGradient(
                colors =
                  listOf(
                    colors.surface,
                    colors.background,
                    colors.surfaceVariant.copy(alpha = 0.7f),
                  ),
              ),
          )
          // Subtle recessed studio speaker dots at top corners
          val dotColor = colors.onSurface.copy(alpha = 0.06f)
          val step = 18.dp.toPx()
          var y = 16.dp.toPx()
          while (y < h * 0.25f) {
            var x = 16.dp.toPx()
            while (x < w) {
              drawCircle(dotColor, radius = 1.1.dp.toPx(), center = Offset(x, y))
              x += step
            }
            y += step
          }
        }

        VyraDesignSystem.IPHONE -> {
          if (intensity > 0.05f) {
            drawRect(
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      colors.primary.copy(alpha = 0.10f * intensity),
                      Color.Transparent,
                    ),
                  center = Offset(w * 0.85f, h * 0.08f),
                  radius = w * 0.9f,
                ),
            )
          }
        }

        VyraDesignSystem.NOTHING -> {
          val dotColor = colors.onBackground.copy(alpha = 0.055f)
          val step = 22.dp.toPx()
          var y = step
          while (y < h) {
            var x = step
            while (x < w) {
              drawCircle(dotColor, radius = 0.9.dp.toPx(), center = Offset(x, y))
              x += step
            }
            y += step
          }
        }

        VyraDesignSystem.TERMINAL -> {
          val gridColor = colors.primary.copy(alpha = 0.06f)
          val cell = 28.dp.toPx()
          var gx = 0f
          while (gx < w) {
            drawLine(gridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += cell
          }
          var gy = 0f
          while (gy < h) {
            drawLine(gridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += cell
          }
          if (animate && intensity > 0.05f) {
            val scanY = h * phase
            drawRect(
              brush =
                Brush.verticalGradient(
                  colors =
                    listOf(
                      Color.Transparent,
                      colors.primary.copy(alpha = 0.09f * intensity),
                      Color.Transparent,
                    ),
                  startY = (scanY - 40.dp.toPx()).coerceAtLeast(0f),
                  endY = (scanY + 40.dp.toPx()).coerceAtMost(h),
                ),
            )
          }
        }

        VyraDesignSystem.PINK_AESTHETIC -> {
          val g0 = stops.getOrElse(0) { colors.primary }.copy(alpha = 0.22f * intensity + 0.08f)
          val g1 = stops.getOrElse(1) { colors.secondary }.copy(alpha = 0.16f * intensity + 0.06f)
          drawRect(brush = Brush.verticalGradient(listOf(g0, colors.background, g1)))
          val sparkleAlpha = (0.14f + 0.12f * intensity)
          for (i in 0 until 7) {
            val bx = w * ((0.12f + i * 0.14f) % 0.92f)
            val by = h * (((i * 0.17f + phase * 0.25f) % 0.92f))
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors = listOf(Color.White.copy(alpha = sparkleAlpha), Color.Transparent),
                  center = Offset(bx, by),
                  radius = 38.dp.toPx(),
                ),
              radius = 38.dp.toPx(),
              center = Offset(bx, by),
            )
          }
        }

        VyraDesignSystem.DARK_LUXURY -> {
          val glow = stops.getOrElse(0) { colors.primary }.copy(alpha = 0.16f * intensity)
          drawRect(
            brush =
              Brush.radialGradient(
                colors = listOf(glow, Color.Transparent),
                center = Offset(w * 0.5f, h * 0.12f),
                radius = w * 0.85f,
              ),
          )
        }

        VyraDesignSystem.GLASSMORPHISM -> {
          val a0 = stops.getOrElse(0) { colors.primary }
          val a1 = stops.getOrElse(1) { colors.secondary }
          val offsetAngle = phase * 2f * PI.toFloat()
          val cx1 = w * (0.25f + 0.12f * cos(offsetAngle))
          val cy1 = h * (0.18f + 0.06f * sin(offsetAngle))
          val cx2 = w * (0.78f - 0.12f * cos(offsetAngle))
          val cy2 = h * (0.55f + 0.08f * cos(offsetAngle))
          drawCircle(
            brush = Brush.radialGradient(listOf(a0.copy(alpha = 0.22f * intensity), Color.Transparent), center = Offset(cx1, cy1), radius = w * 0.72f),
            radius = w * 0.72f,
            center = Offset(cx1, cy1),
          )
          drawCircle(
            brush = Brush.radialGradient(listOf(a1.copy(alpha = 0.18f * intensity), Color.Transparent), center = Offset(cx2, cy2), radius = w * 0.68f),
            radius = w * 0.68f,
            center = Offset(cx2, cy2),
          )
        }

        VyraDesignSystem.MINIMAL_CLASSIC -> {
          if (intensity > 0.05f) {
            drawRect(
              brush =
                Brush.verticalGradient(
                  colors =
                    listOf(
                      colors.primary.copy(alpha = 0.07f * intensity),
                      Color.Transparent,
                    ),
                ),
            )
          }
        }
      }
    }

    content()
  }
}

/**
 * Multi-style themed surface/card adapting borders, glass translucency, corner radius,
 * and neumorphic depth based on the active [VyraThemeRuntimeState].
 */
@Composable
fun VyraThemedCard(
  modifier: Modifier = Modifier,
  shape: Shape? = null,
  containerColor: Color? = null,
  highlighted: Boolean = false,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  val resolvedShape = shape ?: vyra.cardShape()
  val cardStyle = vyra.effectiveCardStyle

  val baseColor =
    containerColor
      ?: when {
        highlighted -> colors.primaryContainer.copy(alpha = 0.45f)
        vyra.isTerminal -> Color(0xFF0A100D)
        vyra.isGlassMode || cardStyle == VyraCardStyle.GLASS ->
          if (vyra.preset.isDark) Color.White.copy(alpha = 0.09f)
          else Color.White.copy(alpha = 0.62f)
        vyra.isPinkAesthetic ->
          if (vyra.preset.isDark) colors.surfaceContainer.copy(alpha = 0.85f)
          else Color.White.copy(alpha = 0.84f)
        vyra.isRadioStudio -> Color(0xFFF6F7F9)
        else -> colors.surfaceContainerHigh
      }

  val border =
    when {
      highlighted -> BorderStroke(1.2.dp, colors.primary.copy(alpha = 0.65f))
      vyra.isTerminal -> BorderStroke(1.dp, colors.primary.copy(alpha = 0.42f))
      vyra.isNothingSystem -> BorderStroke(1.dp, colors.outline)
      vyra.isDarkLuxury -> BorderStroke(0.9.dp, colors.primary.copy(alpha = 0.35f))
      vyra.isGlassMode || cardStyle == VyraCardStyle.GLASS ->
        BorderStroke(1.dp, Color.White.copy(alpha = if (vyra.preset.isDark) 0.16f else 0.72f))
      vyra.isRadioStudio || cardStyle == VyraCardStyle.NEUMORPHIC ->
        BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
      cardStyle == VyraCardStyle.BORDERED -> BorderStroke(1.dp, colors.outline.copy(alpha = 0.45f))
      else -> null
    }

  val shadow =
    when {
      vyra.isNothingSystem || vyra.isTerminal || cardStyle == VyraCardStyle.FLAT -> 0.dp
      cardStyle == VyraCardStyle.NEUMORPHIC || vyra.isRadioStudio ->
        (8f * vyra.shadowIntensity).dp
      else -> (4f * vyra.shadowIntensity).dp
    }

  Surface(
    modifier =
      modifier.then(
        if (shadow > 0.dp) {
          Modifier.shadow(
            elevation = shadow,
            shape = resolvedShape,
            ambientColor = colors.primary.copy(alpha = 0.14f),
            spotColor = Color.Black.copy(alpha = 0.16f),
          )
        } else Modifier,
      ).then(if (onClick != null) Modifier.clip(resolvedShape).clickable(onClick = onClick) else Modifier),
    shape = resolvedShape,
    color = baseColor,
    border = border,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
  ) {
    Column(content = content)
  }
}

/**
 * Navigation bar container styling helper so both [AppFloatingNavBar] and
 * [FloatingNavigationToolbar] look authentic in each design system.
 */
@Composable
fun vyraNavContainerColors(): Pair<Color, BorderStroke?> {
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  return when (vyra.designSystem) {
    VyraDesignSystem.RADIO_STUDIO ->
      Color(0xFFF6F7F9).copy(alpha = 0.96f) to BorderStroke(1.dp, Color(0xFFD5DAE0))
    VyraDesignSystem.IPHONE ->
      colors.surface.copy(alpha = if (vyra.preset.isDark) 0.86f else 0.92f) to
        BorderStroke(0.75.dp, colors.outline.copy(alpha = 0.22f))
    VyraDesignSystem.NOTHING ->
      colors.surface to BorderStroke(1.dp, colors.outline)
    VyraDesignSystem.TERMINAL ->
      Color(0xFF060C09).copy(alpha = 0.96f) to BorderStroke(1.dp, colors.primary.copy(alpha = 0.55f))
    VyraDesignSystem.PINK_AESTHETIC ->
      (if (vyra.preset.isDark) colors.surfaceContainer.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.86f)) to
        BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f))
    VyraDesignSystem.DARK_LUXURY ->
      colors.surfaceContainer.copy(alpha = 0.96f) to BorderStroke(0.9.dp, colors.primary.copy(alpha = 0.4f))
    VyraDesignSystem.GLASSMORPHISM ->
      (if (vyra.preset.isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.72f)) to
        BorderStroke(1.dp, Color.White.copy(alpha = if (vyra.preset.isDark) 0.24f else 0.85f))
    VyraDesignSystem.MINIMAL_CLASSIC ->
      colors.surfaceContainerHigh to BorderStroke(0.8.dp, colors.outline.copy(alpha = 0.2f))
  }
}

/**
 * Styled album artwork frame respecting [VyraArtworkShape] & [VyraDesignSystem].
 */
@Composable
fun VyraThemedArtworkFrame(
  thumbnailUrl: String?,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  isPlaying: Boolean = false,
  cornerRadiusOverride: Dp? = null,
) {
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  val shape =
    if (cornerRadiusOverride != null && vyra.effectiveArtworkShape == VyraArtworkShape.ROUNDED) {
      RoundedCornerShape(cornerRadiusOverride)
    } else {
      vyra.artworkShape()
    }

  val infinite = rememberInfiniteTransition(label = "vinylSpin")
  val rotation by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(14000, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "vinylAngle",
    )

  val spinModifier =
    if (vyra.effectiveArtworkShape == VyraArtworkShape.VINYL && isPlaying && vyra.shouldAnimate) {
      Modifier.rotate(rotation)
    } else {
      Modifier
    }

  val frameBorder =
    when {
      vyra.isTerminal -> BorderStroke(1.2.dp, colors.primary.copy(alpha = 0.65f))
      vyra.isDarkLuxury -> BorderStroke(1.dp, colors.primary.copy(alpha = 0.45f))
      vyra.isPinkAesthetic -> BorderStroke(1.5.dp, Color.White.copy(alpha = 0.78f))
      vyra.isRadioStudio -> BorderStroke(2.dp, Color.White.copy(alpha = 0.9f))
      vyra.isNothingSystem -> BorderStroke(1.dp, colors.outline)
      else -> null
    }

  Surface(
    modifier = modifier.then(spinModifier),
    shape = shape,
    color = colors.surfaceContainer,
    border = frameBorder,
    shadowElevation = if (vyra.isNothingSystem || vyra.isTerminal) 0.dp else (6f * vyra.shadowIntensity).dp,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      AsyncImage(
        model = thumbnailUrl,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(shape),
      )
      if (vyra.effectiveArtworkShape == VyraArtworkShape.VINYL) {
        Box(
          modifier =
            Modifier.align(Alignment.Center)
              .size(28.dp)
              .clip(CircleShape)
              .background(colors.background.copy(alpha = 0.9f))
              .border(2.dp, colors.outline, CircleShape),
        )
      }
      if (vyra.isTerminal) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val bracket = 12.dp.toPx()
          val stroke = 2.dp.toPx()
          val c = colors.primary
          drawLine(c, Offset(4f, 4f), Offset(bracket, 4f), stroke)
          drawLine(c, Offset(4f, 4f), Offset(4f, bracket), stroke)
          drawLine(c, Offset(size.width - bracket, size.height - 4f), Offset(size.width - 4f, size.height - 4f), stroke)
          drawLine(c, Offset(size.width - 4f, size.height - bracket), Offset(size.width - 4f, size.height - 4f), stroke)
        }
      }
    }
  }
}

// =========================================================================
// THEME-SPECIFIC FULL-SCREEN PLAYER LAYOUTS
// =========================================================================

/**
 * THEME 01 — VYRA RADIO STUDIO
 * Mobile adaptation of the white neumorphic hardware radio dashboard:
 * curved analog dial arc, toggleable frequency readout / circular album cover,
 * tactile dot-matrix circular transport controls, and animated acoustic waveform.
 */
@Composable
fun VyraRadioDialPlayer(
  title: String,
  artist: String,
  thumbnailUrl: String?,
  isPlaying: Boolean,
  position: Long,
  duration: Long,
  isLiked: Boolean,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeek: (Long) -> Unit,
  onToggleLike: () -> Unit,
  onToggleShuffle: () -> Unit,
  onToggleRepeat: () -> Unit,
  onOpenLyrics: () -> Unit,
  onOpenQueue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val vyra = LocalVyraThemeState.current
  val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
  var showDialArt by remember { mutableStateOf(false) }
  val accent = colors.primary
  val dialStrokeColor = colors.secondary
  val freqMhz = remember(title, duration) { 88.1f + (title.hashCode().and(0xFF) % 190) * 0.1f }
  var selectedPreset by remember { mutableStateOf(0) }
  val presetLabels = remember { listOf("STUDIO FM", "HI-FI", "LOUNGE", "BASS") }

  val infinite = rememberInfiniteTransition(label = "radioWave")
  val wavePhase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 6.283f,
      animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
      label = "wave",
    )

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 12.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top hardware controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = CircleShape,
          color = Color(0xFFF6F7F9),
          border = BorderStroke(1.dp, Color.White),
          shadowElevation = 4.dp,
          modifier = Modifier.size(40.dp).clip(CircleShape).clickable { showDialArt = !showDialArt },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Radio, contentDescription = "Toggle Dial", tint = colors.secondary, modifier = Modifier.size(18.dp))
          }
        }
        Surface(
          shape = CircleShape,
          color = Color(0xFFF6F7F9),
          border = BorderStroke(1.dp, Color.White),
          shadowElevation = 4.dp,
          modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onOpenQueue),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Headphones, contentDescription = "Queue", tint = colors.onSurface, modifier = Modifier.size(18.dp))
          }
        }
      }
      Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(3) { idx ->
          Box(
            modifier =
              Modifier.size(6.dp)
                .clip(CircleShape)
                .background(if (idx == 0 && isPlaying) accent else colors.onSurface.copy(alpha = 0.22f)),
          )
        }
      }
    }

    // Center circular radio dial with sweeping arc & heart badge
    Box(
      modifier = Modifier.size(276.dp),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = CircleShape,
        color = Color(0xFFF6F7F9),
        border = BorderStroke(2.dp, Color.White),
        shadowElevation = 10.dp,
        modifier =
          Modifier.size(248.dp)
            .clip(CircleShape)
            .pointerInput(duration) {
              detectTapGestures { offset ->
                if (duration > 0L) {
                  val cx = size.width / 2f
                  val cy = size.height / 2f
                  val angle = kotlin.math.atan2(offset.y - cy, offset.x - cx) * (180.0 / PI)
                  val normalized = ((angle + 135.0 + 360.0) % 360.0) / 270.0
                  if (normalized in 0.0..1.05) {
                    onSeek((normalized.coerceIn(0.0, 1.0) * duration).toLong())
                  }
                }
              }
            },
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          if (showDialArt && thumbnailUrl != null) {
            AsyncImage(
              model = thumbnailUrl,
              contentDescription = title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(196.dp).clip(CircleShape),
            )
          } else {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
              modifier = Modifier.padding(horizontal = 36.dp, vertical = 20.dp),
            ) {
              if (thumbnailUrl != null) {
                AsyncImage(
                  model = thumbnailUrl,
                  contentDescription = title,
                  contentScale = ContentScale.Crop,
                  modifier =
                    Modifier.size(54.dp)
                      .clip(CircleShape)
                      .border(1.5.dp, Color.White, CircleShape)
                      .clickable { showDialArt = !showDialArt },
                )
                Spacer(Modifier.height(8.dp))
              }
              Text(
                text = String.format("%.2f", freqMhz).replace('.', ','),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                letterSpacing = (-1).sp,
              )
              Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = accent.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = "$artist  •  ${makeTimeString(position)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Curved arc progress track & thumb knob
      Canvas(modifier = Modifier.fillMaxSize()) {
        val stroke = 4.5.dp.toPx()
        val inset = 18.dp.toPx()
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val startAngle = 145f
        val totalSweep = 250f
        drawArc(
          color = colors.onSurface.copy(alpha = 0.08f),
          startAngle = startAngle,
          sweepAngle = totalSweep,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawArc(
          color = dialStrokeColor,
          startAngle = startAngle,
          sweepAngle = totalSweep * progress,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        val thumbAngleRad = Math.toRadians((startAngle + totalSweep * progress).toDouble())
        val radius = arcSize.width / 2f
        val cx = size.width / 2f + (radius * cos(thumbAngleRad)).toFloat()
        val cy = size.height / 2f + (radius * sin(thumbAngleRad)).toFloat()
        drawCircle(Color.Black.copy(alpha = 0.14f), radius = 10.dp.toPx(), center = Offset(cx, cy + 2.dp.toPx()))
        drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(cx, cy))
        drawCircle(accent, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
      }

      // Top-right favorite hardware pill
      Surface(
        shape = CircleShape,
        color = Color(0xFFF6F7F9),
        border = BorderStroke(1.dp, Color.White),
        shadowElevation = 5.dp,
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(top = 18.dp, end = 16.dp)
            .size(38.dp)
            .clip(CircleShape)
            .clickable(onClick = onToggleLike),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = "Favorite",
            tint = if (isLiked) accent else colors.secondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    // Tactile embossed transport row
    Row(
      horizontalArrangement = Arrangement.spacedBy(22.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = Color(0xFFF6F7F9),
        border = BorderStroke(1.dp, Color.White),
        shadowElevation = 6.dp,
        modifier = Modifier.size(62.dp).clip(CircleShape).clickable(onClick = onPrevious),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = colors.onSurfaceVariant, modifier = Modifier.size(26.dp))
        }
      }

      Surface(
        shape = CircleShape,
        color = Color(0xFFF6F7F9),
        border = BorderStroke(1.5.dp, Color.White),
        shadowElevation = 8.dp,
        modifier = Modifier.size(74.dp).clip(CircleShape).clickable(onClick = onTogglePlayPause),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Play",
            tint = accent,
            modifier = Modifier.size(34.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = Color(0xFFF6F7F9),
        border = BorderStroke(1.dp, Color.White),
        shadowElevation = 6.dp,
        modifier = Modifier.size(62.dp).clip(CircleShape).clickable(onClick = onNext),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = colors.onSurfaceVariant, modifier = Modifier.size(26.dp))
        }
      }
    }

    // Bottom acoustic waveform & station preset strip
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Canvas(modifier = Modifier.fillMaxWidth().height(42.dp)) {
        val barCount = 44
        val step = size.width / barCount
        val activeColor = colors.secondary
        val inactiveColor = colors.onSurface.copy(alpha = 0.22f)
        for (i in 0 until barCount) {
          val x = step * i + step / 2f
          val envelope = sin((i.toFloat() / barCount) * PI.toFloat()).coerceAtLeast(0.15f)
          val motion =
            if (isPlaying && vyra.shouldAnimate) {
              0.55f + 0.45f * kotlin.math.abs(sin(wavePhase + i * 0.45f))
            } else {
              0.4f + 0.5f * ((i * 37) % 10) / 10f
            }
          val barHeight = size.height * envelope * motion
          val isPassed = i.toFloat() / barCount <= progress
          drawLine(
            color = if (isPassed) activeColor else inactiveColor,
            start = Offset(x, size.height / 2f - barHeight / 2f),
            end = Offset(x, size.height / 2f + barHeight / 2f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onToggleShuffle, modifier = Modifier.size(34.dp)) {
          Icon(
            Icons.Rounded.Shuffle,
            contentDescription = "Shuffle",
            tint = if (shuffleEnabled) accent else colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          presetLabels.forEachIndexed { idx, label ->
            val active = selectedPreset == idx
            Surface(
              shape = CircleShape,
              color = if (active) accent.copy(alpha = 0.16f) else Color(0xFFF6F7F9),
              border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.5f) else Color.White),
              modifier = Modifier.clip(CircleShape).clickable { selectedPreset = idx },
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) accent else colors.onSurfaceVariant,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
        Row {
          IconButton(onClick = onOpenLyrics, modifier = Modifier.size(34.dp)) {
            Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = onToggleRepeat, modifier = Modifier.size(34.dp)) {
            Icon(
              if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
              contentDescription = "Repeat",
              tint = if (repeatMode != 0) accent else colors.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

/**
 * THEME 03 / VINYL — Spinning turntable disc with tonearm, dot-matrix/serif title,
 * clean horizontal track slider & circular hardware controls.
 */
@Composable
fun VyraVinylTurntablePlayer(
  title: String,
  artist: String,
  thumbnailUrl: String?,
  isPlaying: Boolean,
  position: Long,
  duration: Long,
  isLiked: Boolean,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeek: (Long) -> Unit,
  onToggleLike: () -> Unit,
  onToggleShuffle: () -> Unit,
  onToggleRepeat: () -> Unit,
  onOpenLyrics: () -> Unit,
  onOpenQueue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
  val remaining = (duration - position).coerceAtLeast(0L)
  val armAngle by animateFloatAsState(if (isPlaying) 14f else 0f, spring(stiffness = 280f), label = "tonearm")

  val infinite = rememberInfiniteTransition(label = "cdRotate")
  val discAngle by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
      label = "discSpin",
    )

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Status header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = if (isPlaying) "• PLAYING" else "• PAUSED",
        fontFamily = if (vyra.isNothingSystem) NothingFonts.DotMatrix else colors.let { FontFamily.Monospace },
        style = MaterialTheme.typography.labelMedium,
        color = colors.onSurfaceVariant,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(onClick = onOpenLyrics, modifier = Modifier.size(34.dp)) {
          Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onOpenQueue, modifier = Modifier.size(34.dp)) {
          Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Queue", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
      }
    }

    // Vinyl disc + pivoting tonearm
    Box(modifier = Modifier.size(272.dp), contentAlignment = Alignment.Center) {
      Box(
        modifier =
          Modifier.size(246.dp)
            .rotate(if (isPlaying && vyra.shouldAnimate) discAngle else 0f)
            .clip(CircleShape)
            .background(
              Brush.radialGradient(
                listOf(Color(0xFF1F1F23), Color(0xFF0B0B0D), Color(0xFF19191D), Color(0xFF060608)),
              ),
            )
            .border(1.5.dp, colors.outline.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          for (rFrac in listOf(0.54f, 0.68f, 0.82f, 0.93f)) {
            drawCircle(
              color = Color.White.copy(alpha = 0.08f),
              radius = (size.width / 2f) * rFrac,
              style = Stroke(width = 1.dp.toPx()),
            )
          }
        }
        AsyncImage(
          model = thumbnailUrl,
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(104.dp).clip(CircleShape).border(2.dp, colors.surface, CircleShape),
        )
        Box(
          modifier =
            Modifier.size(16.dp)
              .clip(CircleShape)
              .background(colors.background)
              .border(1.dp, colors.outline, CircleShape),
        )
      }

      // Stylized tonearm at bottom-right
      Canvas(modifier = Modifier.fillMaxSize().rotate(armAngle)) {
        val pivot = Offset(size.width * 0.86f, size.height * 0.78f)
        val tip = Offset(size.width * 0.56f, size.height * 0.74f)
        drawLine(Color(0xFF3A3A3E), pivot, tip, strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(Color(0xFF28282C), radius = 12.dp.toPx(), center = pivot)
        drawCircle(colors.primary, radius = 3.5.dp.toPx(), center = pivot)
      }
    }

    // Track info + duration
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      Text(
        text = title.uppercase(),
        fontFamily = if (vyra.isNothingSystem) NothingFonts.DotMatrix else FontFamily.Default,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = "${artist.uppercase()}  -${makeTimeString(remaining)}",
        fontFamily = NothingFonts.Mono,
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    // Clean horizontal seekbar
    Slider(
      value = progress,
      onValueChange = { if (duration > 0L) onSeek((it * duration).toLong()) },
      colors =
        SliderDefaults.colors(
          thumbColor = colors.onSurface,
          activeTrackColor = colors.primary,
          inactiveTrackColor = colors.outline.copy(alpha = 0.35f),
        ),
      modifier = Modifier.fillMaxWidth(),
    )

    // 2-row circular pixel/minimal deck buttons
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = CircleShape,
          color = colors.surfaceContainer,
          border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.45f)),
          modifier = Modifier.size(56.dp).clip(CircleShape).clickable(onClick = onPrevious),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = colors.onSurface)
          }
        }
        Surface(
          shape = CircleShape,
          color = colors.surfaceContainerHigh,
          border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.65f)),
          modifier = Modifier.size(64.dp).clip(CircleShape).clickable(onClick = onTogglePlayPause),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = "Play/Pause",
              tint = colors.onSurface,
              modifier = Modifier.size(30.dp),
            )
          }
        }
        Surface(
          shape = CircleShape,
          color = colors.surfaceContainer,
          border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.45f)),
          modifier = Modifier.size(56.dp).clip(CircleShape).clickable(onClick = onNext),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = colors.onSurface)
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
        Surface(
          shape = CircleShape,
          color = if (shuffleEnabled) colors.primary.copy(alpha = 0.22f) else colors.surfaceContainer,
          border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.4f)),
          modifier = Modifier.size(50.dp).clip(CircleShape).clickable(onClick = onToggleShuffle),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (shuffleEnabled) colors.primary else colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
          }
        }
        Surface(
          shape = CircleShape,
          color = if (repeatMode != 0) colors.primary.copy(alpha = 0.22f) else colors.surfaceContainer,
          border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.4f)),
          modifier = Modifier.size(50.dp).clip(CircleShape).clickable(onClick = onToggleRepeat),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
              contentDescription = "Repeat",
              tint = if (repeatMode != 0) colors.primary else colors.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }
        Surface(
          shape = CircleShape,
          color = if (isLiked) NothingRed else colors.surfaceContainer,
          border = BorderStroke(1.dp, if (isLiked) NothingRed else colors.outline.copy(alpha = 0.4f)),
          modifier = Modifier.size(50.dp).clip(CircleShape).clickable(onClick = onToggleLike),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription = "Favorite",
              tint = if (isLiked) Color.White else colors.primary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

/**
 * THEME 04 & 05 — VYRA HACKER TERMINAL / CYBER SECURITY HUD PLAYER
 */
@Composable
fun VyraTerminalHudPlayer(
  title: String,
  artist: String,
  thumbnailUrl: String?,
  isPlaying: Boolean,
  position: Long,
  duration: Long,
  isLiked: Boolean,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeek: (Long) -> Unit,
  onToggleLike: () -> Unit,
  onToggleShuffle: () -> Unit,
  onToggleRepeat: () -> Unit,
  onOpenLyrics: () -> Unit,
  onOpenQueue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val vyra = LocalVyraThemeState.current
  val accent = colors.primary
  val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
  val infinite = rememberInfiniteTransition(label = "hudSpectrum")
  val pulse by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 6.283f,
      animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
      label = "hudPulse",
    )

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Telemetry Header
    VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "SYS.AUDIO // ${if (isPlaying) "STREAM_LIVE" else "STANDBY"}",
          fontFamily = FontFamily.Monospace,
          style = MaterialTheme.typography.labelMedium,
          color = accent,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${makeTimeString(position)} / ${makeTimeString(duration)}",
          fontFamily = FontFamily.Monospace,
          style = MaterialTheme.typography.labelSmall,
          color = colors.onSurfaceVariant,
        )
      }
    }

    // Center artwork + corner scan frame
    Box(
      modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
      contentAlignment = Alignment.Center,
    ) {
      VyraThemedArtworkFrame(
        thumbnailUrl = thumbnailUrl,
        contentDescription = title,
        isPlaying = isPlaying,
        modifier = Modifier.size(236.dp),
      )
    }

    // Metadata + live digital spectrum
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "> $title",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "ARTIST: $artist",
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(onClick = onToggleLike) {
          Icon(
            if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = "Like",
            tint = if (isLiked) accent else colors.onSurfaceVariant,
          )
        }
      }

      Canvas(
        modifier =
          Modifier.fillMaxWidth()
            .height(38.dp)
            .pointerInput(duration) {
              detectTapGestures { offset ->
                if (duration > 0L) {
                  val frac = (offset.x / size.width).coerceIn(0f, 1f)
                  onSeek((frac * duration).toLong())
                }
              }
            },
      ) {
        val bars = 32
        val gap = 4.dp.toPx()
        val bw = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(2f)
        for (i in 0 until bars) {
          val amp =
            if (isPlaying && vyra.shouldAnimate) {
              0.25f + 0.72f * kotlin.math.abs(sin(pulse + i * 0.55f))
            } else {
              0.22f + 0.55f * ((i * 29) % 10) / 10f
            }
          val bh = size.height * amp
          val x = i * (bw + gap)
          val passed = i.toFloat() / bars <= progress
          drawRect(
            color = if (passed) accent else accent.copy(alpha = 0.20f),
            topLeft = Offset(x, size.height - bh),
            size = Size(bw, bh),
          )
        }
      }
    }

    // Command Deck Controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onToggleShuffle) {
        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (shuffleEnabled) accent else colors.onSurfaceVariant)
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0A120E),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.clickable(onClick = onPrevious),
      ) {
        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = colors.onSurface, modifier = Modifier.padding(10.dp))
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent,
        modifier = Modifier.clickable(onClick = onTogglePlayPause),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = "Play",
            tint = colors.onPrimary,
          )
          Text(
            text = if (isPlaying) "PAUSE" else "EXEC",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = colors.onPrimary,
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF0A120E),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier.clickable(onClick = onNext),
      ) {
        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = colors.onSurface, modifier = Modifier.padding(10.dp))
      }
      IconButton(onClick = onToggleRepeat) {
        Icon(
          if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
          contentDescription = "Repeat",
          tint = if (repeatMode != 0) accent else colors.onSurfaceVariant,
        )
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "[ LYRICS ]",
        fontFamily = FontFamily.Monospace,
        style = MaterialTheme.typography.labelMedium,
        color = accent,
        modifier = Modifier.clickable(onClick = onOpenLyrics).padding(vertical = 4.dp),
      )
      Text(
        text = "[ QUEUE ]",
        fontFamily = FontFamily.Monospace,
        style = MaterialTheme.typography.labelMedium,
        color = accent,
        modifier = Modifier.clickable(onClick = onOpenQueue).padding(vertical = 4.dp),
      )
    }
  }
}

/**
 * THEME 02 — VYRA iPHONE EXPERIENCE PLAYER
 * Clean bright/dark Apple card typography, acoustic waveform scrubber, dark high-contrast circular Play/Pause.
 */
@Composable
fun VyraIosCleanPlayer(
  title: String,
  artist: String,
  thumbnailUrl: String?,
  isPlaying: Boolean,
  position: Long,
  duration: Long,
  isLiked: Boolean,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeek: (Long) -> Unit,
  onToggleLike: () -> Unit,
  onToggleShuffle: () -> Unit,
  onToggleRepeat: () -> Unit,
  onOpenLyrics: () -> Unit,
  onOpenQueue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onOpenLyrics) {
        Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = colors.onSurfaceVariant)
      }
      Text(
        text = "Now Playing",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface,
      )
      IconButton(onClick = onOpenQueue) {
        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Queue", tint = colors.onSurfaceVariant)
      }
    }

    VyraThemedArtworkFrame(
      thumbnailUrl = thumbnailUrl,
      contentDescription = title,
      isPlaying = isPlaying,
      cornerRadiusOverride = 20.dp,
      modifier = Modifier.fillMaxWidth(0.84f).aspectRatio(1f),
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onToggleLike) {
        Icon(
          if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = "Favorite",
          tint = if (isLiked) colors.primary else colors.onSurfaceVariant,
        )
      }
      Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = artist,
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onOpenQueue) {
        Icon(Icons.Rounded.GraphicEq, contentDescription = "Wave", tint = colors.onSurfaceVariant)
      }
    }

    // Acoustic waveform scrubber
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Canvas(
        modifier =
          Modifier.fillMaxWidth()
            .height(34.dp)
            .pointerInput(duration) {
              detectTapGestures { offset ->
                if (duration > 0L) onSeek(((offset.x / size.width).coerceIn(0f, 1f) * duration).toLong())
              }
            },
      ) {
        val count = 48
        val step = size.width / count
        for (i in 0 until count) {
          val hFrac = 0.25f + 0.72f * (((i * 53 + 17) % 13) / 13f)
          val bh = size.height * hFrac
          val x = i * step + step / 2f
          val passed = i.toFloat() / count <= progress
          drawLine(
            color = if (passed) colors.onSurface else colors.onSurface.copy(alpha = 0.22f),
            start = Offset(x, size.height / 2f - bh / 2f),
            end = Offset(x, size.height / 2f + bh / 2f),
            strokeWidth = 2.2.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(makeTimeString(position), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        Text(makeTimeString(duration), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onToggleShuffle) {
        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (shuffleEnabled) colors.primary else colors.onSurfaceVariant)
      }
      IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = colors.onSurface, modifier = Modifier.size(30.dp))
      }
      Surface(
        shape = CircleShape,
        color = colors.onSurface,
        shadowElevation = 6.dp,
        modifier = Modifier.size(66.dp).clip(CircleShape).clickable(onClick = onTogglePlayPause),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = "Play/Pause",
            tint = colors.surface,
            modifier = Modifier.size(32.dp),
          )
        }
      }
      IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
        Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = colors.onSurface, modifier = Modifier.size(30.dp))
      }
      IconButton(onClick = onToggleRepeat) {
        Icon(
          if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
          contentDescription = "Repeat",
          tint = if (repeatMode != 0) colors.primary else colors.onSurfaceVariant,
        )
      }
    }
  }
}

/**
 * THEME 06 & 07 — VYRA BABY PINK DOLL / BARBIE DREAM GLOSSY PLAYER
 */
@Composable
fun VyraPinkGlossyPlayer(
  title: String,
  artist: String,
  thumbnailUrl: String?,
  isPlaying: Boolean,
  position: Long,
  duration: Long,
  isLiked: Boolean,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeek: (Long) -> Unit,
  onToggleLike: () -> Unit,
  onToggleShuffle: () -> Unit,
  onToggleRepeat: () -> Unit,
  onOpenLyrics: () -> Unit,
  onOpenQueue: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val vyra = LocalVyraThemeState.current
  val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

  Column(
    modifier = modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Surface(
      shape = CircleShape,
      color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.14f else 0.72f),
      border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
        Text(
          text = vyra.preset.name,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
        )
      }
    }

    VyraThemedArtworkFrame(
      thumbnailUrl = thumbnailUrl,
      contentDescription = title,
      isPlaying = isPlaying,
      cornerRadiusOverride = 28.dp,
      modifier = Modifier.fillMaxWidth(0.84f).aspectRatio(1f),
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = colors.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = artist,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
      Slider(
        value = progress,
        onValueChange = { if (duration > 0L) onSeek((it * duration).toLong()) },
        colors =
          SliderDefaults.colors(
            thumbColor = colors.primary,
            activeTrackColor = colors.primary,
            inactiveTrackColor = Color.White.copy(alpha = 0.5f),
          ),
      )
      Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(makeTimeString(position), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
        Text(makeTimeString(duration), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.12f else 0.72f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
        modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onToggleShuffle),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (shuffleEnabled) colors.primary else colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
      }
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.12f else 0.76f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
        modifier = Modifier.size(50.dp).clip(CircleShape).clickable(onClick = onPrevious),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = colors.onSurface)
        }
      }
      Surface(
        shape = CircleShape,
        color = colors.primary,
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.88f)),
        shadowElevation = 8.dp,
        modifier = Modifier.size(68.dp).clip(CircleShape).clickable(onClick = onTogglePlayPause),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = "Play/Pause",
            tint = colors.onPrimary,
            modifier = Modifier.size(34.dp),
          )
        }
      }
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.12f else 0.76f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f)),
        modifier = Modifier.size(50.dp).clip(CircleShape).clickable(onClick = onNext),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = colors.onSurface)
        }
      }
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.12f else 0.72f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
        modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onToggleLike),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = "Favorite",
            tint = if (isLiked) colors.primary else colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.10f else 0.65f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
        modifier = Modifier.clip(CircleShape).clickable(onClick = onOpenLyrics),
      ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
          Text("Lyrics", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
        }
      }
      Surface(
        shape = CircleShape,
        color = Color.White.copy(alpha = if (vyra.preset.isDark) 0.10f else 0.65f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.75f)),
        modifier = Modifier.clip(CircleShape).clickable(onClick = onOpenQueue),
      ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
          Text("Queue", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
        }
      }
    }
  }
}

/**
 * Reusable tactile press-scale feedback modifier that honors the active
 * [VyraThemeRuntimeState] animation level, reduced motion, and speed controls.
 */
fun Modifier.vyraPressScale(
  pressed: Boolean,
  enabled: Boolean = true,
): Modifier = composed {
  val vyra = LocalVyraThemeState.current
  val targetScale =
    if (enabled && pressed) VyraMotion.pressScale(vyra) else 1f
  val scale by
    animateFloatAsState(
      targetValue = targetScale,
      animationSpec =
        if (vyra.shouldAnimate) spring(dampingRatio = 0.62f, stiffness = 520f)
        else tween(durationMillis = 0),
      label = "vyraPressScale",
    )
  this.graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

/**
 * Clickable modifier with integrated tactile press-scale feedback driven by [VyraMotion].
 */
fun Modifier.vyraPressScaleClickable(
  enabled: Boolean = true,
  onClick: () -> Unit,
): Modifier = composed {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  this.vyraPressScale(pressed = isPressed, enabled = enabled)
    .clickable(
      interactionSource = interactionSource,
      indication = null,
      enabled = enabled,
      onClick = onClick,
    )
}
