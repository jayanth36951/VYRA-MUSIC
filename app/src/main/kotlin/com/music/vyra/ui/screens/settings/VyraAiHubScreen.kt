@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package vyra.music.nikk21.ui.screens.settings

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.music.innertube.models.SongItem
import com.vyra.music.R
import java.time.LocalTime
import kotlin.math.PI
import kotlin.math.sin
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.LocalPlayerConnection
import vyra.music.nikk21.db.entities.Song
import vyra.music.nikk21.extensions.toMediaItem
import vyra.music.nikk21.models.toMediaMetadata
import vyra.music.nikk21.playback.queues.ListQueue
import vyra.music.nikk21.ui.component.CreateAiPlaylistDialog
import vyra.music.nikk21.viewmodels.AiAssistantMessage
import vyra.music.nikk21.viewmodels.AiRecommendedTrack
import vyra.music.nikk21.viewmodels.MusicDnaState
import vyra.music.nikk21.viewmodels.VyraAiHubUiState
import vyra.music.nikk21.viewmodels.VyraAiHubViewModel

private val AiCyan = Color(0xFF22D3EE)
private val AiViolet = Color(0xFF8B5CF6)
private val AiPink = Color(0xFFEC4899)
private val AiDarkBg = Color(0xFF070812)
private val AiCardBg = Color(0xFF111426)

enum class VyraAiHubTab(val label: String) {
  OVERVIEW("Overview"),
  RECOMMENDATIONS("For You"),
  MUSIC_DNA("Music DNA"),
  TASTE_CREATOR("Taste 2.0"),
  ASSISTANT("Assistant"),
  SETTINGS("Settings"),
}

private data class AiHubFeatureCardData(
  val title: String,
  val subtitle: String,
  val badge: String,
  val icon: ImageVector,
  val accent: Color,
  val onClick: () -> Unit,
)

