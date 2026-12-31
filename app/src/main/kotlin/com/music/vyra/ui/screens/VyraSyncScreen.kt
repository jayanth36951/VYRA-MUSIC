package vyra.music.nikk21.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.vyra.music.R
import vyra.music.nikk21.LocalListenTogetherManager
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.LocalPlayerConnection
import vyra.music.nikk21.constants.ListenTogetherUsernameKey
import vyra.music.nikk21.listentogether.ConnectionState
import vyra.music.nikk21.listentogether.JoinRequestPayload
import vyra.music.nikk21.listentogether.ListenTogetherEvent
import vyra.music.nikk21.listentogether.RoomState
import vyra.music.nikk21.listentogether.SuggestionReceivedPayload
import vyra.music.nikk21.listentogether.TrackInfo
import vyra.music.nikk21.listentogether.UserInfo
import vyra.music.nikk21.ui.component.VyraThemedCard
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.ui.theme.isNothingTheme
import vyra.music.nikk21.ui.theme.nothing
import vyra.music.nikk21.utils.rememberPreference
import kotlin.math.sin
import kotlinx.coroutines.delay

private enum class SyncView {
  HOME,
  CREATE,
  JOIN,
}

private enum class SyncRoomMode(val label: String, val tagline: String, val accent: Color) {
  CHILL("Chill Together", "Laid-back synced listening", Color(0xFF22D3EE)),
  PARTY("Party Mode", "High-energy shared aux", Color(0xFFF43F5E)),
  STUDY("Study Together", "Focus beats in sync", Color(0xFF10B981)),
  ROMANTIC("Romantic Vibes", "Late-night melodies", Color(0xFFEC4899)),
  GAMING("Gaming Music", "Soundtracks for the squad", Color(0xFF8B5CF6)),
  CUSTOM("Custom Room", "Your own listening vibe", Color(0xFFF59E0B)),
}

private val SyncReactions = listOf("🔥", "❤️", "🎧", "✨", "👏", "🙌")

