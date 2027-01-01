package vyra.music.nikk21.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vyra.music.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import vyra.music.nikk21.LocalListenTogetherManager
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.LocalPlayerConnection
import vyra.music.nikk21.listentogether.ConnectionState
import vyra.music.nikk21.listentogether.LiveRoomMessage
import vyra.music.nikk21.listentogether.MessageDeliveryStatus
import vyra.music.nikk21.listentogether.RepliedMessage
import vyra.music.nikk21.ui.utils.safeOpenUri

private val ChatQuickReactions = listOf("🔥", "❤️", "🎧", "✨", "👏", "🙌", "🎶", "💯", "😭", "🤘")
private val AvatarPalette =
  listOf(
    Color(0xFF00B4D8),
    Color(0xFF8A2BE2),
    Color(0xFFE91E63),
    Color(0xFF10B981),
    Color(0xFFF59E0B),
    Color(0xFF6366F1),
  )
private const val InitialPageSize = 30
private const val PageStepSize = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentTogetherScreen(navController: NavController) {
  val context = LocalContext.current
  val manager = LocalListenTogetherManager.current
  val playerConnection = LocalPlayerConnection.current
  val windowInsets = LocalPlayerAwareWindowInsets.current

  if (manager == null) {
    Scaffold(
      topBar = {
        TopAppBar(
          title = { Text("Live Chat", fontWeight = FontWeight.Bold) },
          navigationIcon = {
            IconButton(onClick = { navController.navigateUp() }) {
              Icon(painterResource(R.drawable.arrow_back), contentDescription = "Back")
            }
          },
        )
      },
      contentWindowInsets = windowInsets,
    ) { padding ->
      Box(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(36.dp),
          )
          Text(
            text = "Live Chat unavailable",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Join or create a VYRA SYNC room first to start chatting.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
    return
  }

  val allMessages by manager.roomMessages.collectAsState()
  val reactions by manager.reactions.collectAsState()
  val supportsChat by manager.supportsChat.collectAsState()
  val userId by manager.userId.collectAsState()
  val roomState by manager.roomState.collectAsState()
  val connectionState by manager.connectionState.collectAsState()
  val isConnected = connectionState == ConnectionState.CONNECTED && roomState != null
  val canChat = isConnected && supportsChat
  val currentTrack = roomState?.currentTrack

  var visibleCount by remember(roomState?.roomCode) { mutableIntStateOf(InitialPageSize) }
  val hiddenCount = (allMessages.size - visibleCount).coerceAtLeast(0)
  val displayedMessages =
    if (hiddenCount > 0) allMessages.takeLast(visibleCount) else allMessages

  var textInput by remember { mutableStateOf("") }
  var replyingTo by remember { mutableStateOf<LiveRoomMessage?>(null) }
  var editingMessage by remember { mutableStateOf<LiveRoomMessage?>(null) }
  var pendingDeleteMessage by remember { mutableStateOf<LiveRoomMessage?>(null) }
  var lastMessageId by remember { mutableStateOf<String?>(null) }

  val lazyListState = rememberLazyListState()
  val focusManager = LocalFocusManager.current
  val inputFocusRequester = remember { FocusRequester() }

  // Auto-scroll only when a genuinely new message is appended at the bottom.
  LaunchedEffect(allMessages.lastOrNull()?.id) {
    val newestId = allMessages.lastOrNull()?.id
    if (newestId != null && newestId != lastMessageId) {
      lastMessageId = newestId
      if (displayedMessages.isNotEmpty() && editingMessage == null) {
        lazyListState.animateScrollToItem(displayedMessages.lastIndex + if (hiddenCount > 0) 1 else 0)
      }
    }
  }

  // If the message being edited gets deleted remotely/locally, exit edit mode safely.
  LaunchedEffect(allMessages, editingMessage?.id) {
    val target = editingMessage ?: return@LaunchedEffect
    val latest = allMessages.firstOrNull { it.id == target.id }
    if (latest == null || latest.isDeleted) {
      editingMessage = null
      textInput = ""
    }
  }

  fun startEditing(message: LiveRoomMessage) {
    if (message.senderId != userId || message.isDeleted) return
    replyingTo = null
    editingMessage = message
    textInput = message.text
    runCatching { inputFocusRequester.requestFocus() }
  }

  fun cancelEditing() {
    editingMessage = null
    textInput = ""
    focusManager.clearFocus()
  }

  fun submitInput() {
    val trimmed = textInput.trim()
    if (trimmed.isEmpty()) return
    if (!supportsChat) {
      Toast.makeText(
          context,
          "This server doesn't support live chat. Switch to Hugging Face Sync.",
          Toast.LENGTH_LONG,
        )
        .show()
      return
    }
    if (!isConnected) {
      Toast.makeText(context, "Not connected to a room right now.", Toast.LENGTH_SHORT).show()
      return
    }

    val activeEdit = editingMessage
    if (activeEdit != null) {
      val updated = manager.editChatMessage(activeEdit.id, trimmed)
      if (updated) {
        editingMessage = null
        textInput = ""
        focusManager.clearFocus()
      } else {
        Toast.makeText(context, "Couldn't save edit. Original message preserved.", Toast.LENGTH_SHORT).show()
      }
      return
    }

    val replyData = replyingTo?.let { RepliedMessage(it.senderName, it.text) }
    val sent = manager.sendChatMessage(trimmed, replyData)
    if (sent) {
      textInput = ""
      replyingTo = null
      focusManager.clearFocus()
    } else {
      Toast.makeText(context, "Couldn't send message. Tap failed message to retry.", Toast.LENGTH_SHORT).show()
    }
  }

  fun sendReaction(emoji: String) {
    if (!supportsChat) {
      Toast.makeText(
          context,
          "Switch to Hugging Face Sync in Sync Settings for live reactions.",
          Toast.LENGTH_LONG,
        )
        .show()
      return
    }
    if (!isConnected) {
      Toast.makeText(context, "Connect to a room to react.", Toast.LENGTH_SHORT).show()
      return
    }
    if (!manager.sendReaction(emoji)) {
      Toast.makeText(context, "Couldn't send reaction.", Toast.LENGTH_SHORT).show()
    }
  }

  fun copyMessage(message: LiveRoomMessage) {
    if (message.isDeleted) return
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("Message", message.text))
    Toast.makeText(context, "Message copied", Toast.LENGTH_SHORT).show()
  }

  fun shareNowPlayingToChat() {
    val mediaId = currentTrack?.id ?: playerConnection?.player?.currentMediaItem?.mediaId
    val title = currentTrack?.title ?: playerConnection?.player?.mediaMetadata?.title?.toString()
    if (mediaId.isNullOrBlank() || title.isNullOrBlank()) {
      Toast.makeText(context, "No track playing to share.", Toast.LENGTH_SHORT).show()
      return
    }
    val msg = "Now listening: $title\nhttps://music.youtube.com/watch?v=$mediaId"
    if (!manager.sendChatMessage(msg)) {
      Toast.makeText(context, "Couldn't share track right now.", Toast.LENGTH_SHORT).show()
    } else {
      Toast.makeText(context, "Shared track to chat", Toast.LENGTH_SHORT).show()
    }
  }

  val latestReaction = reactions.lastOrNull()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Column {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Live Chat",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
              )
              val dotColor =
                when {
                  connectionState == ConnectionState.RECONNECTING -> Color(0xFFF59E0B)
                  !isConnected -> MaterialTheme.colorScheme.error
                  !supportsChat -> Color(0xFFF59E0B)
                  else -> Color(0xFF10B981)
                }
              Surface(
                shape = CircleShape,
                color = dotColor.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, dotColor.copy(alpha = 0.4f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
                  Text(
                    text =
                      when {
                        connectionState == ConnectionState.RECONNECTING -> "SYNCING"
                        !isConnected -> "OFFLINE"
                        !supportsChat -> "NO CHAT"
                        else -> "LIVE"
                      },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = dotColor,
                  )
                }
              }
            }
            roomState?.let { room ->
              Text(
                text = "Room ${room.roomCode} · ${room.users.size} listening",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        },
        navigationIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(painterResource(R.drawable.arrow_back), contentDescription = "Back")
          }
        },
        actions = {
          if (roomState != null && supportsChat) {
            IconButton(onClick = { shareNowPlayingToChat() }) {
              Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = "Share current song",
              )
            }
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    },
    bottomBar = {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Quick synced emoji reactions strip
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ChatQuickReactions.forEach { emoji ->
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surfaceContainerHigh,
              modifier = Modifier.clip(CircleShape).clickable { sendReaction(emoji) },
            ) {
              Text(
                text = emoji,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }

        // Editing indicator banner
        AnimatedVisibility(
          visible = editingMessage != null,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
        ) {
          editingMessage?.let { target ->
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
              shape = RoundedCornerShape(12.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Editing message",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = target.text,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                TextButton(onClick = { cancelEditing() }) {
                  Text("Cancel")
                }
              }
            }
          }
        }

        // Reply indicator banner
        AnimatedVisibility(
          visible = replyingTo != null && editingMessage == null,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut(),
        ) {
          replyingTo?.let { replyMsg ->
            Surface(
              modifier = Modifier.fillMaxWidth(),
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(12.dp),
            ) {
              Row(
                modifier = Modifier.padding(8.dp).height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.fillMaxHeight()
                      .width(4.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(MaterialTheme.colorScheme.primary),
                )
                Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                  Text(
                    text = replyMsg.senderName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = replyMsg.text,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { replyingTo = null }) {
                  Icon(
                    painter = painterResource(R.drawable.close),
                    contentDescription = "Cancel reply",
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }

        ChatInputArea(
          text = textInput,
          enabled = canChat,
          isEditing = editingMessage != null,
          focusRequester = inputFocusRequester,
          onTextChange = { textInput = it },
          onSend = { submitInput() },
        )
      }
    },
    contentWindowInsets = windowInsets,
  ) { padding ->
    Box(
      modifier =
        Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.surface),
    ) {
      if (roomState == null) {
        EmptyChatPlaceholder(
          title = "Not in a room",
          subtitle = "Join or create a VYRA SYNC room to chat with friends.",
        )
      } else if (!supportsChat) {
        Column(
          modifier = Modifier.fillMaxSize().padding(28.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Icon(
            imageVector = Icons.Rounded.WifiOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(40.dp),
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Chat isn't supported on this server",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text =
              "Metrolist Server only supports playback sync and rejects chat messages. Switch to Hugging Face Sync in Sync Settings for live chat, editing, deletion, and emoji reactions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { navController.navigate("settings/integrations/listen_together") },
          ) {
            Text("Switch Server")
          }
        }
      } else if (displayedMessages.isEmpty()) {
        EmptyChatPlaceholder(
          title = "No messages yet",
          subtitle = "Say hello or send a reaction to kick off the vibe!",
        )
      } else {
        LazyColumn(
          state = lazyListState,
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 16.dp, bottom = 20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (hiddenCount > 0) {
            item(key = "load_earlier") {
              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.surfaceContainerHigh,
                  modifier =
                    Modifier.clip(CircleShape).clickable {
                      visibleCount += PageStepSize
                    },
                ) {
                  Text(
                    text = "Load earlier messages ($hiddenCount more)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                  )
                }
              }
            }
          }

          items(
            items = displayedMessages,
            key = { it.id },
          ) { message ->
            MessageItem(
              message = message,
              isMe = message.senderId == userId,
              isBeingEdited = editingMessage?.id == message.id,
              onReply = {
                editingMessage = null
                replyingTo = it
              },
              onEdit = { startEditing(it) },
              onCopy = { copyMessage(it) },
              onDelete = { pendingDeleteMessage = it },
              onRetry = {
                if (!manager.retrySendMessage(it.id)) {
                  Toast.makeText(context, "Still unable to send. Check connection.", Toast.LENGTH_SHORT).show()
                }
              },
            )
          }
        }
      }

      // Live incoming reaction pill overlay at top center of chat.
      AnimatedVisibility(
        visible = latestReaction != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp),
      ) {
        latestReaction?.let { reaction ->
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.95f),
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(text = reaction.emoji, fontSize = 18.sp)
              Text(
                text = if (reaction.isSelf) "You reacted" else "${reaction.username} reacted",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }
    }
  }

  // Delete Message confirmation dialog
  pendingDeleteMessage?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingDeleteMessage = null },
      title = { Text("Delete message?") },
      text = { Text("This will remove the message for everyone in the room.") },
      confirmButton = {
        TextButton(
          onClick = {
            val ok = manager.deleteChatMessage(target.id)
            if (!ok) {
              Toast.makeText(context, "Couldn't delete message. Check connection.", Toast.LENGTH_SHORT).show()
            }
            pendingDeleteMessage = null
          },
        ) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteMessage = null }) { Text("Cancel") }
      },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageItem(
  message: LiveRoomMessage,
  isMe: Boolean,
  isBeingEdited: Boolean,
  onReply: (LiveRoomMessage) -> Unit,
  onEdit: (LiveRoomMessage) -> Unit,
  onCopy: (LiveRoomMessage) -> Unit,
  onDelete: (LiveRoomMessage) -> Unit,
  onRetry: (LiveRoomMessage) -> Unit,
) {
  var showActions by remember { mutableStateOf(false) }
  val colors = MaterialTheme.colorScheme
  val avatarColor = remember(message.senderId) {
    AvatarPalette[abs(message.senderId.hashCode()) % AvatarPalette.size]
  }
  val bubbleColor =
    when {
      message.isDeleted -> colors.surfaceContainerLow
      isMe -> colors.primaryContainer
      else -> colors.surfaceVariant
    }
  val textColor =
    when {
      message.isDeleted -> colors.onSurfaceVariant
      isMe -> colors.onPrimaryContainer
      else -> colors.onSurfaceVariant
    }
  val replyBgColor =
    if (isMe) colors.primary.copy(alpha = 0.1f)
    else colors.onSurface.copy(alpha = 0.05f)

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
    verticalAlignment = Alignment.Bottom,
  ) {
    if (!isMe) {
      Box(
        modifier =
          Modifier.padding(end = 8.dp, bottom = 2.dp)
            .size(30.dp)
            .clip(CircleShape)
            .background(avatarColor.copy(alpha = 0.24f))
            .border(1.dp, avatarColor.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = message.senderName.take(1).uppercase(),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = avatarColor,
        )
      }
    }

    Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
      if (!isMe) {
        Text(
          text = message.senderName,
          style = MaterialTheme.typography.labelSmall,
          color = avatarColor,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(start = 6.dp, bottom = 3.dp),
        )
      }

      Box {
        Surface(
          color = bubbleColor,
          shape =
            RoundedCornerShape(
              topStart = 16.dp,
              topEnd = 16.dp,
              bottomStart = if (isMe) 16.dp else 4.dp,
              bottomEnd = if (isMe) 4.dp else 16.dp,
            ),
          border =
            if (isBeingEdited) BorderStroke(1.5.dp, colors.primary)
            else null,
          tonalElevation = if (message.isDeleted) 0.dp else 2.dp,
          modifier =
            Modifier.widthIn(max = 272.dp)
              .combinedClickable(
                enabled = !message.isDeleted,
                onClick = {
                  if (message.deliveryStatus == MessageDeliveryStatus.FAILED && isMe) {
                    onRetry(message)
                  } else {
                    showActions = true
                  }
                },
                onLongClick = { showActions = true },
              ),
        ) {
          Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            if (!message.isDeleted) {
              message.replyTo?.let { reply ->
                Surface(
                  color = replyBgColor,
                  shape = RoundedCornerShape(8.dp),
                  modifier = Modifier.padding(bottom = 6.dp).fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(8.dp).height(IntrinsicSize.Min)) {
                    Box(
                      modifier =
                        Modifier.fillMaxHeight()
                          .width(3.dp)
                          .clip(RoundedCornerShape(1.5.dp))
                          .background(colors.primary),
                    )
                    Column(modifier = Modifier.padding(start = 10.dp)) {
                      Text(
                        text = reply.username,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                      )
                      Text(
                        text = formatMessageWithLinks(reply.message),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = textColor.copy(alpha = 0.8f),
                        fontSize = 12.sp,
                      )
                    }
                  }
                }
              }
            }

            if (message.isDeleted) {
              Text(
                text = "This message was deleted",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = textColor.copy(alpha = 0.72f),
              )
            } else {
              Text(
                text = formatMessageWithLinks(message.text),
                style = MaterialTheme.typography.bodyMedium,
                color = textColor,
              )
            }

            Row(
              modifier = Modifier.align(Alignment.End).padding(top = 3.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              if (message.isEdited) {
                Text(
                  text = "(edited)",
                  style = MaterialTheme.typography.labelSmall,
                  fontStyle = FontStyle.Italic,
                  color = textColor.copy(alpha = 0.65f),
                )
              }
              Text(
                text = formatTime(message.createdAt),
                style = MaterialTheme.typography.labelSmall,
                color = textColor.copy(alpha = 0.6f),
              )
              if (isMe && !message.isDeleted) {
                when (message.deliveryStatus) {
                  MessageDeliveryStatus.SENDING ->
                    Text(
                      text = "Sending…",
                      style = MaterialTheme.typography.labelSmall,
                      color = textColor.copy(alpha = 0.6f),
                    )
                  MessageDeliveryStatus.SENT ->
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Sent",
                      tint = textColor.copy(alpha = 0.65f),
                      modifier = Modifier.size(12.dp),
                    )
                  MessageDeliveryStatus.FAILED ->
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = "Failed",
                        tint = colors.error,
                        modifier = Modifier.size(13.dp),
                      )
                      Text(
                        text = "Retry",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.error,
                      )
                    }
                }
              }
            }
          }
        }

        DropdownMenu(expanded = showActions, onDismissRequest = { showActions = false }) {
          if (isMe && message.deliveryStatus == MessageDeliveryStatus.FAILED) {
            DropdownMenuItem(
              text = { Text("Retry Send") },
              leadingIcon = { Icon(Icons.Rounded.Refresh, null) },
              onClick = {
                showActions = false
                onRetry(message)
              },
            )
          }
          DropdownMenuItem(
            text = { Text("Reply") },
            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Reply, null) },
            onClick = {
              showActions = false
              onReply(message)
            },
          )
          // Ownership gate: Edit & Delete appear strictly for the current user's own messages.
          if (isMe && !message.isDeleted && message.deliveryStatus != MessageDeliveryStatus.SENDING) {
            DropdownMenuItem(
              text = { Text("Edit Message") },
              leadingIcon = { Icon(Icons.Rounded.Edit, null) },
              onClick = {
                showActions = false
                onEdit(message)
              },
            )
          }
          DropdownMenuItem(
            text = { Text("Copy") },
            leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
            onClick = {
              showActions = false
              onCopy(message)
            },
          )
          if (isMe && !message.isDeleted) {
            DropdownMenuItem(
              text = { Text("Delete Message", color = colors.error) },
              leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = colors.error) },
              onClick = {
                showActions = false
                onDelete(message)
              },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChatInputArea(
  text: String,
  enabled: Boolean,
  isEditing: Boolean,
  focusRequester: FocusRequester,
  onTextChange: (String) -> Unit,
  onSend: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val canSubmit = enabled && text.isNotBlank()
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    shape = RoundedCornerShape(28.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
      OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        placeholder = {
          Text(
            when {
              !enabled -> "Waiting for connection..."
              isEditing -> "Update your message..."
              else -> stringResource(R.string.type_message)
            },
          )
        },
        modifier = Modifier.weight(1f).padding(end = 8.dp).focusRequester(focusRequester),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
          ),
        maxLines = 4,
        keyboardOptions =
          KeyboardOptions(imeAction = ImeAction.Send, keyboardType = KeyboardType.Text),
        keyboardActions = KeyboardActions(onSend = { onSend() }),
      )

      FloatingActionButton(
        onClick = { if (canSubmit) onSend() },
        shape = CircleShape,
        containerColor =
          if (canSubmit) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor =
          if (canSubmit) MaterialTheme.colorScheme.onPrimary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(46.dp),
        elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp),
      ) {
        if (isEditing) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Save edit",
            modifier = Modifier.size(22.dp),
          )
        } else {
          Icon(
            painter = painterResource(R.drawable.send_chat),
            contentDescription = stringResource(R.string.send),
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyChatPlaceholder(
  title: String = "No messages yet",
  subtitle: String = "Start the conversation!",
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.size(120.dp)
          .clip(CircleShape)
          .background(
            Brush.verticalGradient(
              listOf(
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.secondaryContainer,
              ),
            ),
          ),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        painter = painterResource(R.drawable.chat_msg),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(56.dp),
      )
    }
    Spacer(modifier = Modifier.height(24.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun formatMessageWithLinks(text: String): AnnotatedString {
  val context = LocalContext.current
  val ytMusicRegex = Regex("(https?://music\\.youtube\\.com/[\\w\\-\\.\\?&=\\%/]*)")
  val matches = ytMusicRegex.findAll(text)

  if (matches.none()) return AnnotatedString(text)

  return buildAnnotatedString {
    var lastIdx = 0
    for (match in matches) {
      append(text.substring(lastIdx, match.range.first))

      val url = match.value
      val linkAnnotation =
        LinkAnnotation.Url(
          url = url,
          styles =
            TextLinkStyles(
              style =
                SpanStyle(
                  color = MaterialTheme.colorScheme.primary,
                  textDecoration = TextDecoration.Underline,
                  fontWeight = FontWeight.Bold,
                ),
            ),
          linkInteractionListener = {
            try {
              val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply { `package` = context.packageName }
              context.startActivity(intent)
              Toast.makeText(context, "Playing now", Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
              context.safeOpenUri(url)
            }
          },
        )

      withLink(linkAnnotation) { append(url) }
      lastIdx = match.range.last + 1
    }
    if (lastIdx < text.length) {
      append(text.substring(lastIdx))
    }
  }
}

private fun formatTime(timestamp: Long): String {
  if (timestamp <= 0L) return ""
  val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
  return sdf.format(Date(timestamp))
}
