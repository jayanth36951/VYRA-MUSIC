package vyra.music.nikk21.listentogether

import java.util.Base64
import java.util.UUID

/**
 * Delivery status for messages rendered inside a VYRA SYNC Live Room.
 */
enum class MessageDeliveryStatus {
  SENDING,
  SENT,
  FAILED,
}

/**
 * Structured message model for a VYRA SYNC Live Room.
 */
data class LiveRoomMessage(
  val id: String,
  val roomId: String,
  val senderId: String,
  val senderName: String,
  val senderAvatar: String? = null,
  val text: String,
  val createdAt: Long,
  val editedAt: Long? = null,
  val isDeleted: Boolean = false,
  val replyTo: RepliedMessage? = null,
  val deliveryStatus: MessageDeliveryStatus = MessageDeliveryStatus.SENT,
) {
  val isEdited: Boolean
    get() = editedAt != null && !isDeleted
}

/**
 * Decoded wire event transported over `MessageTypes.CHAT` on chat-capable sync servers.
 */
internal sealed interface WireChatEvent {
  data class NewMessage(
    val id: String?,
    val text: String,
    val replyTo: RepliedMessage?,
  ) : WireChatEvent

  data class EditMessage(
    val targetId: String,
    val editedAt: Long,
    val newText: String,
  ) : WireChatEvent

  data class DeleteMessage(
    val targetId: String,
  ) : WireChatEvent

  data class Reaction(
    val emoji: String,
  ) : WireChatEvent
}

/**
 * Pure Kotlin wire encoder/decoder for Live Room chat, edits, deletes, replies, and reactions.
 * Uses `java.util.Base64` so it runs cleanly in JVM unit tests without Robolectric.
 */
internal object LiveRoomChatCodec {
  const val MSG_PREFIX = "\u200B[MSG:"
  const val EDIT_PREFIX = "\u200B[EDIT:"
  const val DEL_PREFIX = "\u200B[DEL:"
  const val REPLY_PREFIX = "\u200B[RPLY:"
  const val REACT_PREFIX = "\u200B[REACT:"
  const val SUFFIX = "]\u200B"

  fun newMessageId(): String = UUID.randomUUID().toString()

  fun encodeNewMessage(
    id: String,
    text: String,
    replyTo: RepliedMessage? = null,
  ): String {
    val replyPart =
      if (replyTo != null) {
        val meta = "${replyTo.username}|${replyTo.message}"
        val encoded = Base64.getEncoder().encodeToString(meta.toByteArray(Charsets.UTF_8))
        "$REPLY_PREFIX$encoded$SUFFIX"
      } else {
        ""
      }
    return "$MSG_PREFIX$id$SUFFIX$replyPart$text"
  }

  fun encodeEditMessage(
    targetId: String,
    editedAtMs: Long,
    newText: String,
  ): String = "$EDIT_PREFIX$targetId|$editedAtMs$SUFFIX$newText"

  fun encodeDeleteMessage(targetId: String): String = "$DEL_PREFIX$targetId$SUFFIX"

  fun encodeReaction(emoji: String): String = "$REACT_PREFIX${emoji.trim()}$SUFFIX"