private fun extractRoomCodeFromInput(raw: String): String {
  val trimmed = raw.trim()
  val queryMatch = Regex("[?&]room=([A-Za-z0-9_-]{4,12})", RegexOption.IGNORE_CASE).find(trimmed)
  if (queryMatch != null) return queryMatch.groupValues[1].uppercase()
  val pathMatch = Regex("/listen/([A-Za-z0-9_-]{4,12})", RegexOption.IGNORE_CASE).find(trimmed)
  if (pathMatch != null) return pathMatch.groupValues[1].uppercase()
  return trimmed.filter { it.isLetterOrDigit() || it == '-' || it == '_' }.uppercase()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VyraSyncScreen(
  navController: NavController,
  showTopBar: Boolean = true,
) {
  val context = LocalContext.current
  val manager = LocalListenTogetherManager.current
  val playerConnection = LocalPlayerConnection.current
  val vyra = LocalVyraThemeState.current
  val isNothing = MaterialTheme.isNothingTheme
  val nothingTokens = MaterialTheme.nothing
  val colors = MaterialTheme.colorScheme
  val animationsAllowed = vyra.animationsEnabled && !vyra.reducedMotion

  if (manager == null) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      VyraThemedCard(modifier = Modifier.padding(24.dp)) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = colors.error,
            modifier = Modifier.size(36.dp),
          )
          Text(
            text = "VYRA SYNC unavailable",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Listen Together service is not initialized right now.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
    return
  }

  val connectionState by manager.connectionState.collectAsState()
  val roomState by manager.roomState.collectAsState()
  val userId by manager.userId.collectAsState()
  val rttMs by manager.rtt.collectAsState()
  val pendingJoinRequests by manager.pendingJoinRequests.collectAsState()
  val pendingSuggestions by manager.pendingSuggestions.collectAsState()
  val chatMessages by manager.chatMessages.collectAsState()
  val isHost = roomState?.hostId == userId && userId != null
  val canControl = roomState == null || isHost || roomState?.allowParticipantControl == true

  val (savedUsername, onSavedUsernameChange) = rememberPreference(ListenTogetherUsernameKey, "")
  var usernameInput by remember(savedUsername) { mutableStateOf(savedUsername) }
  var roomCodeInput by rememberSaveable { mutableStateOf("") }
  var selectedMode by rememberSaveable { mutableStateOf(SyncRoomMode.CHILL) }
  var allowGuestControlDraft by rememberSaveable { mutableStateOf(false) }
  var view by rememberSaveable { mutableStateOf(SyncView.HOME) }
  var statusMessage by remember { mutableStateOf<String?>(null) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  var showQueueSheet by remember { mutableStateOf(false) }
  var showRoomMenu by remember { mutableStateOf(false) }
  var showLeaveConfirm by remember { mutableStateOf(false) }
  var showSettingsSheet by remember { mutableStateOf(false) }
  var activeReaction by remember { mutableStateOf<String?>(null) }

  // Clear reaction pulse briefly after tap
  LaunchedEffect(activeReaction) {
    if (activeReaction != null) {
      delay(1400L)
      activeReaction = null
    }
  }

  // Listen to real backend events for clear user feedback
  LaunchedEffect(manager) {
    manager.events.collect { event ->
      when (event) {
        is ListenTogetherEvent.RoomCreated -> {
          errorMessage = null
          statusMessage = "Your room is ready."
        }
        is ListenTogetherEvent.JoinApproved -> {
          errorMessage = null
          statusMessage = "Joined room ${event.roomCode}."
        }
        is ListenTogetherEvent.JoinRejected -> {
          statusMessage = null
          errorMessage = event.reason?.takeIf { it.isNotBlank() } ?: "Join request was declined by the host."
        }
        is ListenTogetherEvent.Kicked -> {
          statusMessage = null
          errorMessage = event.reason?.takeIf { it.isNotBlank() } ?: "You were removed from the room."
          view = SyncView.HOME
        }
        is ListenTogetherEvent.ConnectionError -> {
          statusMessage = null
          errorMessage = event.error.ifBlank { "Network connection error. Please try again." }
        }
        is ListenTogetherEvent.ServerError -> {
          statusMessage = null
          errorMessage = event.message.ifBlank { "Server rejected the request." }
        }
        is ListenTogetherEvent.Reconnecting -> {
          statusMessage = "Reconnecting to the beat... (${event.attempt}/${event.maxAttempts})"
        }
        else -> Unit
      }
    }
  }

  BackHandler(enabled = roomState == null && view != SyncView.HOME) {
    errorMessage = null
    view = SyncView.HOME
  }

  val modeAccent = if (isNothing) nothingTokens.textPrimary else selectedMode.accent
  val bottomPad =
    LocalPlayerAwareWindowInsets.current
      .only(WindowInsetsSides.Bottom)
      .asPaddingValues()
      .calculateBottomPadding() + 28.dp
  val topPad =
    LocalPlayerAwareWindowInsets.current
      .only(WindowInsetsSides.Top)
      .asPaddingValues()
      .calculateTopPadding()

  fun copyText(label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied: $text", Toast.LENGTH_SHORT).show()
  }

  fun shareRoom(roomCode: String) {
    val shareBody =
      "Join my VYRA SYNC listening room!\nRoom Code: $roomCode\nOne beat. One room. Together."
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, shareBody)
      }
    context.startActivity(Intent.createChooser(intent, "Invite to VYRA SYNC"))
  }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .then(
          if (isNothing) Modifier.background(nothingTokens.canvas)
          else
            Modifier.background(
              Brush.verticalGradient(
                colors = listOf(modeAccent.copy(alpha = 0.14f), Color.Transparent),
              ),
            ),
        ),
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal))
          .padding(top = topPad),
    ) {
      // Top Bar
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (showTopBar || (roomState == null && view != SyncView.HOME)) {
          IconButton(
            onClick = {
              if (roomState == null && view != SyncView.HOME) {
                errorMessage = null
                view = SyncView.HOME
              } else {
                navController.navigateUp()
              }
            },
          ) {
            Icon(
              painter = painterResource(R.drawable.arrow_back),
              contentDescription = "Back",
              tint = colors.onBackground,
            )
          }
        } else {
          Spacer(Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text =
                when {
                  roomState != null -> "LIVE ROOM"
                  view == SyncView.CREATE -> "CREATE ROOM"
                  view == SyncView.JOIN -> "JOIN ROOM"
                  else -> "VYRA SYNC"
                },
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = colors.onBackground,
            )
            ConnectionStatusBadge(
              state = connectionState,
              rttMs = rttMs,
              accent = modeAccent,
            )
          }
          Text(
            text =
              when {
                roomState != null -> "${selectedMode.label} · ${roomState!!.users.size} listening"
                else -> "One beat. One room. Together."
              },
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }

        if (roomState != null) {
          Box {
            IconButton(onClick = { showRoomMenu = true }) {
              Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "Room Actions",
                tint = colors.onBackground,
              )
            }
            DropdownMenu(
              expanded = showRoomMenu,
              onDismissRequest = { showRoomMenu = false },
            ) {
              DropdownMenuItem(
                text = { Text("Share Room") },
                leadingIcon = { Icon(Icons.Rounded.Share, null) },
                onClick = {
                  showRoomMenu = false
                  shareRoom(roomState!!.roomCode)
                },
              )
              DropdownMenuItem(
                text = { Text("Copy Room Code") },
                leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                onClick = {
                  showRoomMenu = false
                  copyText("Room Code", roomState!!.roomCode)
                },
              )
              DropdownMenuItem(
                text = { Text("View Queue (${roomState!!.queue.size})") },
                leadingIcon = { Icon(Icons.Rounded.QueueMusic, null) },
                onClick = {
                  showRoomMenu = false
                  showQueueSheet = true
                },
              )
              DropdownMenuItem(
                text = { Text("Live Chat") },
                leadingIcon = { Icon(Icons.Rounded.ChatBubbleOutline, null) },
                onClick = {
                  showRoomMenu = false
                  navController.navigate("listen_together/chat")
                },
              )
              DropdownMenuItem(
                text = { Text("Sync Playback") },
                leadingIcon = { Icon(Icons.Rounded.Sync, null) },
                onClick = {
                  showRoomMenu = false
                  manager.requestSync()
                  Toast.makeText(context, "Syncing with host...", Toast.LENGTH_SHORT).show()
                },
              )
              if (isHost) {
                DropdownMenuItem(
                  text = { Text("Room Settings") },
                  leadingIcon = { Icon(Icons.Rounded.Settings, null) },
                  onClick = {
                    showRoomMenu = false
                    showSettingsSheet = true
                  },
                )
              }
              HorizontalDivider()
              DropdownMenuItem(
                text = { Text("Leave Room", color = colors.error) },
                leadingIcon = { Icon(Icons.Rounded.ExitToApp, null, tint = colors.error) },
                onClick = {
                  showRoomMenu = false
                  showLeaveConfirm = true
                },
              )
            }
          }
        } else {
          IconButton(onClick = { navController.navigate("settings/integrations/listen_together") }) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = "Sync Settings",
              tint = colors.onBackground,
            )
          }
        }
      }

      AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = colors.errorContainer.copy(alpha = 0.85f),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = errorMessage.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = colors.onErrorContainer,
              modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { errorMessage = null }, modifier = Modifier.size(24.dp)) {
              Icon(Icons.Rounded.Close, null, tint = colors.onErrorContainer, modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      AnimatedVisibility(visible = !statusMessage.isNullOrBlank() && roomState == null) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = modeAccent.copy(alpha = 0.14f),
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
          Text(
            text = statusMessage.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          )
        }
      }

      // Main Content Switching: Live Room overrides Create/Join/Home automatically
      if (roomState != null) {
        LiveSyncRoomContent(
          room = roomState!!,
          userId = userId,
          isHost = isHost,
          canControl = canControl,
          selectedMode = selectedMode,
          pendingJoinRequests = pendingJoinRequests,
          pendingSuggestions = pendingSuggestions,
          chatCount = chatMessages.size,
          activeReaction = activeReaction,
          animate = animationsAllowed,
          bottomPad = bottomPad,
          onCopyCode = { copyText("Room Code", roomState!!.roomCode) },
          onShare = { shareRoom(roomState!!.roomCode) },
          onOpenChat = { navController.navigate("listen_together/chat") },
          onOpenQueue = { showQueueSheet = true },
          onSyncNow = {
            manager.requestSync()
            Toast.makeText(context, "Sync requested", Toast.LENGTH_SHORT).show()
          },
          onLeave = { showLeaveConfirm = true },
          onTogglePlayPause = {
            playerConnection?.togglePlayPause()
          },
          onSkipPrev = { playerConnection?.seekToPrevious() },
          onSkipNext = { playerConnection?.seekToNext() },
          onApproveJoin = { manager.approveJoin(it) },
          onRejectJoin = { manager.rejectJoin(it) },
          onApproveSuggestion = { manager.approveSuggestion(it) },
          onRejectSuggestion = { manager.rejectSuggestion(it) },
          onKickUser = { manager.kickUser(it) },
          onTransferHost = { manager.transferHost(it) },
          onReactionTap = { activeReaction = it },
          modifier = Modifier.weight(1f),
        )
      } else {
        AnimatedContent(
          targetState = view,
          transitionSpec = { fadeIn() togetherWith fadeOut() },
          label = "vyra_sync_view",
          modifier = Modifier.weight(1f),
        ) { currentView ->
          when (currentView) {
            SyncView.HOME ->
              SyncHomeContent(
                connectionState = connectionState,
                modeAccent = modeAccent,
                animate = animationsAllowed,
                persistedCode = manager.getPersistedRoomCode(),
                bottomPad = bottomPad,
                onCreateClick = {
                  errorMessage = null
                  view = SyncView.CREATE
                },
                onJoinClick = {
                  errorMessage = null
                  view = SyncView.JOIN
                },
                onReconnectClick = { manager.forceReconnect() },
              )

            SyncView.CREATE ->
              CreateRoomContent(
                username = usernameInput,
                onUsernameChange = { usernameInput = it },
                selectedMode = selectedMode,
                onModeChange = { selectedMode = it },
                allowGuestControl = allowGuestControlDraft,
                onAllowGuestControlChange = { allowGuestControlDraft = it },
                isConnecting =
                  connectionState == ConnectionState.CONNECTING ||
                    connectionState == ConnectionState.RECONNECTING,
                bottomPad = bottomPad,
                onCreateSubmit = {
                  val cleanName = usernameInput.trim()
                  if (cleanName.length < 2) {
                    errorMessage = "Please enter a display name (at least 2 characters)."
                    return@CreateRoomContent
                  }
                  onSavedUsernameChange(cleanName)
                  errorMessage = null
                  statusMessage = "Preparing your listening room..."
                  manager.createRoom(cleanName)
                },
              )

            SyncView.JOIN ->
              JoinRoomContent(
                username = usernameInput,
                onUsernameChange = { usernameInput = it },
                roomCodeInput = roomCodeInput,
                onRoomCodeChange = { roomCodeInput = it },
                isConnecting =
                  connectionState == ConnectionState.CONNECTING ||
                    connectionState == ConnectionState.RECONNECTING,
                bottomPad = bottomPad,
                onPasteCode = {
                  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  val clip = cm?.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
                  val extracted = extractRoomCodeFromInput(clip)
                  if (extracted.isNotBlank()) {
                    roomCodeInput = extracted
                  } else {
                    Toast.makeText(context, "Clipboard doesn't contain a room code.", Toast.LENGTH_SHORT).show()
                  }
                },
                onJoinSubmit = {
                  val cleanName = usernameInput.trim()
                  val cleanCode = extractRoomCodeFromInput(roomCodeInput)
                  if (cleanName.length < 2) {
                    errorMessage = "Please enter a display name (at least 2 characters)."
                    return@JoinRoomContent
                  }
                  if (cleanCode.length < 4) {
                    errorMessage = "Enter a valid room code or invitation link."
                    return@JoinRoomContent
                  }
                  onSavedUsernameChange(cleanName)
                  errorMessage = null
                  statusMessage = "Finding your people..."
                  manager.joinRoom(cleanCode, cleanName)
                },
              )
          }
        }
      }
    }
  }

  // Shared Queue Modal Bottom Sheet
  if (showQueueSheet && roomState != null) {
    ModalBottomSheet(
      onDismissRequest = { showQueueSheet = false },
      containerColor = if (isNothing) nothingTokens.surface1 else BottomSheetDefaults.ContainerColor,
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Shared Queue (${roomState!!.queue.size})",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        if (roomState!!.queue.isEmpty()) {
          Text(
            text = "Queue is empty. Play a song or wait for the host to queue tracks.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(roomState!!.queue) { track ->
              QueueTrackRow(track = track)
            }
          }
        }
      }
    }
  }

  // Host Room Settings Bottom Sheet
  if (showSettingsSheet && roomState != null && isHost) {
    ModalBottomSheet(
      onDismissRequest = { showSettingsSheet = false },
      containerColor = if (isNothing) nothingTokens.surface1 else BottomSheetDefaults.ContainerColor,
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = "Room Settings",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Allow members to control playback",
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = "When off, only the host can play, pause, seek, or skip.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
          Switch(
            checked = roomState!!.allowParticipantControl,
            onCheckedChange = { manager.updateRoomSettings(it) },
          )
        }
      }
    }
  }

  // Leave Room Confirmation
  if (showLeaveConfirm) {
    AlertDialog(
      onDismissRequest = { showLeaveConfirm = false },
      title = { Text("Leave Listening Room?") },
      text = { Text("You will disconnect from ${roomState?.roomCode ?: "this room"}.") },
      confirmButton = {
        TextButton(
          onClick = {
            showLeaveConfirm = false
            manager.leaveRoom()
            view = SyncView.HOME
            statusMessage = null
          },
        ) {
          Text("Leave", color = colors.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLeaveConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun SyncHomeContent(
  connectionState: ConnectionState,
  modeAccent: Color,
  animate: Boolean,
  persistedCode: String?,
  bottomPad: androidx.compose.ui.unit.Dp,
  onCreateClick: () -> Unit,
  onJoinClick: () -> Unit,
  onReconnectClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPad),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          SyncWaveformVisualizer(
            color = modeAccent,
            animate = animate,
            modifier = Modifier.fillMaxWidth().height(54.dp),
          )
          Text(
            text = "VYRA SYNC",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = colors.onSurface,
          )
          Text(
            text = "One beat. One room. Together.",
            style = MaterialTheme.typography.titleSmall,
            color = modeAccent,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text =
              "Host a real-time listening session or join friends with a room code. Playback, queue, and chat stay synced through the Listen Together server.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    if (!persistedCode.isNullOrBlank() && connectionState != ConnectionState.CONNECTED) {
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(Icons.Rounded.Refresh, null, tint = modeAccent)
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Reconnecting to room $persistedCode",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Tap to resume your previous session.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
            OutlinedButton(onClick = onReconnectClick, shape = CircleShape) {
              Text("Reconnect")
            }
          }
        }
      }
    }

    item {
      SyncHeroActionCard(
        title = "Create a Listening Room",
        subtitle = "Generate a live room code, invite friends, and control playback together.",
        icon = Icons.Rounded.AddCircleOutline,
        accent = Color(0xFF22D3EE),
        onClick = onCreateClick,
      )
    }

    item {
      SyncHeroActionCard(
        title = "Join a Listening Room",
        subtitle = "Enter a room code or paste an invitation link to listen along.",
        icon = Icons.Rounded.GroupAdd,
        accent = Color(0xFF8B5CF6),
        onClick = onJoinClick,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateRoomContent(
  username: String,
  onUsernameChange: (String) -> Unit,
  selectedMode: SyncRoomMode,
  onModeChange: (SyncRoomMode) -> Unit,
  allowGuestControl: Boolean,
  onAllowGuestControlChange: (Boolean) -> Unit,
  isConnecting: Boolean,
  bottomPad: androidx.compose.ui.unit.Dp,
  onCreateSubmit: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPad),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Host Identity",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text("Your display name") },
            placeholder = { Text("e.g. Jayanth") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Room Vibe (Local Theme Accent)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SyncRoomMode.entries.forEach { mode ->
              FilterChip(
                selected = selectedMode == mode,
                onClick = { onModeChange(mode) },
                label = { Text(mode.label, maxLines = 1) },
              )
            }
          }
          Text(
            text = selectedMode.tagline,
            style = MaterialTheme.typography.bodySmall,
            color = selectedMode.accent,
          )
        }
      }
    }

    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Room Access & Controls",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Lock, null, tint = colors.primary, modifier = Modifier.size(18.dp))
            Text(
              text = "Host approval required to join (enforced by server).",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Allow members to control playback",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = "Otherwise playback stays host-only.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
              )
            }
            Switch(checked = allowGuestControl, onCheckedChange = onAllowGuestControlChange)
          }
        }
      }
    }

    item {
      Button(
        onClick = onCreateSubmit,
        enabled = !isConnecting,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().height(52.dp),
      ) {
        if (isConnecting) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = colors.onPrimary,
          )
          Spacer(Modifier.width(8.dp))
          Text("Preparing your listening room...")
        } else {
          Icon(Icons.Rounded.AddCircleOutline, null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Create Room", fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun JoinRoomContent(
  username: String,
  onUsernameChange: (String) -> Unit,
  roomCodeInput: String,
  onRoomCodeChange: (String) -> Unit,
  isConnecting: Boolean,
  bottomPad: androidx.compose.ui.unit.Dp,
  onPasteCode: () -> Unit,
  onJoinSubmit: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPad),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Join a Listening Room",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            label = { Text("Your display name") },
            placeholder = { Text("e.g. Alex") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          OutlinedTextField(
            value = roomCodeInput,
            onValueChange = { onRoomCodeChange(it.uppercase()) },
            label = { Text("Room code or invitation link") },
            placeholder = { Text("e.g. AB12CD") },
            singleLine = true,
            trailingIcon = {
              IconButton(onClick = onPasteCode) {
                Icon(Icons.Rounded.ContentPaste, contentDescription = "Paste")
              }
            },
            modifier = Modifier.fillMaxWidth(),
          )
          Text(
            text = "The host will receive your join request and can approve you into the room.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }
      }
    }

    item {
      Button(
        onClick = onJoinSubmit,
        enabled = !isConnecting,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().height(52.dp),
      ) {
        if (isConnecting) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            strokeWidth = 2.dp,
            color = colors.onPrimary,
          )
          Spacer(Modifier.width(8.dp))
          Text("Finding your people...")
        } else {
          Icon(Icons.Rounded.GroupAdd, null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Join Room", fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
private fun LiveSyncRoomContent(
  room: RoomState,
  userId: String?,
  isHost: Boolean,
  canControl: Boolean,
  selectedMode: SyncRoomMode,
  pendingJoinRequests: List<JoinRequestPayload>,
  pendingSuggestions: List<SuggestionReceivedPayload>,
  chatCount: Int,
  activeReaction: String?,
  animate: Boolean,
  bottomPad: androidx.compose.ui.unit.Dp,
  onCopyCode: () -> Unit,
  onShare: () -> Unit,
  onOpenChat: () -> Unit,
  onOpenQueue: () -> Unit,
  onSyncNow: () -> Unit,
  onLeave: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onSkipPrev: () -> Unit,
  onSkipNext: () -> Unit,
  onApproveJoin: (String) -> Unit,
  onRejectJoin: (String) -> Unit,
  onApproveSuggestion: (String) -> Unit,
  onRejectSuggestion: (String) -> Unit,
  onKickUser: (String) -> Unit,
  onTransferHost: (String) -> Unit,
  onReactionTap: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val accent = selectedMode.accent
  val currentTrack = room.currentTrack

  LazyColumn(
    modifier = modifier.fillMaxWidth(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPad),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Room Code & Invite Strip
    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ROOM CODE",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
            )
            Text(
              text = room.roomCode,
              style =
                MaterialTheme.typography.titleLarge.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.ExtraBold,
                ),
              color = accent,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onCopyCode) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy code")
            }
            IconButton(onClick = onShare) {
              Icon(Icons.Rounded.Share, contentDescription = "Share room")
            }
          }
        }
      }
    }

    // Now Playing Card
    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(0.76f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
          ) {
            if (!currentTrack?.thumbnail.isNullOrBlank()) {
              AsyncImage(
                model = currentTrack?.thumbnail,
                contentDescription = currentTrack?.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(64.dp),
              )
            }
            if (activeReaction != null) {
              Text(
                text = activeReaction,
                style = MaterialTheme.typography.displayLarge,
                modifier = Modifier.align(Alignment.Center),
              )
            }
          }

          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = currentTrack?.title ?: "Waiting for the host...",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
            Text(
              text =
                currentTrack?.let {
                  listOfNotNull(it.artist, it.album?.takeIf { a -> a.isNotBlank() }).joinToString(" · ")
                } ?: "Start playing a track to sync everyone in the room.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }

          SyncWaveformVisualizer(
            color = accent,
            animate = animate && room.isPlaying,
            modifier = Modifier.fillMaxWidth().height(28.dp),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
          ) {
            IconButton(onClick = onSkipPrev, enabled = canControl) {
              Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(30.dp))
            }
            Surface(
              shape = CircleShape,
              color = if (canControl) accent else colors.surfaceContainerHighest,
              modifier =
                Modifier.size(60.dp)
                  .clip(CircleShape)
                  .clickable(enabled = canControl, onClick = onTogglePlayPause),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (room.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = if (room.isPlaying) "Pause" else "Play",
                  tint = if (canControl) Color.Black else colors.onSurfaceVariant,
                  modifier = Modifier.size(30.dp),
                )
              }
            }
            IconButton(onClick = onSkipNext, enabled = canControl) {
              Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(30.dp))
            }
          }

          if (!canControl) {
            Text(
              text = "Host controls playback in this room",
              style = MaterialTheme.typography.labelSmall,
              color = colors.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Reactions & Quick Room Bar
    item {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SyncReactions.forEach { emoji ->
          Surface(
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            modifier = Modifier.clip(CircleShape).clickable { onReactionTap(emoji) },
          ) {
            Text(text = emoji, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onOpenChat,
          shape = CircleShape,
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.ChatBubbleOutline, null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(if (chatCount > 0) "Chat ($chatCount)" else "Chat", maxLines = 1)
        }
        OutlinedButton(
          onClick = onOpenQueue,
          shape = CircleShape,
          modifier = Modifier.weight(1f),
        ) {
          Icon(Icons.Rounded.QueueMusic, null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Queue (${room.queue.size})", maxLines = 1)
        }
        IconButton(onClick = onSyncNow) {
          Icon(Icons.Rounded.Sync, contentDescription = "Sync now")
        }
      }
    }

    // Pending Join Requests (Host Only)
    if (isHost && pendingJoinRequests.isNotEmpty()) {
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Join Requests (${pendingJoinRequests.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = accent,
            )
            pendingJoinRequests.forEach { req ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(req.username, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                IconButton(onClick = { onApproveJoin(req.userId) }) {
                  Icon(Icons.Rounded.Check, contentDescription = "Approve", tint = Color(0xFF10B981))
                }
                IconButton(onClick = { onRejectJoin(req.userId) }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Decline", tint = colors.error)
                }
              }
            }
          }
        }
      }
    }

    // Pending Track Suggestions (Host Only)
    if (isHost && pendingSuggestions.isNotEmpty()) {
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Song Requests (${pendingSuggestions.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = accent,
            )
            pendingSuggestions.forEach { sug ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(sug.trackInfo.title, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(
                    "by ${sug.fromUsername} · ${sug.trackInfo.artist}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                  )
                }
                IconButton(onClick = { onApproveSuggestion(sug.suggestionId) }) {
                  Icon(Icons.Rounded.Check, contentDescription = "Approve", tint = Color(0xFF10B981))
                }
                IconButton(onClick = { onRejectSuggestion(sug.suggestionId) }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Decline", tint = colors.error)
                }
              }
            }
          }
        }
      }
    }

    // Participants
    item {
      VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Groups, null, tint = accent, modifier = Modifier.size(18.dp))
            Text(
              text = "Listeners (${room.users.size})",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(room.users, key = { it.userId }) { member ->
              ParticipantChip(
                user = member,
                isSelf = member.userId == userId,
                canModerate = isHost && member.userId != userId,
                accent = accent,
                onKick = { onKickUser(member.userId) },
                onTransferHost = { onTransferHost(member.userId) },
              )
            }
          }
        }
      }
    }

    item {
      TextButton(onClick = onLeave, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Rounded.ExitToApp, null, tint = colors.error, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Leave Room", color = colors.error)
      }
    }
  }
}

