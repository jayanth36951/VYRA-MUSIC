@file:OptIn(ExperimentalMaterial3Api::class)

package vyra.music.nikk21.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.ui.theme.NothingFonts
import kotlin.math.sin

/**
 * Consistent modern Rounded icon family used across all redesigned VYRA screens.
 */
object VyraIcons {
  val Home: ImageVector = Icons.Rounded.Home
  val Discover: ImageVector = Icons.Rounded.Explore
  val Search: ImageVector = Icons.Rounded.Search
  val Library: ImageVector = Icons.Rounded.LibraryMusic
  val Profile: ImageVector = Icons.Rounded.Person
  val Settings: ImageVector = Icons.Rounded.Settings
  val History: ImageVector = Icons.Rounded.History
  val Notifications: ImageVector = Icons.Rounded.Notifications
  val Play: ImageVector = Icons.Rounded.PlayArrow
  val Pause: ImageVector = Icons.Rounded.Pause
  val Next: ImageVector = Icons.Rounded.SkipNext
  val Previous: ImageVector = Icons.Rounded.SkipPrevious
  val Shuffle: ImageVector = Icons.Rounded.Shuffle
  val Favorite: ImageVector = Icons.Rounded.Favorite
  val FavoriteOutline: ImageVector = Icons.Rounded.FavoriteBorder
  val Playlist: ImageVector = Icons.AutoMirrored.Rounded.PlaylistPlay
  val Queue: ImageVector = Icons.AutoMirrored.Rounded.QueueMusic
  val Album: ImageVector = Icons.Rounded.Album
  val Artist: ImageVector = Icons.Rounded.Person
  val Song: ImageVector = Icons.Rounded.MusicNote
  val Genre: ImageVector = Icons.Rounded.Category
  val Folder: ImageVector = Icons.Rounded.Folder
  val Download: ImageVector = Icons.Rounded.DownloadDone
  val Trending: ImageVector = Icons.Rounded.TrendingUp
  val Equalizer: ImageVector = Icons.Rounded.Equalizer
  val Waveform: ImageVector = Icons.Rounded.GraphicEq
  val Lyrics: ImageVector = Icons.Rounded.Lyrics
  val Palette: ImageVector = Icons.Rounded.Palette
  val Sparkles: ImageVector = Icons.Rounded.AutoAwesome
  val Added: ImageVector = Icons.Rounded.Schedule
  val ArrowForward: ImageVector = Icons.AutoMirrored.Rounded.ArrowForward
}

/**
 * Compact VYRA Holo Soundwave Play emblem for headers and refresh indicators.
 *
 * Official palette:
 * - Electric Cyan: #00F0FF
 * - Neon Ultraviolet: #8A2BE2
 * - Cyber Magenta: #FF007F
 * - Bright Holo White: #FFFFFF
 * - Deep Space Black: #0A0A16
 */
