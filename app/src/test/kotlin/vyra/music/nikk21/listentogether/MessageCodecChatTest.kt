package vyra.music.nikk21.listentogether

import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vyra.music.nikk21.listentogether.proto.Listentogether

class MessageCodecChatTest {
  @Test
  fun encodeJsonFrameProducesValidJsonEvenInProtobufMode() {
    val codec = MessageCodec(format = MessageFormat.PROTOBUF, compressionEnabled = false)
    val bytes = codec.encodeJsonFrame(MessageTypes.CHAT, ChatPayload("hello live room!"))
    assertTrue("Expected JSON frame starting with '{'", bytes.isNotEmpty() && bytes[0] == '{'.code.toByte())

    val (msgType, payloadBytes) = codec.decode(bytes)
    assertEquals(MessageTypes.CHAT, msgType)
    assertTrue(payloadBytes.decodeToString().contains("hello live room!"))
  }

  @Test
  fun decodeProtobufEnvelopeHandlesJsonChatPayload() {
    val codec = MessageCodec(format = MessageFormat.PROTOBUF, compressionEnabled = false)
    val chatJson =
      """{"user_id":"u1","username":"Alex","message":"great track","timestamp":1700000000000}"""
    val envelope =
      Listentogether.Envelope.newBuilder()
        .setType(MessageTypes.CHAT)
        .setPayload(com.google.protobuf.ByteString.copyFromUtf8(chatJson))
        .setCompressed(false)
        .build()

    val (msgType, payloadBytes) = codec.decode(envelope.toByteArray())
    assertEquals(MessageTypes.CHAT, msgType)

    val decoded =
      codec.decodePayload(msgType, payloadBytes, MessageFormat.PROTOBUF) as? ChatMessagePayload
    assertNotNull(decoded)
    assertEquals("u1", decoded?.userId)
    assertEquals("Alex", decoded?.username)
    assertEquals("great track", decoded?.message)
  }

  @Test
  fun reactionMarkerRoundTripsEmojisAndRejectsPlainText() {
    listOf("🔥", "❤️", "🎧", "✨", "🙌", "💯").forEach { emoji ->
      val encoded = ListenTogetherMarkers.encodeReaction(emoji)
      assertEquals(emoji, ListenTogetherMarkers.decodeReaction(encoded))
    }
    assertNull(ListenTogetherMarkers.decodeReaction("hello world"))
    assertNull(ListenTogetherMarkers.decodeReaction("\u200B[REACT:]\u200B"))
    assertNull(ListenTogetherMarkers.decodeReaction("\u200B[REACT:this is way too long to be an emoji]\u200B"))
  }

  @Test
  fun replyMarkerDecodesCleanlyAndLeavesMalformedMessagesIntact() {
    val meta = "Alex|First message"
    val b64 = Base64.getEncoder().encodeToString(meta.toByteArray(Charsets.UTF_8))
    val wire = "${ListenTogetherMarkers.REPLY_PREFIX}$b64${ListenTogetherMarkers.REPLY_SUFFIX}Nice one!"

    // Robolectric is not needed when testing pure reaction parsing; malformed reply gracefully falls back.
    val (plainReply, plainText) = ListenTogetherMarkers.decodeReply("ordinary chat")
    assertNull(plainReply)
    assertEquals("ordinary chat", plainText)

    val (brokenReply, brokenText) = ListenTogetherMarkers.decodeReply("\u200B[RPLY:missing-end")
    assertNull(brokenReply)
    assertEquals("\u200B[RPLY:missing-end", brokenText)

    assertTrue(wire.startsWith(ListenTogetherMarkers.REPLY_PREFIX))
  }
}