@Composable
private fun ParticipantChip(
  user: UserInfo,
  isSelf: Boolean,
  canModerate: Boolean,
  accent: Color,
  onKick: () -> Unit,
  onTransferHost: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  var expanded by remember { mutableStateOf(false) }

  Box {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
      modifier =
        Modifier.width(72.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable(enabled = canModerate) { expanded = true }
          .padding(vertical = 4.dp),
    ) {
      Box(contentAlignment = Alignment.BottomEnd) {
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(CircleShape)
              .background(if (user.isHost) accent.copy(alpha = 0.22f) else colors.surfaceContainerHigh)
              .border(
                width = if (user.isHost) 2.dp else 1.dp,
                color = if (user.isHost) accent else colors.outlineVariant.copy(alpha = 0.3f),
                shape = CircleShape,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = user.username.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (user.isHost) accent else colors.onSurface,
          )
        }
        Box(
          modifier =
            Modifier.size(12.dp)
              .clip(CircleShape)
              .background(if (user.isConnected) Color(0xFF10B981) else Color.Gray)
              .border(2.dp, colors.surface, CircleShape),
        )
      }
      Text(
        text = if (isSelf) "${user.username} (You)" else user.username,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
      if (user.isHost) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Icon(Icons.Rounded.Star, null, tint = accent, modifier = Modifier.size(11.dp))
          Text("Host", style = MaterialTheme.typography.labelSmall, color = accent)
        }
      }
    }

    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      DropdownMenuItem(
        text = { Text("Make Host") },
        leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null) },
        onClick = {
          expanded = false
          onTransferHost()
        },
      )
      DropdownMenuItem(
        text = { Text("Remove from Room", color = colors.error) },
        leadingIcon = { Icon(Icons.Rounded.PersonRemove, null, tint = colors.error) },
        onClick = {
          expanded = false
          onKick()
        },
      )
    }
  }
}