@Composable
fun VyraBrandMark(
  modifier: Modifier = Modifier,
  size: Dp = 26.dp,
  accentColor: Color = Color(0xFF00F0FF),
) {
  Canvas(modifier = modifier.size(size)) {
    val s = this.size.minDimension / 100f
    val cyan = Color(0xFF00F0FF)
    val ultraviolet = Color(0xFF8A2BE2)
    val magenta = Color(0xFFFF007F)
    val spaceBlack = Color(0xFF0A0A16)

    // Squircle container
    drawRoundRect(
      color = spaceBlack,
      topLeft = Offset(3f * s, 3f * s),
      size = Size(94f * s, 94f * s),
      cornerRadius = CornerRadius(24f * s, 24f * s),
    )
    drawRoundRect(
      brush =
        Brush.linearGradient(
          colors = listOf(cyan, ultraviolet, magenta),
          start = Offset(0f, 0f),
          end = Offset(this.size.width, this.size.height),
        ),
      topLeft = Offset(4f * s, 4f * s),
      size = Size(92f * s, 92f * s),
      cornerRadius = CornerRadius(23f * s, 23f * s),
      style = Stroke(width = 4.2f * s),
    )

    // Subtle dual celestial orbital ellipses
    val pivot = Offset(50f * s, 50f * s)
    val orbitPath =
      Path().apply {
        addOval(Rect(14f * s, 34f * s, 86f * s, 66f * s))
      }
    rotate(degrees = -26f, pivot = pivot) {
      drawPath(
        path = orbitPath,
        color = cyan.copy(alpha = 0.55f),
        style = Stroke(width = 2.0f * s),
      )
    }
    rotate(degrees = 26f, pivot = pivot) {
      drawPath(
        path = orbitPath,
        color = magenta.copy(alpha = 0.55f),
        style = Stroke(width = 2.0f * s),
      )
    }

    // Rounded play triangle outline
    val tri =
      Path().apply {
        moveTo(31f * s, 26f * s)
        lineTo(74f * s, 50f * s)
        lineTo(31f * s, 74f * s)
        close()
      }
    drawPath(
      path = tri,
      brush =
        Brush.linearGradient(
          colors = listOf(cyan, ultraviolet, magenta),
          start = Offset(28f * s, 24f * s),
          end = Offset(76f * s, 76f * s),
        ),
      style = Stroke(width = 5.5f * s, join = StrokeJoin.Round),
    )

    // 5-bar waveform tuned for crisp readability at 26-32dp header size
    val bars = floatArrayOf(0.32f, 0.62f, 0.92f, 0.56f, 0.30f)
    val barW = 4.0f * s
    val gap = 3.2f * s
    val totalW = bars.size * barW + (bars.size - 1) * gap
    val startX = 48.5f * s - totalW / 2f
    val barBrush =
      Brush.verticalGradient(
        colors = listOf(Color.White, cyan, ultraviolet),
        startY = 30f * s,
        endY = 70f * s,
      )
    bars.forEachIndexed { i, frac ->
      val bh = 36f * s * frac
      val x = startX + i * (barW + gap) + barW / 2f
      drawLine(
        brush = barBrush,
        start = Offset(x, 50f * s - bh / 2f),
        end = Offset(x, 50f * s + bh / 2f),
        strokeWidth = barW,
        cap = StrokeCap.Round,
      )
    }
  }
}

/**
 * Custom VYRA pull-to-refresh container with an animated crimson ring + waveform indicator.
 */
@Composable
fun VyraPullToRefreshBox(
  isRefreshing: Boolean,
  onRefresh: () -> Unit,
  modifier: Modifier = Modifier,
  state: PullToRefreshState = rememberPullToRefreshState(),
  content: @Composable () -> Unit,
) {
  val accent = MaterialTheme.colorScheme.primary
  PullToRefreshBox(
    isRefreshing = isRefreshing,
    onRefresh = onRefresh,
    modifier = modifier,
    state = state,
    indicator = {
      val progress = state.distanceFraction.coerceIn(0f, 1.2f)
      if (isRefreshing || progress > 0.05f) {
        Box(
          modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          VyraRefreshIndicator(
            isRefreshing = isRefreshing,
            pullProgress = progress,
            accentColor = accent,
          )
        }
      }
    },
    content = { content() },
  )
}