@Composable
fun VyraAiHubScreen(
  navController: NavController,
  scrollBehavior: TopAppBarScrollBehavior,
  highlightKey: String? = null,
  viewModel: VyraAiHubViewModel = hiltViewModel(),
) {
  val uiState by viewModel.uiState.collectAsState()
  val context = LocalContext.current
  val playerConnection = LocalPlayerConnection.current

  var activeTab by rememberSaveable {
    mutableStateOf(
      if (!highlightKey.isNullOrBlank()) VyraAiHubTab.SETTINGS else VyraAiHubTab.OVERVIEW,
    )
  }
  var showAiPlaylistDialog by remember { mutableStateOf(false) }
  var showClearDnaDialog by remember { mutableStateOf(false) }
  var assistantDraft by rememberSaveable { mutableStateOf("") }

  LaunchedEffect(activeTab) {
    if (activeTab != VyraAiHubTab.SETTINGS) {
      viewModel.refreshProviderStatus()
    }
  }

  if (showAiPlaylistDialog) {
    CreateAiPlaylistDialog(
      onDismiss = { showAiPlaylistDialog = false },
      onPlaylistCreated = { playlistId ->
        showAiPlaylistDialog = false
        navController.navigate("local_playlist/$playlistId")
      },
    )
  }

  if (showClearDnaDialog) {
    AlertDialog(
      onDismissRequest = { showClearDnaDialog = false },
      title = { Text("Reset recommendation exclusions?") },
      text = {
        Text(
          "This clears songs you previously excluded from recommendations so they can appear again. Your playlists and listening history are preserved.",
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.clearRecommendationExclusions()
            showClearDnaDialog = false
            Toast.makeText(context, "Recommendation data refreshed", Toast.LENGTH_SHORT).show()
          },
        ) {
          Text("Reset")
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearDnaDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (activeTab == VyraAiHubTab.SETTINGS) {
    Column(modifier = Modifier.fillMaxSize()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .background(AiDarkBg)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top))
            .padding(horizontal = 12.dp, vertical = 6.dp),
      ) {
        TextButton(onClick = { activeTab = VyraAiHubTab.OVERVIEW }) {
          Icon(
            painter = painterResource(R.drawable.arrow_back),
            contentDescription = null,
            tint = AiCyan,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text("Back to VYRA AI HUB", color = AiCyan, fontWeight = FontWeight.SemiBold)
        }
      }
      AiSettings(
        navController = navController,
        scrollBehavior = scrollBehavior,
        highlightKey = highlightKey,
      )
    }
    return
  }

  val bottomPadding =
    LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding() + 24.dp

  Scaffold(
    containerColor = AiDarkBg,
    topBar = {
      TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = AiDarkBg),
        title = {
          Column {
            Text(
              text = "VYRA AI HUB",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              letterSpacing = 1.2.sp,
            )
            Text(
              text = "Your music. Your mood. Your AI.",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.65f),
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(
              painter = painterResource(R.drawable.arrow_back),
              contentDescription = "Back",
              tint = Color.White,
            )
          }
        },
        actions = {
          IconButton(onClick = { viewModel.refreshAll() }) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Refresh",
              tint = Color.White.copy(alpha = 0.85f),
            )
          }
          IconButton(onClick = { activeTab = VyraAiHubTab.SETTINGS }) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = "AI Settings",
              tint = Color.White.copy(alpha = 0.85f),
            )
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(top = innerPadding.calculateTopPadding())
          .background(
            Brush.verticalGradient(
              colors = listOf(AiDarkBg, Color(0xFF0C1024), AiDarkBg),
            ),
          ),
    ) {
      // Tab pills
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        VyraAiHubTab.entries.forEach { tab ->
          val selected = tab == activeTab
          val bg by
            animateColorAsState(
              targetValue = if (selected) AiViolet.copy(alpha = 0.30f) else AiCardBg,
              label = "aiTabBg",
            )
          val border by
            animateColorAsState(
              targetValue = if (selected) AiCyan else Color.White.copy(alpha = 0.12f),
              label = "aiTabBorder",
            )
          Surface(
            shape = RoundedCornerShape(50),
            color = bg,
            border = BorderStroke(1.dp, border),
            modifier = Modifier.clickable { activeTab = tab },
          ) {
            Text(
              text = tab.label,
              color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            )
          }
        }
      }

      AnimatedContent(
        targetState = activeTab,
        label = "aiHubTabContent",
        modifier = Modifier.weight(1f),
      ) { tab ->
        when (tab) {
          VyraAiHubTab.OVERVIEW ->
            AiHubOverviewContent(
              uiState = uiState,
              bottomPadding = bottomPadding,
              onOpenTab = { activeTab = it },
              onOpenSmartPlaylistDialog = { showAiPlaylistDialog = true },
              onOpenSimilarPrompt = {
                assistantDraft = "Find songs similar to "
                activeTab = VyraAiHubTab.ASSISTANT
              },
              onOpenDiscover = { navController.navigate("discover") },
            )
          VyraAiHubTab.RECOMMENDATIONS ->
            AiRecommendationsContent(
              uiState = uiState,
              bottomPadding = bottomPadding,
              onRefresh = { viewModel.refreshAll() },
              onPlaySong = { song, list ->
                playerConnection?.playQueue(
                  ListQueue(
                    title = "VYRA AI Picks",
                    items = list.map { it.song.toMediaItem() },
                    startIndex = list.indexOfFirst { it.song.id == song.id }.coerceAtLeast(0),
                  ),
                )
              },
              onQueueSong = { song ->
                playerConnection?.addToQueue(song.toMediaItem())
                Toast.makeText(context, "Added to queue", Toast.LENGTH_SHORT).show()
              },
              onToggleLike = { viewModel.toggleLike(it) },
            )
          VyraAiHubTab.MUSIC_DNA ->
            MusicDnaContent(
              dna = uiState.dna,
              bottomPadding = bottomPadding,
              onRefresh = { viewModel.refreshAll() },
              onClearClick = { showClearDnaDialog = true },
              onPlaySong = { song ->
                playerConnection?.playQueue(
                  ListQueue(
                    title = "My Music DNA",
                    items = listOf(song.toMediaItem()),
                    startIndex = 0,
                  ),
                )
              },
            )
          VyraAiHubTab.TASTE_CREATOR ->
            TasteCreatorContent(
              uiState = uiState,
              bottomPadding = bottomPadding,
              onGenerate = { moods, genres, styles, count, discovery, useAi ->
                viewModel.generateTastePlaylist(
                  moods = moods,
                  genres = genres,
                  styles = styles,
                  songCount = count,
                  discoveryRatio = discovery,
                  useAiProviderIfAvailable = useAi,
                  onPlaylistCreated = { playlistId ->
                    navController.navigate("local_playlist/$playlistId")
                  },
                )
              },
            )
          VyraAiHubTab.ASSISTANT ->
            AiAssistantContent(
              uiState = uiState,
              draft = assistantDraft,
              onDraftChange = { assistantDraft = it },
              bottomPadding = bottomPadding,
              onSend = { prompt ->
                assistantDraft = ""
                viewModel.sendAssistantPrompt(prompt)
              },
              onToggleHistory = { viewModel.setIncludeHistoryInAssistant(it) },
              onClearChat = { viewModel.clearAssistantConversation() },
              onPlayItem = { item, allItems ->
                playerConnection?.playQueue(
                  ListQueue(
                    title = "VYRA Assistant",
                    items = allItems.map { it.toMediaMetadata().toMediaItem() },
                    startIndex = allItems.indexOfFirst { it.id == item.id }.coerceAtLeast(0),
                  ),
                )
              },
              onQueueItem = { item ->
                playerConnection?.addToQueue(item.toMediaMetadata().toMediaItem())
                Toast.makeText(context, "Added to queue", Toast.LENGTH_SHORT).show()
              },
            )
          VyraAiHubTab.SETTINGS -> Unit
        }
      }
    }
  }
}