  fun decode(raw: String, fallbackReplyTo: RepliedMessage? = null): WireChatEvent {
    // 1. Reaction marker
    if (raw.startsWith(REACT_PREFIX) && raw.endsWith(SUFFIX)) {
      val emoji = raw.removePrefix(REACT_PREFIX).removeSuffix(SUFFIX).trim()
      if (emoji.isNotEmpty() && emoji.length <= 16) {
        return WireChatEvent.Reaction(emoji)
      }
    }

    // 2. Delete marker
    if (raw.startsWith(DEL_PREFIX) && raw.endsWith(SUFFIX)) {
      val targetId = raw.removePrefix(DEL_PREFIX).removeSuffix(SUFFIX).trim()
      if (targetId.isNotEmpty()) {
        return WireChatEvent.DeleteMessage(targetId)
      }
    }

    // 3. Edit marker
    if (raw.startsWith(EDIT_PREFIX)) {
      val endIdx = raw.indexOf(SUFFIX)
      if (endIdx != -1) {
        val header = raw.substring(EDIT_PREFIX.length, endIdx)
        val parts = header.split("|", limit = 2)
        val targetId = parts.getOrNull(0)?.trim().orEmpty()
        val editedAt = parts.getOrNull(1)?.trim()?.toLongOrNull() ?: 0L
        val newText = raw.substring(endIdx + SUFFIX.length)
        if (targetId.isNotEmpty()) {
          return WireChatEvent.EditMessage(
            targetId = targetId,
            editedAt = editedAt,
            newText = newText,
          )
        }
      }
    }

    // 4. Optional message-ID prefix + optional reply prefix
    var body = raw
    var msgId: String? = null
    if (body.startsWith(MSG_PREFIX)) {
      val endIdx = body.indexOf(SUFFIX)
      if (endIdx != -1) {
        msgId = body.substring(MSG_PREFIX.length, endIdx).trim().takeIf { it.isNotEmpty() }
        body = body.substring(endIdx + SUFFIX.length)
      }
    }

    var replyTo = fallbackReplyTo
    if (body.startsWith(REPLY_PREFIX)) {
      val endIdx = body.indexOf(SUFFIX)
      if (endIdx != -1) {
        val encoded = body.substring(REPLY_PREFIX.length, endIdx)
        val decoded =
          runCatching {
              String(Base64.getDecoder().decode(encoded), Charsets.UTF_8)
            }
            .getOrNull()
        val parts = decoded?.split("|", limit = 2)
        if (parts != null && parts.size == 2) {
          replyTo = RepliedMessage(parts[0], parts[1])
          body = body.substring(endIdx + SUFFIX.length)
        }
      }
    }

    return WireChatEvent.NewMessage(id = msgId, text = body, replyTo = replyTo)
  }

  /**
   * Generates a deterministic ID for legacy messages sent without a `[MSG:...]` header
   * so duplicates across reconnects are still suppressed.
   */
  fun fallbackMessageId(senderId: String, timestamp: Long, text: String): String =
    "legacy_${senderId}_${timestamp}_${text.hashCode()}"
}

/**
 * Pure, ownership-enforcing, conflict-safe state reducer for a Live Room's messages.
 */