@Composable
fun VyraRefreshIndicator(
  isRefreshing: Boolean,
  pullProgress: Float,
  accentColor: Color = MaterialTheme.colorScheme.primary,
) {
  val infinite = rememberInfiniteTransition(label = "vyraRefresh")
  val phase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(900, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "vyraRefreshAngle",
    )
  Surface(
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    shadowElevation = 4.dp,
    modifier = Modifier.size(44.dp),
  ) {
    Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
      val sweep = if (isRefreshing) 240f else (pullProgress * 300f).coerceIn(24f, 320f)
      val startAngle = if (isRefreshing) phase else -90f
      drawArc(
        brush = Brush.sweepGradient(listOf(accentColor, accentColor.copy(alpha = 0.2f), accentColor)),
        startAngle = startAngle,
        sweepAngle = sweep,
        useCenter = false,
        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
      )
      val bars = floatArrayOf(0.4f, 0.8f, 0.55f)
      val barW = 2.2.dp.toPx()
      val gap = 2.2.dp.toPx()
      val totalW = bars.size * barW + (bars.size - 1) * gap
      val startX = (size.width - totalW) / 2f
      bars.forEachIndexed { i, base ->
        val pulse =
          if (isRefreshing) 0.55f + 0.45f * sin(Math.toRadians((phase * 2 + i * 75).toDouble())).toFloat()
          else pullProgress.coerceIn(0.3f, 1f)
        val bh = size.height * 0.44f * base * pulse
        val x = startX + i * (barW + gap) + barW / 2f
        drawLine(
          color = accentColor,
          start = Offset(x, size.height / 2f - bh / 2f),
          end = Offset(x, size.height / 2f + bh / 2f),
          strokeWidth = barW,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}

@Composable
fun VyraSectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
) {
  val vyra = LocalVyraThemeState.current
  val displayTitle =
    when {
      vyra.isTerminal -> "> ${title.uppercase()}"
      vyra.isNothingSystem || vyra.isDarkLuxury -> title.uppercase()
      else -> title
    }
  Row(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = displayTitle,
        fontFamily =
          when {
            vyra.isTerminal -> androidx.compose.ui.text.font.FontFamily.Monospace
            vyra.isNothingSystem -> NothingFonts.DotMatrix
            vyra.isDarkLuxury -> androidx.compose.ui.text.font.FontFamily.Serif
            else -> MaterialTheme.typography.titleMedium.fontFamily
          },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = if (vyra.isTerminal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (actionLabel != null && onActionClick != null) {
      Row(
        modifier =
          Modifier.clip(CircleShape)
            .clickable(onClick = onActionClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.primary,
        )
        Icon(
          imageVector = VyraIcons.ArrowForward,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
fun VyraSkeletonBlock(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 14.dp,
) {
  val vyraState = LocalVyraThemeState.current
  val base = MaterialTheme.colorScheme.surfaceContainerHigh
  val highlight = MaterialTheme.colorScheme.surfaceContainerHighest
  val infinite = rememberInfiniteTransition(label = "vyraSkeleton")
  val shift by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(if (vyraState.reducedMotion || !vyraState.animationsEnabled) 1 else 1200),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "skeletonAlpha",
    )
  val color =
    if (vyraState.reducedMotion || !vyraState.animationsEnabled) base
    else Color(
      red = base.red + (highlight.red - base.red) * shift,
      green = base.green + (highlight.green - base.green) * shift,
      blue = base.blue + (highlight.blue - base.blue) * shift,
      alpha = 1f,
    )
  Box(modifier = modifier.clip(RoundedCornerShape(cornerRadius)).background(color))
}

@Composable
fun VyraHomeSectionSkeleton(modifier: Modifier = Modifier) {
  Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    VyraSkeletonBlock(
      modifier = Modifier.padding(horizontal = 16.dp).width(160.dp).height(20.dp),
      cornerRadius = 8.dp,
    )
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(4) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          VyraSkeletonBlock(modifier = Modifier.size(144.dp), cornerRadius = 18.dp)
          VyraSkeletonBlock(modifier = Modifier.width(120.dp).height(14.dp), cornerRadius = 6.dp)
          VyraSkeletonBlock(modifier = Modifier.width(84.dp).height(12.dp), cornerRadius = 6.dp)
        }
      }
    }
  }
}

@Composable
fun VyraSongListSkeleton(count: Int = 6, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    repeat(count) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        VyraSkeletonBlock(modifier = Modifier.size(52.dp), cornerRadius = 12.dp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          VyraSkeletonBlock(modifier = Modifier.fillMaxWidth(0.65f).height(14.dp), cornerRadius = 6.dp)
          VyraSkeletonBlock(modifier = Modifier.fillMaxWidth(0.40f).height(12.dp), cornerRadius = 6.dp)
        }
        Spacer(Modifier.width(8.dp))
      }
    }
  }
}