@Composable
private fun AiHubOverviewContent(
  uiState: VyraAiHubUiState,
  bottomPadding: androidx.compose.ui.unit.Dp,
  onOpenTab: (VyraAiHubTab) -> Unit,
  onOpenSmartPlaylistDialog: () -> Unit,
  onOpenSimilarPrompt: () -> Unit,
  onOpenDiscover: () -> Unit,
) {
  val greeting = remember {
    when (LocalTime.now().hour) {
      in 5..11 -> "Good morning"
      in 12..16 -> "Good afternoon"
      in 17..21 -> "Good evening"
      else -> "Late night session"
    }
  }

  val features =
    listOf(
      AiHubFeatureCardData(
        title = "AI Recommendations",
        subtitle = "Personalized picks from your real listening history",
        badge = "Live",
        icon = Icons.Rounded.AutoAwesome,
        accent = AiCyan,
        onClick = { onOpenTab(VyraAiHubTab.RECOMMENDATIONS) },
      ),
      AiHubFeatureCardData(
        title = "Create from Taste",
        subtitle = "Build a playlist tuned to your mood & style",
        badge = "2.0",
        icon = Icons.Rounded.MusicNote,
        accent = AiPink,
        onClick = { onOpenTab(VyraAiHubTab.TASTE_CREATOR) },
      ),
      AiHubFeatureCardData(
        title = "Mood-Based Music",
        subtitle = "Chill, Focus, Romantic, Party & more",
        badge = "Live",
        icon = Icons.Rounded.GraphicEq,
        accent = AiViolet,
        onClick = { onOpenTab(VyraAiHubTab.TASTE_CREATOR) },
      ),
      AiHubFeatureCardData(
        title = "AI Music Assistant",
        subtitle = "Conversational track search & queue helper",
        badge = "Live",
        icon = Icons.Rounded.Mic,
        accent = AiCyan,
        onClick = { onOpenTab(VyraAiHubTab.ASSISTANT) },
      ),
      AiHubFeatureCardData(
        title = "Smart Song Discovery",
        subtitle = "Explore moods, charts & new releases",
        badge = "Live",
        icon = Icons.Rounded.Radio,
        accent = Color(0xFF34D399),
        onClick = onOpenDiscover,
      ),
      AiHubFeatureCardData(
        title = "AI Lyrics Assistant",
        subtitle = "Configure AI lyrics translation & providers",
        badge = if (uiState.isProviderConfigured) "Ready" else "Setup",
        icon = Icons.Rounded.AutoFixHigh,
        accent = Color(0xFFF59E0B),
        onClick = { onOpenTab(VyraAiHubTab.SETTINGS) },
      ),
      AiHubFeatureCardData(
        title = "My Music DNA",
        subtitle = "Top artists, diversity & listening habits",
        badge = "Live",
        icon = Icons.Rounded.Psychology,
        accent = AiPink,
        onClick = { onOpenTab(VyraAiHubTab.MUSIC_DNA) },
      ),
      AiHubFeatureCardData(
        title = "Similar Song Finder",
        subtitle = "Discover tracks matching any vibe or song",
        badge = "Live",
        icon = Icons.Rounded.Headphones,
        accent = AiViolet,
        onClick = onOpenSimilarPrompt,
      ),
      AiHubFeatureCardData(
        title = "Smart Playlist Generator",
        subtitle = "Prompt-based AI playlist creation",
        badge = if (uiState.isProviderConfigured) "AI" else "API Key",
        icon = Icons.Rounded.Album,
        accent = AiCyan,
        onClick = onOpenSmartPlaylistDialog,
      ),
      AiHubFeatureCardData(
        title = "Discover New Artists",
        subtitle = "Surface recently discovered artists from history",
        badge = "Live",
        icon = Icons.Rounded.Equalizer,
        accent = Color(0xFF60A5FA),
        onClick = { onOpenTab(VyraAiHubTab.MUSIC_DNA) },
      ),
    )

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      AiOrbHeroCard(
        greeting = greeting,
        providerName = uiState.providerName,
        isProviderConfigured = uiState.isProviderConfigured,
        onAskAssistant = { onOpenTab(VyraAiHubTab.ASSISTANT) },
        onOpenSettings = { onOpenTab(VyraAiHubTab.SETTINGS) },
      )
    }

    if (uiState.isLoading) {
      item {
        LinearProgressIndicator(
          modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)),
          color = AiCyan,
          trackColor = Color.White.copy(alpha = 0.08f),
        )
      }
    }

    item {
      Text(
        text = "AI FEATURES",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White.copy(alpha = 0.6f),
        letterSpacing = 1.4.sp,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
      )
    }

    items(features.chunked(2)) { pair ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        pair.forEach { card ->
          AiFeatureTile(data = card, modifier = Modifier.weight(1f))
        }
        if (pair.size == 1) Spacer(Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun AiOrbHeroCard(
  greeting: String,
  providerName: String,
  isProviderConfigured: Boolean,
  onAskAssistant: () -> Unit,
  onOpenSettings: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "aiOrb")
  val phase by
    infinite.animateFloat(
      initialValue = 0f,
      targetValue = (2f * PI).toFloat(),
      animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
      label = "orbPhase",
    )
  val pulse by
    infinite.animateFloat(
      initialValue = 0.90f,
      targetValue = 1.08f,
      animationSpec =
        infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "orbPulse",
    )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = AiCardBg,
    border =
      BorderStroke(
        1.dp,
        Brush.linearGradient(listOf(AiCyan.copy(alpha = 0.45f), AiViolet.copy(alpha = 0.45f), AiPink.copy(alpha = 0.35f))),
      ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = (size.minDimension / 2.2f) * pulse
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(AiCyan.copy(alpha = 0.55f), AiViolet.copy(alpha = 0.25f), Color.Transparent),
                center = c,
                radius = r * 1.35f,
              ),
              radius = r * 1.35f,
              center = c,
            )
            drawCircle(
              brush = Brush.sweepGradient(
                colors = listOf(AiCyan, AiViolet, AiPink, AiCyan),
                center = c,
              ),
              radius = r * 0.72f,
              center = c,
            )
            // Mini waveform bars inside orb
            val barCount = 5
            val barWidth = 3.dp.toPx()
            val gap = 3.dp.toPx()
            val totalW = barCount * barWidth + (barCount - 1) * gap
            val startX = c.x - totalW / 2f
            for (i in 0 until barCount) {
              val h = (10f + 12f * ((sin(phase + i * 0.9f) + 1f) / 2f)).dp.toPx()
              drawRoundRect(
                color = Color.White,
                topLeft = Offset(startX + i * (barWidth + gap), c.y - h / 2f),
                size = Size(barWidth, h),
                cornerRadius = CornerRadius(4f, 4f),
              )
            }
          }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = greeting,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White,
          )
          Text(
            text = "What are we listening to next?",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.70f),
          )
        }
      }

      Spacer(Modifier.height(16.dp))

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFF34D399).copy(alpha = 0.16f),
          border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.45f)),
        ) {
          Text(
            text = "Local Taste Engine Ready",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF6EE7B7),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = (if (isProviderConfigured) AiCyan else Color.White).copy(alpha = 0.12f),
          border = BorderStroke(
            1.dp,
            (if (isProviderConfigured) AiCyan else Color.White).copy(alpha = 0.25f),
          ),
          modifier = Modifier.clickable(onClick = onOpenSettings),
        ) {
          Text(
            text =
              if (isProviderConfigured) "Provider: $providerName · Ready"
              else "Provider: $providerName · Set API Key",
            style = MaterialTheme.typography.labelSmall,
            color = if (isProviderConfigured) AiCyan else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      Spacer(Modifier.height(14.dp))

      Button(
        onClick = onAskAssistant,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AiViolet, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().height(46.dp),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text("Ask AI Music Assistant", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun AiFeatureTile(data: AiHubFeatureCardData, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = AiCardBg,
    border = BorderStroke(1.dp, data.accent.copy(alpha = 0.22f)),
    modifier = modifier.clickable(onClick = data.onClick),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(38.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(data.accent.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = data.icon,
            contentDescription = null,
            tint = data.accent,
            modifier = Modifier.size(20.dp),
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = data.accent.copy(alpha = 0.14f),
        ) {
          Text(
            text = data.badge,
            style = MaterialTheme.typography.labelSmall,
            color = data.accent,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      Text(
        text = data.title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(3.dp))
      Text(
        text = data.subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.65f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun AiRecommendationsContent(
  uiState: VyraAiHubUiState,
  bottomPadding: androidx.compose.ui.unit.Dp,
  onRefresh: () -> Unit,
  onPlaySong: (Song, List<AiRecommendedTrack>) -> Unit,
  onQueueSong: (Song) -> Unit,
  onToggleLike: (Song) -> Unit,
) {
  val hasAny =
    uiState.recommendedTracks.isNotEmpty() ||
      uiState.historyTracks.isNotEmpty() ||
      uiState.favouriteSimilarTracks.isNotEmpty()

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    if (!hasAny && !uiState.isLoading) {
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = AiCardBg,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(Icons.Rounded.AutoAwesome, null, tint = AiCyan, modifier = Modifier.size(36.dp))
            Spacer(Modifier.height(10.dp))
            Text(
              "No listening history yet",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              "Play or like a few songs in VYRA Music and real personalized recommendations will appear here.",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.68f),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onRefresh) { Text("Refresh", color = AiCyan) }
          }
        }
      }
      return@LazyColumn
    }

    if (uiState.recommendedTracks.isNotEmpty()) {
      item { SectionHeader("RECOMMENDED FOR YOU") }
      items(uiState.recommendedTracks, key = { "rec_${it.song.id}" }) { rec ->
        RecommendedTrackRow(
          track = rec,
          onPlay = { onPlaySong(rec.song, uiState.recommendedTracks) },
          onQueue = { onQueueSong(rec.song) },
          onToggleLike = { onToggleLike(rec.song) },
        )
      }
    }

    if (uiState.historyTracks.isNotEmpty()) {
      item { SectionHeader("BASED ON YOUR LISTENING HISTORY") }
      items(uiState.historyTracks, key = { "hist_${it.song.id}" }) { rec ->
        RecommendedTrackRow(
          track = rec,
          onPlay = { onPlaySong(rec.song, uiState.historyTracks) },
          onQueue = { onQueueSong(rec.song) },
          onToggleLike = { onToggleLike(rec.song) },
        )
      }
    }

    if (uiState.favouriteSimilarTracks.isNotEmpty()) {
      item { SectionHeader("FROM YOUR FAVOURITES") }
      items(uiState.favouriteSimilarTracks, key = { "fav_${it.song.id}" }) { rec ->
        RecommendedTrackRow(
          track = rec,
          onPlay = { onPlaySong(rec.song, uiState.favouriteSimilarTracks) },
          onQueue = { onQueueSong(rec.song) },
          onToggleLike = { onToggleLike(rec.song) },
        )
      }
    }
  }
}

@Composable
private fun RecommendedTrackRow(
  track: AiRecommendedTrack,
  onPlay: () -> Unit,
  onQueue: () -> Unit,
  onToggleLike: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = AiCardBg,
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onPlay),
  ) {
    Row(
      modifier = Modifier.padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AsyncImage(
        model = track.song.song.thumbnailUrl,
        contentDescription = track.song.song.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp)),
      )
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = track.song.song.title,
          color = Color.White,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = track.song.artists.joinToString(", ") { it.name }.ifBlank { "Unknown artist" },
          color = Color.White.copy(alpha = 0.65f),
          style = MaterialTheme.typography.bodySmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = track.reason,
          color = AiCyan,
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onToggleLike, modifier = Modifier.size(34.dp)) {
        Icon(
          imageVector =
            if (track.song.song.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = "Like",
          tint = if (track.song.song.liked) AiPink else Color.White.copy(alpha = 0.65f),
          modifier = Modifier.size(18.dp),
        )
      }
      IconButton(onClick = onQueue, modifier = Modifier.size(34.dp)) {
        Icon(
          imageVector = Icons.Rounded.PlaylistAdd,
          contentDescription = "Queue",
          tint = Color.White.copy(alpha = 0.78f),
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onPlay, modifier = Modifier.size(34.dp)) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = "Play",
          tint = AiCyan,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun MusicDnaContent(
  dna: MusicDnaState,
  bottomPadding: androidx.compose.ui.unit.Dp,
  onRefresh: () -> Unit,
  onClearClick: () -> Unit,
  onPlaySong: (Song) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "MY MUSIC DNA",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          letterSpacing = 1.sp,
        )
        Row {
          IconButton(onClick = onRefresh) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = AiCyan)
          }
          IconButton(onClick = onClearClick) {
            Icon(
              Icons.Rounded.DeleteOutline,
              contentDescription = "Reset exclusions",
              tint = Color.White.copy(alpha = 0.7f),
            )
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        DnaStatCard("Plays", dna.totalSongsPlayed.toString(), AiCyan, Modifier.weight(1f))
        DnaStatCard("Minutes", dna.totalPlayMinutes.toString(), AiViolet, Modifier.weight(1f))
        DnaStatCard("Artists", dna.uniqueArtistsCount.toString(), AiPink, Modifier.weight(1f))
        DnaStatCard("Diversity", "${dna.diversityScore}%", Color(0xFF34D399), Modifier.weight(1f))
      }
    }

    item {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = AiCardBg,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            "LISTENING HABITS · PEAK: ${dna.dominantTimeLabel.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = AiCyan,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
          )
          dna.timeBuckets.forEach { bucket ->
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = bucket.label,
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.width(84.dp),
              )
              LinearProgressIndicator(
                progress = { bucket.fraction.coerceIn(0f, 1f) },
                color = AiViolet,
                trackColor = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(4.dp)),
              )
              Spacer(Modifier.width(10.dp))
              Text(
                text = bucket.count.toString(),
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.width(30.dp),
              )
            }
          }
        }
      }
    }

    if (dna.topArtists.isNotEmpty()) {
      item { SectionHeader("MOST PLAYED ARTISTS") }
      items(dna.topArtists, key = { "dna_artist_${it.artist.id}" }) { stat ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = AiCardBg,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AsyncImage(
              model = stat.artist.artist.thumbnailUrl,
              contentDescription = stat.artist.artist.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(42.dp).clip(CircleShape),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stat.artist.artist.name,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              LinearProgressIndicator(
                progress = { stat.share.coerceIn(0.05f, 1f) },
                color = AiPink,
                trackColor = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
              )
            }
            if (stat.playCount > 0) {
              Spacer(Modifier.width(10.dp))
              Text("${stat.playCount}", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelMedium)
            }
          }
        }
      }
    }

    if (dna.topSongs.isNotEmpty()) {
      item { SectionHeader("MOST PLAYED SONGS") }
      items(dna.topSongs, key = { "dna_song_${it.song.id}" }) { song ->
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = AiCardBg,
          modifier = Modifier.fillMaxWidth().clickable { onPlaySong(song) },
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AsyncImage(
              model = song.song.thumbnailUrl,
              contentDescription = song.song.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                song.song.title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                song.artists.joinToString(", ") { it.name },
                color = Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Icon(Icons.Rounded.PlayArrow, null, tint = AiCyan)
          }
        }
      }
    }

    item {
      Text(
        text =
          "Excluded tracks: ${dna.exclusionsCount} · Liked songs: ${dna.likedSongsCount}. All metrics come from your local VYRA listening database.",
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.55f),
      )
    }
  }
}