internal class LiveRoomChatStore(
  private val maxMessages: Int = 500,
) {
  var currentRoomId: String? = null
    private set

  private var messages: List<LiveRoomMessage> = emptyList()

  fun snapshot(): List<LiveRoomMessage> = messages

  fun setRoom(roomId: String?) {
    if (roomId == currentRoomId) return
    currentRoomId = roomId
    messages = emptyList()
  }

  fun clear() {
    currentRoomId = null
    messages = emptyList()
  }

  fun addPendingOutgoing(
    roomId: String,
    senderId: String,
    senderName: String,
    text: String,
    replyTo: RepliedMessage?,
    messageId: String,
    createdAt: Long,
  ): List<LiveRoomMessage> {
    if (currentRoomId != roomId) {
      currentRoomId = roomId
      messages = emptyList()
    }
    val existing = messages.firstOrNull { it.id == messageId }
    if (existing != null) {
      messages =
        messages.map {
          if (it.id == messageId) it.copy(deliveryStatus = MessageDeliveryStatus.SENDING)
          else it
        }
      return messages
    }
    val pending =
      LiveRoomMessage(
        id = messageId,
        roomId = roomId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        createdAt = createdAt,
        replyTo = replyTo,
        deliveryStatus = MessageDeliveryStatus.SENDING,
      )
    messages = appendSorted(messages, pending)
    return messages
  }

  fun markDeliveryStatus(messageId: String, status: MessageDeliveryStatus): List<LiveRoomMessage> {
    messages = messages.map { msg ->
      if (msg.id == messageId) msg.copy(deliveryStatus = status) else msg
    }
    return messages
  }

  fun applyIncomingNew(
    roomId: String,
    messageId: String,
    senderId: String,
    senderName: String,
    text: String,
    serverTimestamp: Long,
    replyTo: RepliedMessage?,
  ): List<LiveRoomMessage> {
    if (currentRoomId != null && currentRoomId != roomId) return messages
    if (currentRoomId == null) currentRoomId = roomId

    val existingIndex = messages.indexOfFirst { it.id == messageId }
    if (existingIndex != -1) {
      val existing = messages[existingIndex]
      // Deduplicate: promote pending/failed local echo to SENT while keeping any newer edit/delete.
      val merged =
        if (existing.isDeleted || existing.editedAt != null) {
          existing.copy(deliveryStatus = MessageDeliveryStatus.SENT)
        } else {
          existing.copy(
            senderName = senderName.ifBlank { existing.senderName },
            createdAt = if (serverTimestamp > 0L) minOf(existing.createdAt, serverTimestamp) else existing.createdAt,
            deliveryStatus = MessageDeliveryStatus.SENT,
          )
        }
      messages = messages.toMutableList().apply { set(existingIndex, merged) }
      return messages
    }

    val ts = if (serverTimestamp > 0L) serverTimestamp else System.currentTimeMillis()
    val newMessage =
      LiveRoomMessage(
        id = messageId,
        roomId = roomId,
        senderId = senderId,
        senderName = senderName,
        text = text,
        createdAt = ts,
        replyTo = replyTo,
        deliveryStatus = MessageDeliveryStatus.SENT,
      )
    messages = appendSorted(messages, newMessage)
    return messages
  }

  /**
   * Applies an edit only if:
   * - target message exists in the active room,
   * - `senderId` matches the original message's `senderId` (ownership check),
   * - target message is not deleted,
   * - `editedAt` is newer than or equal to any previous edit timestamp (conflict safety).
   *
   * Preserves original `id`, `createdAt`, and chronological position.
   */
  fun applyEdit(
    roomId: String,
    targetId: String,
    senderId: String,
    newText: String,
    editedAt: Long,
  ): Pair<Boolean, List<LiveRoomMessage>> {
    if (currentRoomId != roomId) return false to messages
    val cleanText = newText.trim()
    if (cleanText.isEmpty()) return false to messages

    val index = messages.indexOfFirst { it.id == targetId }
    if (index == -1) return false to messages
    val existing = messages[index]
    if (existing.senderId != senderId || existing.isDeleted) return false to messages

    val effectiveEditedAt = if (editedAt > 0L) editedAt else System.currentTimeMillis()
    val prevVersion = existing.editedAt ?: existing.createdAt
    if (effectiveEditedAt < prevVersion) return false to messages

    val updated =
      existing.copy(
        text = cleanText,
        editedAt = effectiveEditedAt,
        deliveryStatus = MessageDeliveryStatus.SENT,
      )
    messages = messages.toMutableList().apply { set(index, updated) }
    return true to messages
  }

  /**
   * Marks a message deleted only if `senderId` owns it. Preserves chronological position.
   */
  fun applyDelete(
    roomId: String,
    targetId: String,
    senderId: String,
    deletedAt: Long,
  ): Pair<Boolean, List<LiveRoomMessage>> {
    if (currentRoomId != roomId) return false to messages
    val index = messages.indexOfFirst { it.id == targetId }
    if (index == -1) return false to messages
    val existing = messages[index]
    if (existing.senderId != senderId) return false to messages
    if (existing.isDeleted) return true to messages

    val updated =
      existing.copy(
        text = "",
        isDeleted = true,
        editedAt = if (deletedAt > 0L) deletedAt else System.currentTimeMillis(),
        deliveryStatus = MessageDeliveryStatus.SENT,
      )
    messages = messages.toMutableList().apply { set(index, updated) }
    return true to messages
  }

  private fun appendSorted(
    list: List<LiveRoomMessage>,
    item: LiveRoomMessage,
  ): List<LiveRoomMessage> {
    val updated = (list + item).sortedBy { it.createdAt }
    return if (updated.size > maxMessages) updated.takeLast(maxMessages) else updated
  }
}