@Composable
private fun QueueTrackRow(track: TrackInfo) {
  val colors = MaterialTheme.colorScheme
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(colors.surfaceContainerHigh.copy(alpha = 0.6f))
        .padding(10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    AsyncImage(
      model = track.thumbnail,
      contentDescription = track.title,
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(track.title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text(
        text =
          buildString {
            append(track.artist)
            track.suggestedBy?.takeIf { it.isNotBlank() }?.let { append(" · Added by $it") }
          },
        style = MaterialTheme.typography.bodySmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun SyncHeroActionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  VyraThemedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(
            Brush.horizontalGradient(
              colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
            ),
          )
          .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.2f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(26.dp))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }
      Icon(Icons.Rounded.ChevronRight, null, tint = accent)
    }
  }
}

@Composable
private fun ConnectionStatusBadge(
  state: ConnectionState,
  rttMs: Long,
  accent: Color,
) {
  val (label, dotColor) =
    when (state) {
      ConnectionState.CONNECTED ->
        (if (rttMs > 0) "${rttMs}ms" else "ONLINE") to Color(0xFF10B981)
      ConnectionState.CONNECTING -> "CONNECTING" to accent
      ConnectionState.RECONNECTING -> "RECONNECTING" to Color(0xFFF59E0B)
      ConnectionState.ERROR -> "ERROR" to MaterialTheme.colorScheme.error
      ConnectionState.DISCONNECTED -> "OFFLINE" to Color.Gray
    }
  Surface(
    shape = CircleShape,
    color = dotColor.copy(alpha = 0.14f),
    border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.4f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = dotColor,
      )
    }
  }
}

@Composable
private fun SyncWaveformVisualizer(
  color: Color,
  animate: Boolean,
  modifier: Modifier = Modifier,
) {
  val phase =
    if (animate) {
      rememberInfiniteTransition(label = "sync_wave")
        .animateFloat(
          initialValue = 0f,
          targetValue = (Math.PI * 2.0).toFloat(),
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 2200, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "wave_phase",
        )
        .value
    } else {
      0f
    }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val midY = h / 2f
    val path = Path()
    val steps = 48
    for (i in 0..steps) {
      val x = w * (i.toFloat() / steps)
      val norm = i.toFloat() / steps
      val env = sin(norm * Math.PI).toFloat()
      val y = midY + sin(norm * 10f + phase) * (h * 0.36f) * env
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
      path = path,
      color = color.copy(alpha = 0.85f),
      style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
    )
    drawLine(
      color = color.copy(alpha = 0.18f),
      start = Offset(0f, midY),
      end = Offset(w, midY),
      strokeWidth = 1.dp.toPx(),
    )
  }
}