@Composable
private fun DnaStatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = AiCardBg,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(value, color = accent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
      Text(label, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
    }
  }
}

@Composable
private fun TasteCreatorContent(
  uiState: VyraAiHubUiState,
  bottomPadding: androidx.compose.ui.unit.Dp,
  onGenerate: (Set<String>, Set<String>, Set<String>, Int, Float, Boolean) -> Unit,
) {
  val moods =
    remember {
      listOf(
        "Happy", "Sad", "Romantic", "Chill", "Energetic", "Focus",
        "Relax", "Party", "Melancholic", "Motivational", "Dreamy", "Nostalgic",
      )
    }
  val genres =
    remember {
      listOf(
        "Pop", "Hip-Hop", "Rock", "EDM", "Classical", "Jazz",
        "Indie", "Lo-fi", "Telugu", "Tamil", "Hindi", "Malayalam", "English",
      )
    }
  val styles =
    remember {
      listOf(
        "Late Night", "Morning Vibes", "Rainy Day", "Gym Workout",
        "Study Session", "Road Trip", "Gaming", "Date Night", "Deep Focus",
      )
    }

  var selectedMoods by remember { mutableStateOf(setOf<String>()) }
  var selectedGenres by remember { mutableStateOf(setOf<String>()) }
  var selectedStyles by remember { mutableStateOf(setOf<String>()) }
  var songCount by remember { mutableFloatStateOf(20f) }
  var discoveryRatio by remember { mutableFloatStateOf(0.5f) }
  var useAiIfAvailable by remember { mutableStateOf(uiState.isProviderConfigured) }

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPadding),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(22.dp),
        color = AiCardBg,
        border = BorderStroke(1.dp, AiPink.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(AiViolet, AiPink))),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White)
          }
          Spacer(Modifier.width(12.dp))
          Column {
            Text(
              "CREATE FROM TASTE",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
            Text(
              "Your music taste. Your perfect playlist.",
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.68f),
            )
          }
        }
      }
    }

    item {
      SectionHeader("MOOD")
      SelectableChipFlow(
        options = moods,
        selected = selectedMoods,
        accent = AiPink,
        onToggle = { item ->
          selectedMoods = if (item in selectedMoods) selectedMoods - item else selectedMoods + item
        },
      )
    }

    item {
      SectionHeader("GENRE & LANGUAGE")
      SelectableChipFlow(
        options = genres,
        selected = selectedGenres,
        accent = AiCyan,
        onToggle = { item ->
          selectedGenres =
            if (item in selectedGenres) selectedGenres - item else selectedGenres + item
        },
      )
    }

    item {
      SectionHeader("LISTENING STYLE")
      SelectableChipFlow(
        options = styles,
        selected = selectedStyles,
        accent = AiViolet,
        onToggle = { item ->
          selectedStyles =
            if (item in selectedStyles) selectedStyles - item else selectedStyles + item
        },
      )
    }

    item {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = AiCardBg,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "Playlist length: ${songCount.toInt()} songs",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Slider(
            value = songCount,
            onValueChange = { songCount = it },
            valueRange = 10f..30f,
            steps = 19,
            colors = SliderDefaults.colors(thumbColor = AiCyan, activeTrackColor = AiCyan),
          )
          Text(
            "Balance: " +
              when {
                discoveryRatio < 0.35f -> "Mostly familiar favourites"
                discoveryRatio > 0.65f -> "Mostly new discoveries"
                else -> "Balanced mix"
              },
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Slider(
            value = discoveryRatio,
            onValueChange = { discoveryRatio = it },
            colors = SliderDefaults.colors(thumbColor = AiPink, activeTrackColor = AiPink),
          )
          if (uiState.isProviderConfigured) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                "Use ${uiState.providerName} for custom mood prompt",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
              )
              Switch(checked = useAiIfAvailable, onCheckedChange = { useAiIfAvailable = it })
            }
          } else {
            Text(
              "Runs locally using your listening history (no API key needed). Add a key in Settings to enable custom prompt generation.",
              color = Color.White.copy(alpha = 0.6f),
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }
    }

    uiState.tasteGenerationLog?.let { log ->
      item {
        Text(log, color = AiCyan, style = MaterialTheme.typography.bodySmall)
      }
    }
    uiState.tasteGenerationError?.let { err ->
      item {
        Text(err, color = Color(0xFFFF6B81), style = MaterialTheme.typography.bodySmall)
      }
    }

    item {
      Button(
        onClick = {
          onGenerate(
            selectedMoods,
            selectedGenres,
            selectedStyles,
            songCount.toInt(),
            discoveryRatio,
            useAiIfAvailable,
          )
        },
        enabled = !uiState.isGeneratingTaste,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AiViolet, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth().height(52.dp),
      ) {
        if (uiState.isGeneratingTaste) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
          Spacer(Modifier.width(10.dp))
          Text("GENERATING...", fontWeight = FontWeight.Bold)
        } else {
          Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(8.dp))
          Text("GENERATE MY PLAYLIST", fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp)
        }
      }
    }
  }
}

