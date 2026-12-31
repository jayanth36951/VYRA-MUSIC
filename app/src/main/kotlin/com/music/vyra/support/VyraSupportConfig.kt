package vyra.music.nikk21.support

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.math.BigDecimal
import java.math.RoundingMode
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

enum class SupportPaymentMethod(val id: String, val label: String) {
  UPI("UPI", "UPI"),
  BUY_ME_A_COFFEE("BUY_ME_A_COFFEE", "Buy Me a Coffee"),
  PAYPAL("PAYPAL", "PayPal");

  companion object {
    fun fromId(id: String?): SupportPaymentMethod =
      entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: UPI
  }
}

object VyraSupportConfig {
  const val DEFAULT_UPI_ID: String = "jayanth121@ptyes"
  const val DEFAULT_PAYEE_NAME: String = "VYRA Music"
  const val DEFAULT_NOTE: String = "Support VYRA Music"
  const val DEFAULT_CURRENCY: String = "INR"
  const val DEFAULT_AMOUNT: String = "99"

  val PRESET_AMOUNTS: List<String> = listOf("49", "99", "199", "299", "499")
  val SUPPORTED_CURRENCIES: List<String> = listOf("INR", "USD", "EUR", "GBP")

  private val UPI_ID_REGEX = Regex("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z0-9.-]{2,64}$")
  private val MIN_AMOUNT = BigDecimal.ONE
  private val MAX_AMOUNT = BigDecimal("100000")

  fun currencySymbol(currencyCode: String): String =
    when (currencyCode.uppercase(Locale.ROOT)) {
      "INR" -> "₹"
      "USD" -> "$"
      "EUR" -> "€"
      "GBP" -> "£"
      else -> currencyCode.uppercase(Locale.ROOT)
    }

  fun isValidUpiId(rawUpiId: String): Boolean =
    UPI_ID_REGEX.matches(rawUpiId.trim())

  fun parseAndValidateAmount(rawAmount: String): String? {
    val trimmed = rawAmount.trim()
    if (trimmed.isEmpty()) return null
    val decimal = trimmed.toBigDecimalOrNull() ?: return null
    if (decimal.compareTo(MIN_AMOUNT) < 0 || decimal.compareTo(MAX_AMOUNT) > 0) return null
    val scaled = decimal.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
    return scaled.toPlainString()
  }

  fun isValidHttpsUrl(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    return runCatching {
      val uri = URI(trimmed)
      val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
      val host = uri.host?.lowercase(Locale.ROOT) ?: return false
      scheme == "https" && host.isNotBlank() && uri.rawUserInfo.isNullOrEmpty()
    }.getOrDefault(false)
  }

  private fun encodeQueryValue(value: String): String =
    URLEncoder.encode(value, StandardCharsets.UTF_8.name()).replace("+", "%20")

  /**
   * Builds a standard UPI deep-link URI:
   * `upi://pay?pa=jayanth121@ptyes&pn=VYRA%20Music&cu=INR&am=99&tn=Support%20VYRA%20Music`
   */
  fun buildUpiPaymentUri(
    upiId: String = DEFAULT_UPI_ID,
    payeeName: String = DEFAULT_PAYEE_NAME,
    currency: String = DEFAULT_CURRENCY,
    amount: String = DEFAULT_AMOUNT,
    note: String = DEFAULT_NOTE,
  ): String? {
    val cleanUpi = upiId.trim().ifEmpty { DEFAULT_UPI_ID }
    if (!isValidUpiId(cleanUpi)) return null
    val validAmount = parseAndValidateAmount(amount) ?: return null
    val cleanCurrency =
      currency.trim().uppercase(Locale.ROOT).takeIf { it in SUPPORTED_CURRENCIES }
        ?: DEFAULT_CURRENCY
    val cleanName = payeeName.trim().ifEmpty { DEFAULT_PAYEE_NAME }
    val cleanNote = note.trim().ifEmpty { DEFAULT_NOTE }

    return buildString {
      append("upi://pay?pa=")
      append(cleanUpi)
      append("&pn=")
      append(encodeQueryValue(cleanName))
      append("&cu=")
      append(cleanCurrency)
      append("&am=")
      append(validAmount)
      append("&tn=")
      append(encodeQueryValue(cleanNote))
    }
  }

  /**
   * Generates a crisp, scannable QR code Bitmap for the supplied UPI payment URI.
   * Uses high-contrast black modules on a white background with a standard quiet zone.
   */
  fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
    if (content.isBlank() || sizePx <= 0) return null
    return runCatching {
      val hints =
        mapOf(
          EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
          EncodeHintType.MARGIN to 2,
          EncodeHintType.CHARACTER_SET to "UTF-8",
        )
      val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
      val width = matrix.width
      val height = matrix.height
      val pixels = IntArray(width * height)
      for (y in 0 until height) {
        val offset = y * width
        for (x in 0 until width) {
          pixels[offset + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
        }
      }
      Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
        setPixels(pixels, 0, width, 0, 0, width, height)
      }
    }.getOrNull()
  }

  /**
   * Opens compatible installed UPI apps using Android's standard ACTION_VIEW intent chooser.
   * Never assumes payment success; authorization happens strictly inside the user's UPI app.
   */
  fun launchUpiPayment(context: Context, paymentUri: String): Boolean {
    if (!paymentUri.startsWith("upi://pay?", ignoreCase = true)) return false
    return try {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(paymentUri)).apply {
          addCategory(Intent.CATEGORY_DEFAULT)
        }
      val chooser = Intent.createChooser(intent, "Pay using UPI")
      chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(chooser)
      true
    } catch (_: ActivityNotFoundException) {
      false
    } catch (_: SecurityException) {
      false
    }
  }

  /**
   * Opens an external HTTPS support link (Buy Me a Coffee / PayPal) in the user's browser.
   */
  fun openExternalSupportUrl(context: Context, rawUrl: String): Boolean {
    if (!isValidHttpsUrl(rawUrl)) return false
    return try {
      val intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(rawUrl.trim())).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
      true
    } catch (_: ActivityNotFoundException) {
      false
    } catch (_: SecurityException) {
      false
    }
  }
}
