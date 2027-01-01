package vyra.music.nikk21.listentogether

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveRoomChatTest {

  @Test
  fun codecRoundTripsNewMessageWithAndWithoutReply() {
    val reply = RepliedMessage("Alex", "Original track?")
    val wire = LiveRoomChatCodec.encodeNewMessage("msg-1", "Check this drop!", reply)
    val decoded = LiveRoomChatCodec.decode(wire) as WireChatEvent.NewMessage

    assertEquals("msg-1", decoded.id)
    assertEquals("Check this drop!", decoded.text)
    assertEquals(reply, decoded.replyTo)

    val plain = LiveRoomChatCodec.decode("Legacy message from old client") as WireChatEvent.NewMessage
    assertNull(plain.id)
    assertEquals("Legacy message from old client", plain.text)
    assertNull(plain.replyTo)
  }

  @Test
  fun codecRoundTripsEditDeleteAndReactionMarkers() {
    val editWire = LiveRoomChatCodec.encodeEditMessage("msg-42", 1_700_000_010_000L, "Updated text")
    val edit = LiveRoomChatCodec.decode(editWire) as WireChatEvent.EditMessage
    assertEquals("msg-42", edit.targetId)
    assertEquals(1_700_000_010_000L, edit.editedAt)
    assertEquals("Updated text", edit.newText)

    val delWire = LiveRoomChatCodec.encodeDeleteMessage("msg-42")
    val del = LiveRoomChatCodec.decode(delWire) as WireChatEvent.DeleteMessage
    assertEquals("msg-42", del.targetId)

    val reactWire = LiveRoomChatCodec.encodeReaction("🔥")
    val react = LiveRoomChatCodec.decode(reactWire) as WireChatEvent.Reaction
    assertEquals("🔥", react.emoji)
  }

  @Test
  fun optimisticSendDeduplicatesOnServerEchoAndTracksFailedStatus() {
    val store = LiveRoomChatStore()
    store.addPendingOutgoing(
      roomId = "ROOM1",
      senderId = "uA",
      senderName = "Alice",
      text = "Hello room",
      replyTo = null,
      messageId = "id-1",
      createdAt = 1000L,
    )
    assertEquals(MessageDeliveryStatus.SENDING, store.snapshot().single().deliveryStatus)

    store.markDeliveryStatus("id-1", MessageDeliveryStatus.FAILED)
    assertEquals(MessageDeliveryStatus.FAILED, store.snapshot().single().deliveryStatus)
    assertEquals("Hello room", store.snapshot().single().text)

    // Retry echo from server promotes to SENT without duplicating.
    store.applyIncomingNew(
      roomId = "ROOM1",
      messageId = "id-1",
      senderId = "uA",
      senderName = "Alice",
      text = "Hello room",
      serverTimestamp = 1050L,
      replyTo = null,
    )
    assertEquals(1, store.snapshot().size)
    assertEquals(MessageDeliveryStatus.SENT, store.snapshot().single().deliveryStatus)
  }

  @Test
  fun editPreservesIdAndOrderAndBlocksUnauthorizedOrStaleEdits() {
    val store = LiveRoomChatStore()
    store.applyIncomingNew("ROOM1", "m1", "uA", "Alice", "First", 1000L, null)
    store.applyIncomingNew("ROOM1", "m2", "uB", "Bob", "Second", 2000L, null)
    store.applyIncomingNew("ROOM1", "m3", "uA", "Alice", "Third", 3000L, null)

    // User B tries to edit User A's message -> MUST BE REJECTED
    val (spoofOk, _) = store.applyEdit("ROOM1", "m1", "uB", "Hacked", 4000L)
    assertFalse(spoofOk)
    assertEquals("First", store.snapshot()[0].text)
    assertNull(store.snapshot()[0].editedAt)

    // Whitespace-only edit -> MUST BE REJECTED
    val (blankOk, _) = store.applyEdit("ROOM1", "m1", "uA", "   ", 4000L)
    assertFalse(blankOk)
    assertEquals("First", store.snapshot()[0].text)

    // Valid edit by owner -> preserves id, createdAt, and chronological index 0
    val (editOk, _) = store.applyEdit("ROOM1", "m1", "uA", "First (fixed)", 4000L)
    assertTrue(editOk)
    val edited = store.snapshot()[0]
    assertEquals("m1", edited.id)
    assertEquals(1000L, edited.createdAt)
    assertEquals(4000L, edited.editedAt)
    assertTrue(edited.isEdited)
    assertEquals("First (fixed)", edited.text)
    assertEquals(listOf("m1", "m2", "m3"), store.snapshot().map { it.id })

    // Stale edit older than 4000L -> MUST NOT overwrite newer edit
    val (staleOk, _) = store.applyEdit("ROOM1", "m1", "uA", "Old version", 3500L)
    assertFalse(staleOk)
    assertEquals("First (fixed)", store.snapshot()[0].text)
  }

  @Test
  fun deleteEnforcesOwnershipAndPreventsSubsequentEdits() {
    val store = LiveRoomChatStore()
    store.applyIncomingNew("ROOM1", "m1", "uA", "Alice", "Secret", 1000L, null)

    // User B cannot delete User A's message
    val (spoofDel, _) = store.applyDelete("ROOM1", "m1", "uB", 2000L)
    assertFalse(spoofDel)
    assertFalse(store.snapshot().single().isDeleted)
    assertEquals("Secret", store.snapshot().single().text)

    // Owner deletes message
    val (delOk, _) = store.applyDelete("ROOM1", "m1", "uA", 2000L)
    assertTrue(delOk)
    val deleted = store.snapshot().single()
    assertTrue(deleted.isDeleted)
    assertEquals("", deleted.text)
    assertNotNull(deleted.editedAt)

    // Cannot edit after deletion
    val (editAfterDel, _) = store.applyEdit("ROOM1", "m1", "uA", "Resurrect", 3000L)
    assertFalse(editAfterDel)
    assertTrue(store.snapshot().single().isDeleted)
  }

  @Test
  fun roomScopingIsolatesMessagesAcrossRooms() {
    val store = LiveRoomChatStore()
    store.applyIncomingNew("ROOM_A", "m1", "uA", "Alice", "In A", 1000L, null)
    // Message from ROOM_B while active room is ROOM_A is ignored
    store.applyIncomingNew("ROOM_B", "m2", "uB", "Bob", "In B", 2000L, null)
    assertEquals(1, store.snapshot().size)
    assertEquals("ROOM_A", store.snapshot().single().roomId)

    // Switching rooms clears previous room messages
    store.setRoom("ROOM_B")
    assertTrue(store.snapshot().isEmpty())
    store.applyIncomingNew("ROOM_B", "m2", "uB", "Bob", "In B", 2000L, null)
    assertEquals("m2", store.snapshot().single().id)
  }
}