@Composable
private fun SelectableChipFlow(
  options: List<String>,
  selected: Set<String>,
  accent: Color,
  onToggle: (String) -> Unit,
) {
  FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    options.forEach { option ->
      val isSelected = option in selected
      FilterChip(
        selected = isSelected,
        onClick = { onToggle(option) },
        label = { Text(option, style = MaterialTheme.typography.labelMedium) },
        colors =
          FilterChipDefaults.filterChipColors(
            containerColor = AiCardBg,
            labelColor = Color.White.copy(alpha = 0.78f),
            selectedContainerColor = accent.copy(alpha = 0.25f),
            selectedLabelColor = Color.White,
          ),
        border =
          FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = isSelected,
            borderColor = Color.White.copy(alpha = 0.14f),
            selectedBorderColor = accent,
          ),
      )
    }
  }
}

@Composable
private fun AiAssistantContent(
  uiState: VyraAiHubUiState,
  draft: String,
  onDraftChange: (String) -> Unit,
  bottomPadding: androidx.compose.ui.unit.Dp,
  onSend: (String) -> Unit,
  onToggleHistory: (Boolean) -> Unit,
  onClearChat: () -> Unit,
  onPlayItem: (SongItem, List<SongItem>) -> Unit,
  onQueueItem: (SongItem) -> Unit,
) {
  val suggestions =
    remember {
      listOf(
        "Play relaxing Telugu songs",
        "Recommend songs for studying",
        "Play energetic workout music",
        "Find songs from my top artist",
        "Romantic late night Hindi songs",
      )
    }

  Column(modifier = Modifier.fillMaxSize().padding(bottom = bottomPadding)) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          "Use top artist history",
          color = Color.White.copy(alpha = 0.72f),
          style = MaterialTheme.typography.labelSmall,
        )
        Spacer(Modifier.width(6.dp))
        Switch(
          checked = uiState.includeHistoryInAssistant,
          onCheckedChange = onToggleHistory,
        )
      }
      TextButton(onClick = onClearChat) {
        Icon(Icons.Rounded.DeleteOutline, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Clear", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
      }
    }

    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          suggestions.forEach { prompt ->
            Surface(
              shape = RoundedCornerShape(50),
              color = AiCardBg,
              border = BorderStroke(1.dp, AiCyan.copy(alpha = 0.35f)),
              modifier = Modifier.clickable { onSend(prompt) },
            ) {
              Text(
                prompt,
                color = AiCyan,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      items(uiState.assistantMessages, key = { it.id }) { msg ->
        AssistantBubble(
          message = msg,
          onPlayItem = { item -> onPlayItem(item, msg.tracks) },
          onQueueItem = onQueueItem,
        )
      }

      if (uiState.isAssistantBusy) {
        item {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(6.dp)) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = AiCyan, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Searching music catalog...", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedTextField(
        value = draft,
        onValueChange = onDraftChange,
        placeholder = { Text("Ask for a mood, genre, or song...", color = Color.White.copy(alpha = 0.45f)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { if (draft.isNotBlank()) onSend(draft) }),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = AiCyan,
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedContainerColor = AiCardBg,
            unfocusedContainerColor = AiCardBg,
          ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(8.dp))
      IconButton(
        onClick = { if (draft.isNotBlank()) onSend(draft) },
        enabled = draft.isNotBlank() && !uiState.isAssistantBusy,
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(if (draft.isNotBlank()) AiViolet else AiCardBg),
      ) {
        Icon(Icons.Rounded.Send, contentDescription = "Send", tint = Color.White)
      }
    }
  }
}

@Composable
private fun AssistantBubble(
  message: AiAssistantMessage,
  onPlayItem: (SongItem) -> Unit,
  onQueueItem: (SongItem) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = if (message.isUser) AiViolet.copy(alpha = 0.35f) else AiCardBg,
      border =
        BorderStroke(
          1.dp,
          if (message.isUser) AiViolet.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.1f),
        ),
    ) {
      Text(
        text = message.text,
        color = Color.White,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }

    if (message.tracks.isNotEmpty()) {
      Spacer(Modifier.height(8.dp))
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        message.tracks.forEach { track ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = AiCardBg,
            border = BorderStroke(1.dp, AiCyan.copy(alpha = 0.18f)),
            modifier = Modifier.fillMaxWidth().clickable { onPlayItem(track) },
          ) {
            Row(
              modifier = Modifier.padding(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              AsyncImage(
                model = track.thumbnail,
                contentDescription = track.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
              )
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  track.title,
                  color = Color.White,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  track.artists.joinToString(", ") { it.name },
                  color = Color.White.copy(alpha = 0.62f),
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(onClick = { onQueueItem(track) }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.QueueMusic, null, tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(18.dp))
              }
              Icon(Icons.Rounded.PlayArrow, null, tint = AiCyan, modifier = Modifier.size(20.dp))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelMedium,
    fontWeight = FontWeight.Bold,
    color = Color.White.copy(alpha = 0.58f),
    letterSpacing = 1.2.sp,
    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
  )
}
