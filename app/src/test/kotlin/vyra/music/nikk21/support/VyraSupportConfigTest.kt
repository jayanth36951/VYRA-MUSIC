package vyra.music.nikk21.support

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class VyraSupportConfigTest {

  @Test
  fun defaultUpiIdMatchesConfiguredValue() {
    assertEquals("jayanth121@ptyes", VyraSupportConfig.DEFAULT_UPI_ID)
  }

  @Test
  fun buildUpiPaymentUriMatchesExpectedFormat() {
    val uri = VyraSupportConfig.buildUpiPaymentUri(amount = "99")
    assertEquals(
      "upi://pay?pa=jayanth121@ptyes&pn=VYRA%20Music&cu=INR&am=99&tn=Support%20VYRA%20Music",
      uri,
    )
  }

  @Test
  fun buildUpiPaymentUriSupportsAllPresetAndCustomAmounts() {
    VyraSupportConfig.PRESET_AMOUNTS.forEach { preset ->
      val uri = VyraSupportConfig.buildUpiPaymentUri(amount = preset)
      assertNotNull("Expected valid URI for preset $preset", uri)
      assertTrue(uri!!.contains("&am=$preset&"))
      assertTrue(uri.contains("pa=jayanth121@ptyes"))
    }

    val customDecimal = VyraSupportConfig.buildUpiPaymentUri(amount = "149.50")
    assertNotNull(customDecimal)
    assertTrue(customDecimal!!.contains("&am=149.5&"))

    val wholeDecimal = VyraSupportConfig.buildUpiPaymentUri(amount = "250.00")
    assertNotNull(wholeDecimal)
    assertTrue(wholeDecimal!!.contains("&am=250&"))
  }

  @Test
  fun buildUpiPaymentUriRejectsInvalidAmountsAndUpiIds() {
    assertNull(VyraSupportConfig.buildUpiPaymentUri(amount = "0"))
    assertNull(VyraSupportConfig.buildUpiPaymentUri(amount = "-50"))
    assertNull(VyraSupportConfig.buildUpiPaymentUri(amount = "abc"))
    assertNull(VyraSupportConfig.buildUpiPaymentUri(amount = "999999"))
    assertNull(VyraSupportConfig.buildUpiPaymentUri(upiId = "not-a-upi-id", amount = "99"))
    assertNull(VyraSupportConfig.buildUpiPaymentUri(upiId = "user@", amount = "99"))
  }

  @Test
  fun upiAndHttpsValidatorsBehaveStrictly() {
    assertTrue(VyraSupportConfig.isValidUpiId("jayanth121@ptyes"))
    assertTrue(VyraSupportConfig.isValidUpiId("name.123@okaxis"))
    assertFalse(VyraSupportConfig.isValidUpiId("jayanth121"))
    assertFalse(VyraSupportConfig.isValidUpiId("jayanth121 ptyes"))

    assertTrue(VyraSupportConfig.isValidHttpsUrl("https://buymeacoffee.com/vyramusic"))
    assertFalse(VyraSupportConfig.isValidHttpsUrl("http://buymeacoffee.com/vyramusic"))
    assertFalse(VyraSupportConfig.isValidHttpsUrl("javascript:alert(1)"))
    assertFalse(VyraSupportConfig.isValidHttpsUrl(""))
  }

  @Test
  fun generateQrBitmapProducesScannableSizedBitmap() {
    val uri = VyraSupportConfig.buildUpiPaymentUri(amount = "99")!!
    val bitmap = VyraSupportConfig.generateQrBitmap(uri, sizePx = 256)
    assertNotNull(bitmap)
    assertEquals(256, bitmap!!.width)
    assertEquals(256, bitmap.height)
  }

  @Test
  fun currencySymbolsMatchExpectedValues() {
    assertEquals("₹", VyraSupportConfig.currencySymbol("INR"))
    assertEquals("$", VyraSupportConfig.currencySymbol("USD"))
    assertEquals("€", VyraSupportConfig.currencySymbol("EUR"))
    assertEquals("£", VyraSupportConfig.currencySymbol("GBP"))
  }
}
