package vyra.music.nikk21.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import com.vyra.music.R
import vyra.music.nikk21.constants.SupportBuyMeACoffeeUrlKey
import vyra.music.nikk21.constants.SupportCurrencyKey
import vyra.music.nikk21.constants.SupportCustomAmountKey
import vyra.music.nikk21.constants.SupportEnabledKey
import vyra.music.nikk21.constants.SupportPayPalUrlKey
import vyra.music.nikk21.constants.SupportPaymentMethodKey
import vyra.music.nikk21.constants.SupportSelectedAmountKey
import vyra.music.nikk21.constants.SupportUpiIdKey
import vyra.music.nikk21.support.SupportPaymentMethod
import vyra.music.nikk21.support.VyraSupportConfig
import vyra.music.nikk21.ui.component.VyraThemedCard
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.ui.utils.backToMain
import vyra.music.nikk21.utils.rememberPreference
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SupportDeveloperScreen(
  navController: NavController,
  scrollBehavior: TopAppBarScrollBehavior,
) {
  val context = LocalContext.current
  val vyra = LocalVyraThemeState.current
  val colors = MaterialTheme.colorScheme
  val animationsAllowed = vyra.animationsEnabled && !vyra.reducedMotion

  // Persisted Support configuration
  val (supportEnabled, onSupportEnabledChange) =
    rememberPreference(SupportEnabledKey, defaultValue = true)
  val (selectedAmountPref, onSelectedAmountChange) =
    rememberPreference(SupportSelectedAmountKey, defaultValue = VyraSupportConfig.DEFAULT_AMOUNT)
  val (customAmountPref, onCustomAmountChange) =
    rememberPreference(SupportCustomAmountKey, defaultValue = "")
  val (paymentMethodPref, onPaymentMethodChange) =
    rememberPreference(SupportPaymentMethodKey, defaultValue = SupportPaymentMethod.UPI.id)
  val (currencyPref, onCurrencyChange) =
    rememberPreference(SupportCurrencyKey, defaultValue = VyraSupportConfig.DEFAULT_CURRENCY)
  val (upiIdPref, onUpiIdChange) =
    rememberPreference(SupportUpiIdKey, defaultValue = VyraSupportConfig.DEFAULT_UPI_ID)
  val (bmacUrlPref, onBmacUrlChange) =
    rememberPreference(SupportBuyMeACoffeeUrlKey, defaultValue = "")
  val (paypalUrlPref, onPaypalUrlChange) =
    rememberPreference(SupportPayPalUrlKey, defaultValue = "")

  val activePaymentMethod = SupportPaymentMethod.fromId(paymentMethodPref)
  val activeCurrency =
    currencyPref.takeIf { it in VyraSupportConfig.SUPPORTED_CURRENCIES }
      ?: VyraSupportConfig.DEFAULT_CURRENCY
  val symbol = VyraSupportConfig.currencySymbol(activeCurrency)
  val effectiveUpiId =
    upiIdPref.trim().takeIf { VyraSupportConfig.isValidUpiId(it) }
      ?: VyraSupportConfig.DEFAULT_UPI_ID

  val isCustomSelected = selectedAmountPref == "CUSTOM"
  val effectiveAmountRaw = if (isCustomSelected) customAmountPref else selectedAmountPref
  val validatedAmount = VyraSupportConfig.parseAndValidateAmount(effectiveAmountRaw)
  val isAmountValid = validatedAmount != null

  val upiUri =
    remember(effectiveUpiId, activeCurrency, validatedAmount) {
      validatedAmount?.let { amount ->
        VyraSupportConfig.buildUpiPaymentUri(
          upiId = effectiveUpiId,
          payeeName = VyraSupportConfig.DEFAULT_PAYEE_NAME,
          currency = activeCurrency,
          amount = amount,
          note = VyraSupportConfig.DEFAULT_NOTE,
        )
      }
    }

  var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
  var isGeneratingQr by remember { mutableStateOf(false) }
  var upiReturnedNoteVisible by rememberSaveable { mutableStateOf(false) }
  var showConfigSection by rememberSaveable { mutableStateOf(false) }
  var upiDraft by remember(upiIdPref) { mutableStateOf(upiIdPref) }
  var bmacDraft by remember(bmacUrlPref) { mutableStateOf(bmacUrlPref) }
  var paypalDraft by remember(paypalUrlPref) { mutableStateOf(paypalUrlPref) }

  LaunchedEffect(upiUri) {
    if (upiUri == null) {
      qrBitmap = null
      isGeneratingQr = false
      return@LaunchedEffect
    }
    isGeneratingQr = true
    qrBitmap = withContext(Dispatchers.Default) { VyraSupportConfig.generateQrBitmap(upiUri, 512) }
    isGeneratingQr = false
  }

  fun copyUpiId() {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("VYRA Music UPI ID", effectiveUpiId))
    Toast.makeText(context, "UPI ID copied: $effectiveUpiId", Toast.LENGTH_SHORT).show()
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .windowInsetsPadding(
          LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal),
        ),
  ) {
    TopAppBar(
      title = {
        Text(
          text = "Buy Me a Coffee",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
      },
      navigationIcon = {
        IconButton(onClick = navController::navigateUp) {
          Icon(
            painter = painterResource(R.drawable.arrow_back),
            contentDescription = "Back",
          )
        }
      },
      actions = {
        IconButton(onClick = { navController.backToMain() }) {
          Icon(
            painter = painterResource(R.drawable.home_outlined),
            contentDescription = "Home",
          )
        }
      },
      scrollBehavior = scrollBehavior,
    )

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 8.dp,
          bottom =
            LocalPlayerAwareWindowInsets.current
              .only(WindowInsetsSides.Bottom)
              .asPaddingValues()
              .calculateBottomPadding() + 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // 1. Hero Branding + Steaming Coffee Cup Illustration
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Image(
                painter = painterResource(R.drawable.ic_launcher_nobg),
                contentDescription = "VYRA Music",
                modifier = Modifier.size(22.dp),
                colorFilter = ColorFilter.tint(colors.primary),
              )
              Text(
                text = "VYRA MUSIC",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
              )
            }

            AnimatedCoffeeCupIllustration(
              primaryColor = colors.primary,
              secondaryColor = colors.secondary,
              surfaceColor = colors.surfaceContainerHighest,
              onSurfaceColor = colors.onSurface,
              animate = animationsAllowed,
              modifier = Modifier.size(120.dp),
            )

            Text(
              text = "Buy Me a Coffee ☕",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
              color = colors.onSurface,
              textAlign = TextAlign.Center,
            )

            Text(
              text =
                "VYRA Music is built with care to deliver a fast, ad-free, and customizable music experience. If you enjoy using it, consider buying a coffee to support development and future updates.",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      // 2. Contribution Amount Selection (₹49, ₹99, ₹199, ₹299, ₹499, Custom)
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Choose an amount",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
              )
              Text(
                text = activeCurrency,
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
                fontWeight = FontWeight.SemiBold,
              )
            }

            val options = VyraSupportConfig.PRESET_AMOUNTS + "CUSTOM"
            options.chunked(3).forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                rowItems.forEach { option ->
                  val selected = selectedAmountPref == option
                  val label = if (option == "CUSTOM") "Custom" else "$symbol$option"
                  val subtitle =
                    when (option) {
                      "49" -> "Espresso"
                      "99" -> "Latte"
                      "199" -> "2 Coffees"
                      "299" -> "Mega Cup"
                      "499" -> "Supporter"
                      else -> "Your choice"
                    }
                  AmountOptionCard(
                    label = label,
                    subtitle = subtitle,
                    selected = selected,
                    animate = animationsAllowed,
                    onClick = {
                      onSelectedAmountChange(option)
                      upiReturnedNoteVisible = false
                    },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            AnimatedVisibility(visible = isCustomSelected) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                  value = customAmountPref,
                  onValueChange = { input ->
                    val filtered = input.filter { it.isDigit() || it == '.' }
                    if (filtered.count { it == '.' } <= 1) {
                      onCustomAmountChange(filtered)
                    }
                  },
                  label = { Text("Custom amount ($symbol)") },
                  placeholder = { Text("e.g. 150") },
                  singleLine = true,
                  isError = customAmountPref.isNotBlank() && !isAmountValid,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  supportingText = {
                    val text =
                      if (customAmountPref.isNotBlank() && !isAmountValid) {
                        "Enter a valid amount between ${symbol}1 and ${symbol}100,000."
                      } else {
                        "Updates the UPI link and QR code automatically."
                      }
                    Text(text)
                  },
                  modifier = Modifier.fillMaxWidth(),
                )
              }
            }
          }
        }
      }

      // 3. UPI Payment Card
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(38.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AccountBalanceWallet,
                  contentDescription = null,
                  tint = colors.primary,
                  modifier = Modifier.size(20.dp),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "UPI Payment" + if (activePaymentMethod == SupportPaymentMethod.UPI) " · Preferred" else "",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onSurface,
                )
                Text(
                  text = "Pay securely with any installed UPI app",
                  style = MaterialTheme.typography.bodySmall,
                  color = colors.onSurfaceVariant,
                )
              }
            }

            // UPI ID Box with Copy Button
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = colors.surfaceContainerHigh,
              border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.22f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "UPI ID",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                  )
                  Text(
                    text = effectiveUpiId,
                    style =
                      MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                      ),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                OutlinedButton(
                  onClick = ::copyUpiId,
                  shape = CircleShape,
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy UPI ID",
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(6.dp))
                  Text("Copy", style = MaterialTheme.typography.labelMedium)
                }
              }
            }

            // Pay Using UPI Primary Action
            Button(
              onClick = {
                val uri = upiUri
                if (uri == null) {
                  Toast.makeText(
                    context,
                    "Please enter a valid contribution amount first.",
                    Toast.LENGTH_SHORT,
                  ).show()
                  return@Button
                }
                val launched = VyraSupportConfig.launchUpiPayment(context, uri)
                if (launched) {
                  upiReturnedNoteVisible = true
                } else {
                  Toast.makeText(
                    context,
                    "No UPI app found. Copy the UPI ID or scan the QR code below.",
                    Toast.LENGTH_LONG,
                  ).show()
                }
              },
              enabled = upiUri != null,
              shape = CircleShape,
              modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Coffee,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                text =
                  if (validatedAmount != null) "Pay $symbol$validatedAmount Using UPI"
                  else "Pay Using UPI",
                fontWeight = FontWeight.SemiBold,
              )
            }

            AnimatedVisibility(visible = upiReturnedNoteVisible) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.Top,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp).padding(top = 2.dp),
                  )
                  Text(
                    text =
                      "UPI app opened. Complete and verify your payment directly inside your UPI app — VYRA Music cannot automatically confirm transactions and never asks for your UPI PIN or OTP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurface,
                  )
                }
              }
            }
          }
        }
      }

      // 4. Dynamic Scannable UPI QR Code Card
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.QrCode2,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "Scan UPI QR Code",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
              )
            }

            Surface(
              shape = RoundedCornerShape(18.dp),
              color = Color.White,
              border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.2f)),
              modifier = Modifier.size(220.dp),
            ) {
              Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(12.dp)) {
                when {
                  isGeneratingQr -> CircularProgressIndicator(color = Color.Black)
                  qrBitmap != null ->
                    Image(
                      bitmap = qrBitmap!!.asImageBitmap(),
                      contentDescription = "UPI QR code for $effectiveUpiId",
                      modifier = Modifier.fillMaxSize(),
                    )
                  else ->
                    Text(
                      text = "Enter a valid amount to generate QR code",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color.DarkGray,
                      textAlign = TextAlign.Center,
                    )
                }
              }
            }

            Text(
              text =
                if (validatedAmount != null) {
                  "Scan with any UPI app to pay $symbol$validatedAmount to $effectiveUpiId"
                } else {
                  "UPI ID: $effectiveUpiId"
                },
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )

            OutlinedButton(
              onClick = ::copyUpiId,
              shape = CircleShape,
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text("Copy UPI ID")
            }
          }
        }
      }

      // 5. Other Support Links (Buy Me a Coffee & PayPal)
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Other Ways to Support",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onSurface,
            )

            ExternalSupportRow(
              title =
                "Buy Me a Coffee Page" +
                  if (activePaymentMethod == SupportPaymentMethod.BUY_ME_A_COFFEE) " · Preferred"
                  else "",
              subtitle =
                if (VyraSupportConfig.isValidHttpsUrl(bmacUrlPref)) bmacUrlPref
                else "Configure your HTTPS link in Support Settings below",
              isConfigured = VyraSupportConfig.isValidHttpsUrl(bmacUrlPref),
              onClick = {
                if (VyraSupportConfig.isValidHttpsUrl(bmacUrlPref)) {
                  if (!VyraSupportConfig.openExternalSupportUrl(context, bmacUrlPref)) {
                    Toast.makeText(context, "Could not open browser link.", Toast.LENGTH_SHORT).show()
                  }
                } else {
                  showConfigSection = true
                  Toast.makeText(
                    context,
                    "Add a Buy Me a Coffee HTTPS URL in Support Settings.",
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
            )

            HorizontalDivider(color = colors.outline.copy(alpha = 0.14f))

            ExternalSupportRow(
              title =
                "PayPal" +
                  if (activePaymentMethod == SupportPaymentMethod.PAYPAL) " · Preferred" else "",
              subtitle =
                if (VyraSupportConfig.isValidHttpsUrl(paypalUrlPref)) paypalUrlPref
                else "Configure your HTTPS link in Support Settings below",
              isConfigured = VyraSupportConfig.isValidHttpsUrl(paypalUrlPref),
              onClick = {
                if (VyraSupportConfig.isValidHttpsUrl(paypalUrlPref)) {
                  if (!VyraSupportConfig.openExternalSupportUrl(context, paypalUrlPref)) {
                    Toast.makeText(context, "Could not open browser link.", Toast.LENGTH_SHORT).show()
                  }
                } else {
                  showConfigSection = true
                  Toast.makeText(
                    context,
                    "Add a PayPal HTTPS URL in Support Settings.",
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
            )
          }
        }
      }

      // 6. Thank-You Appreciation & Security Guarantee
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "Thank you for supporting VYRA Music",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
              )
            }
            Text(
              text =
                "Every bit of support helps keep VYRA Music improving. All payments happen securely inside your chosen payment app — VYRA Music never asks for or stores your UPI PIN, OTP, or banking credentials.",
              style = MaterialTheme.typography.bodySmall,
              color = colors.onSurfaceVariant,
            )
          }
        }
      }

      // 7. Expandable Support Settings Configuration
      item {
        VyraThemedCard(
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
              modifier =
                Modifier.fillMaxWidth().clickable { showConfigSection = !showConfigSection },
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Tune,
                  contentDescription = null,
                  tint = colors.primary,
                  modifier = Modifier.size(20.dp),
                )
                Column {
                  Text(
                    text = "Support Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                  )
                  Text(
                    text = "Visibility, currency, payment method & URLs",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                  )
                }
              }
              Icon(
                imageVector =
                  if (showConfigSection) Icons.Rounded.KeyboardArrowUp
                  else Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
              )
            }

            AnimatedVisibility(visible = showConfigSection) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "Show in Settings",
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text = "Display Buy Me a Coffee inside the Settings menu",
                      style = MaterialTheme.typography.bodySmall,
                      color = colors.onSurfaceVariant,
                    )
                  }
                  Switch(
                    checked = supportEnabled,
                    onCheckedChange = onSupportEnabledChange,
                  )
                }

                HorizontalDivider(color = colors.outline.copy(alpha = 0.14f))

                Text(
                  text = "Preferred payment method",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  SupportPaymentMethod.entries.forEach { method ->
                    FilterChip(
                      selected = activePaymentMethod == method,
                      onClick = { onPaymentMethodChange(method.id) },
                      label = { Text(method.label, maxLines = 1) },
                    )
                  }
                }

                Text(
                  text = "Currency",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  VyraSupportConfig.SUPPORTED_CURRENCIES.forEach { code ->
                    FilterChip(
                      selected = activeCurrency == code,
                      onClick = { onCurrencyChange(code) },
                      label = { Text("${VyraSupportConfig.currencySymbol(code)} $code") },
                    )
                  }
                }

                OutlinedTextField(
                  value = upiDraft,
                  onValueChange = { upiDraft = it },
                  label = { Text("UPI ID") },
                  singleLine = true,
                  isError = upiDraft.isNotBlank() && !VyraSupportConfig.isValidUpiId(upiDraft),
                  supportingText = {
                    Text(
                      if (upiDraft.isNotBlank() && !VyraSupportConfig.isValidUpiId(upiDraft)) {
                        "Invalid UPI ID format (expected name@provider)."
                      } else {
                        "Default: ${VyraSupportConfig.DEFAULT_UPI_ID}"
                      },
                    )
                  },
                  trailingIcon = {
                    IconButton(
                      onClick = {
                        upiDraft = VyraSupportConfig.DEFAULT_UPI_ID
                        onUpiIdChange(VyraSupportConfig.DEFAULT_UPI_ID)
                      },
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = "Reset UPI ID",
                      )
                    }
                  },
                  modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                  value = bmacDraft,
                  onValueChange = { bmacDraft = it },
                  label = { Text("Buy Me a Coffee URL (HTTPS)") },
                  placeholder = { Text("https://buymeacoffee.com/yourname") },
                  singleLine = true,
                  isError = bmacDraft.isNotBlank() && !VyraSupportConfig.isValidHttpsUrl(bmacDraft),
                  modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                  value = paypalDraft,
                  onValueChange = { paypalDraft = it },
                  label = { Text("PayPal URL (HTTPS)") },
                  placeholder = { Text("https://paypal.me/yourname") },
                  singleLine = true,
                  isError =
                    paypalDraft.isNotBlank() && !VyraSupportConfig.isValidHttpsUrl(paypalDraft),
                  modifier = Modifier.fillMaxWidth(),
                )

                Button(
                  onClick = {
                    val trimmedUpi = upiDraft.trim()
                    if (!VyraSupportConfig.isValidUpiId(trimmedUpi)) {
                      Toast.makeText(context, "Enter a valid UPI ID.", Toast.LENGTH_SHORT).show()
                      return@Button
                    }
                    if (bmacDraft.isNotBlank() && !VyraSupportConfig.isValidHttpsUrl(bmacDraft)) {
                      Toast.makeText(
                        context,
                        "Buy Me a Coffee URL must start with https://",
                        Toast.LENGTH_SHORT,
                      ).show()
                      return@Button
                    }
                    if (paypalDraft.isNotBlank() && !VyraSupportConfig.isValidHttpsUrl(paypalDraft)) {
                      Toast.makeText(
                        context,
                        "PayPal URL must start with https://",
                        Toast.LENGTH_SHORT,
                      ).show()
                      return@Button
                    }
                    onUpiIdChange(trimmedUpi)
                    onBmacUrlChange(bmacDraft.trim())
                    onPaypalUrlChange(paypalDraft.trim())
                    Toast.makeText(context, "Support settings saved.", Toast.LENGTH_SHORT).show()
                  },
                  shape = CircleShape,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text("Save Configuration", fontWeight = FontWeight.SemiBold)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AmountOptionCard(
  label: String,
  subtitle: String,
  selected: Boolean,
  animate: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val scale by
    animateFloatAsState(
      targetValue = if (selected && animate) 1.03f else 1f,
      animationSpec = tween(durationMillis = if (animate) 180 else 0),
      label = "amount_scale",
    )
  val containerColor by
    animateColorAsState(
      targetValue =
        if (selected) colors.primary.copy(alpha = 0.16f) else colors.surfaceContainerHigh,
      animationSpec = tween(durationMillis = if (animate) 180 else 0),
      label = "amount_bg",
    )
  val borderColor by
    animateColorAsState(
      targetValue = if (selected) colors.primary else colors.outline.copy(alpha = 0.18f),
      animationSpec = tween(durationMillis = if (animate) 180 else 0),
      label = "amount_border",
    )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = containerColor,
    border = BorderStroke(if (selected) 1.6.dp else 1.dp, borderColor),
    modifier = modifier.scale(scale).clickable(onClick = onClick),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = if (selected) colors.primary else colors.onSurface,
          maxLines = 1,
        )
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(14.dp),
          )
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ExternalSupportRow(
  title: String,
  subtitle: String,
  isConfigured: Boolean,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 8.dp, horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = if (isConfigured) colors.primary else colors.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Icon(
      imageVector = Icons.Rounded.OpenInNew,
      contentDescription = null,
      tint = if (isConfigured) colors.primary else colors.onSurfaceVariant,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun AnimatedCoffeeCupIllustration(
  primaryColor: Color,
  secondaryColor: Color,
  surfaceColor: Color,
  onSurfaceColor: Color,
  animate: Boolean,
  modifier: Modifier = Modifier,
) {
  val phase =
    if (animate) {
      val transition = rememberInfiniteTransition(label = "coffee_steam")
      transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "steam_phase",
      ).value
    } else {
      0f
    }

  val glowAlpha =
    if (animate) {
      val transition = rememberInfiniteTransition(label = "coffee_glow")
      transition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.28f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
          ),
        label = "glow_alpha",
      ).value
    } else {
      0.18f
    }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Soft radial aura behind the cup
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(primaryColor.copy(alpha = glowAlpha), Color.Transparent),
          center = Offset(w * 0.5f, h * 0.58f),
          radius = w * 0.48f,
        ),
      radius = w * 0.48f,
      center = Offset(w * 0.5f, h * 0.58f),
    )

    // Animated steam wisps
    val steamXs = listOf(0.37f, 0.50f, 0.63f)
    steamXs.forEachIndexed { idx, xFrac ->
      val startX = w * xFrac
      val path = Path()
      val baseBottom = h * 0.36f
      val topY = h * 0.11f
      val offset = idx * 1.4f
      path.moveTo(startX, baseBottom)
      path.cubicTo(
        startX + sin(phase + offset) * (w * 0.045f),
        h * 0.27f,
        startX - sin(phase + offset + 1.2f) * (w * 0.045f),
        h * 0.20f,
        startX + sin(phase + offset + 2.2f) * (w * 0.03f),
        topY,
      )
      drawPath(
        path = path,
        color = primaryColor.copy(alpha = if (idx == 1) 0.72f else 0.48f),
        style = Stroke(width = w * 0.028f, cap = StrokeCap.Round),
      )
    }

    // Cup handle
    drawArc(
      color = primaryColor,
      startAngle = -75f,
      sweepAngle = 155f,
      useCenter = false,
      topLeft = Offset(w * 0.63f, h * 0.47f),
      size = Size(w * 0.21f, h * 0.24f),
      style = Stroke(width = w * 0.055f, cap = StrokeCap.Round),
    )

    // Cup body
    val cupPath =
      Path().apply {
        moveTo(w * 0.24f, h * 0.43f)
        lineTo(w * 0.76f, h * 0.43f)
        lineTo(w * 0.69f, h * 0.77f)
        quadraticTo(w * 0.67f, h * 0.82f, w * 0.61f, h * 0.82f)
        lineTo(w * 0.39f, h * 0.82f)
        quadraticTo(w * 0.33f, h * 0.82f, w * 0.31f, h * 0.77f)
        close()
      }
    drawPath(
      path = cupPath,
      brush =
        Brush.verticalGradient(
          colors = listOf(surfaceColor, primaryColor.copy(alpha = 0.22f)),
          startY = h * 0.43f,
          endY = h * 0.82f,
        ),
    )
    drawPath(
      path = cupPath,
      color = primaryColor,
      style = Stroke(width = w * 0.032f, cap = StrokeCap.Round),
    )

    // Coffee rim accent
    drawRoundRect(
      color = secondaryColor.copy(alpha = 0.85f),
      topLeft = Offset(w * 0.26f, h * 0.44f),
      size = Size(w * 0.48f, h * 0.06f),
      cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
    )

    // Small minimalist sound-wave / heart motif on the cup
    val waveHeights = listOf(0.04f, 0.08f, 0.11f, 0.08f, 0.04f)
    waveHeights.forEachIndexed { i, hFrac ->
      val x = w * (0.39f + i * 0.055f)
      val cy = h * 0.64f
      val half = h * hFrac * 0.5f
      drawLine(
        color = onSurfaceColor.copy(alpha = 0.8f),
        start = Offset(x, cy - half),
        end = Offset(x, cy + half),
        strokeWidth = w * 0.022f,
        cap = StrokeCap.Round,
      )
    }

    // Saucer base
    drawRoundRect(
      color = primaryColor,
      topLeft = Offset(w * 0.18f, h * 0.84f),
      size = Size(w * 0.64f, h * 0.05f),
      cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
    )
  }
}
