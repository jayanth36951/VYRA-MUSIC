package vyra.music.nikk21.ui.screens.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.music.innertube.utils.parseCookieString
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import com.vyra.music.R
import vyra.music.nikk21.constants.AccountEmailKey
import vyra.music.nikk21.constants.AccountNameKey
import vyra.music.nikk21.constants.InnerTubeCookieKey
import vyra.music.nikk21.constants.SupportEnabledKey
import vyra.music.nikk21.echomusic.updater.getUpdateAvailableState
import vyra.music.nikk21.ui.component.IconButton
import vyra.music.nikk21.ui.component.Material3SettingsGroup
import vyra.music.nikk21.ui.component.Material3SettingsItem
import vyra.music.nikk21.ui.screens.Screens
import vyra.music.nikk21.ui.component.cyberpunkNeonBorder
import vyra.music.nikk21.ui.theme.CyberpunkTextStyles
import vyra.music.nikk21.ui.theme.NothingRed
import vyra.music.nikk21.ui.theme.NothingTextStyles
import vyra.music.nikk21.ui.theme.cyberpunk
import vyra.music.nikk21.ui.theme.isCyberpunkTheme
import vyra.music.nikk21.ui.theme.isNothingTheme
import vyra.music.nikk21.ui.theme.nothing
import vyra.music.nikk21.ui.utils.backToMain
import vyra.music.nikk21.utils.rememberPreference

private enum class SettingsCategory(val label: String) {
  ALL("All"),
  AUDIO("Audio & DSP"),
  ACCOUNT("Account"),
  PERSONALIZE("Personalize"),
  LIBRARY("Library"),
  SYSTEM("System"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  navController: NavController,
  scrollBehavior: TopAppBarScrollBehavior,
  highlightKey: String? = null,
) {
  val context = LocalContext.current
  val isUpdateAvailable =
    getUpdateAvailableState(context) &&
      vyra.music.nikk21.echomusic.updater.getAutoUpdateCheckSetting(context)
  val (supportEnabled, _) = rememberPreference(SupportEnabledKey, defaultValue = true)

  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategory by rememberSaveable { mutableStateOf(SettingsCategory.ALL) }
  val searchLower = searchQuery.lowercase()

  val accountText = stringResource(R.string.account)
  val appearanceText = stringResource(R.string.appearance)
  val playerText = stringResource(R.string.player_and_audio)
  val eqText = stringResource(R.string.echo_equalizer)
  val eqDesc = stringResource(R.string.echo_equalizer_desc)
  val musicFlowText = stringResource(R.string.music_flow)
  val musicFlowDesc = stringResource(R.string.music_flow_settings_description)
  val listenTogetherText = stringResource(R.string.listen_together)
  val contentText = stringResource(R.string.content)
  val aiLyricsText = stringResource(R.string.ai_lyrics_translation)
  val privacyText = stringResource(R.string.privacy)
  val storageText = stringResource(R.string.storage)
  val backupText = stringResource(R.string.backup_restore)
  val systemUpdateText = stringResource(R.string.system_update)
  val aboutText = stringResource(R.string.about)

  val accountDesc = stringResource(R.string.setting_desc_account)
  val appearanceDesc = stringResource(R.string.setting_desc_appearance)
  val playerDesc = stringResource(R.string.setting_desc_player)
  val listenTogetherDesc = stringResource(R.string.setting_desc_listen_together)
  val contentDesc = stringResource(R.string.setting_desc_content)
  val aiLyricsDesc = stringResource(R.string.setting_desc_ai)
  val privacyDesc = stringResource(R.string.setting_desc_privacy)
  val storageDesc = stringResource(R.string.setting_desc_storage)
  val backupDesc = stringResource(R.string.setting_desc_backup)
  val systemUpdateDesc = stringResource(R.string.setting_desc_update)
  val aboutDesc = stringResource(R.string.setting_desc_about)

  fun matches(vararg terms: String): Boolean =
    searchLower.isBlank() || terms.any { it.lowercase().contains(searchLower) }

  val (innerTubeCookie) = rememberPreference(InnerTubeCookieKey, "")
  val (accountName) = rememberPreference(AccountNameKey, "")
  val (accountEmail) = rememberPreference(AccountEmailKey, "")
  val isLoggedIn =
    remember(innerTubeCookie) {
      innerTubeCookie.isNotEmpty() && "SAPISID" in parseCookieString(innerTubeCookie)
    }

  val accountItems = buildList {
    if (matches(accountText, accountDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == accountText),
          icon = painterResource(R.drawable.account),
          title = { Text(if (isLoggedIn) accountName.ifEmpty { accountText } else accountText) },
          description = {
            Text(if (isLoggedIn) accountEmail.ifEmpty { accountDesc } else accountDesc)
          },
          onClick = { navController.navigate("settings/account") },
        ),
      )
    }
    if (matches("vyra connect", "sync", "desktop", "pair")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == "VYRA Connect"),
          icon = painterResource(R.drawable.ic_echo_connect),
          title = { Text("VYRA Connect") },
          description = { Text("Pair with Desktop, sync account, playlists & playback") },
          onClick = { navController.navigate("settings/echo_connect") },
        ),
      )
    }
  }

  // Listen Together has its own destination, so it only appears here when searching.
  val searchOnlyItems = buildList {
    if (matches(listenTogetherText, listenTogetherDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == listenTogetherText),
          icon = painterResource(R.drawable.group),
          title = { Text(listenTogetherText) },
          description = { Text(listenTogetherDesc) },
          onClick = { navController.navigate(Screens.ListenTogether.route) },
        ),
      )
    }
  }

  val audioItems = buildList {
    if (matches(playerText, playerDesc, "crossfade", "crossmix", "automix", "quality")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == playerText),
          icon = painterResource(R.drawable.play),
          title = { Text(playerText) },
          description = { Text(playerDesc) },
          onClick = { navController.navigate("settings/player") },
        ),
      )
    }
    if (matches(eqText, eqDesc, "equalizer", "eq", "autoeq")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == eqText),
          icon = painterResource(R.drawable.echoequlizer),
          title = { Text(eqText) },
          description = { Text(eqDesc) },
          onClick = { navController.navigate("settings/equalizer") },
        ),
      )
    }
    if (matches("audio lab", "signal path", "reverb", "8d", "spatial", "dsp")) {
      add(
        Material3SettingsItem(
          icon = painterResource(R.drawable.ic_audio_lab),
          title = { Text("Audio Lab & Signal Path") },
          description = { Text("Progenitor studio reverb, Spatial 8D orbit & live DSP chain") },
          onClick = { navController.navigate("settings/audio_lab") },
        ),
      )
    }
    if (matches(musicFlowText, musicFlowDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == musicFlowText),
          icon = painterResource(R.drawable.swipe_vertical),
          title = { Text(musicFlowText) },
          description = { Text(musicFlowDesc) },
          onClick = { navController.navigate("settings/music_flow") },
        ),
      )
    }
  }

  val personalizeItems = buildList {
    if (matches("vyra theme studio", "theme", "pastel", "ios", "dynamic", "colors")) {
      add(
        Material3SettingsItem(
          icon = painterResource(R.drawable.palette),
          title = { Text("VYRA Theme Studio") },
          description = { Text("28+ aesthetic themes, VYRA iOS mode & dynamic colors") },
          onClick = { navController.navigate("settings/appearance/theme") },
        ),
      )
    }
    if (matches(appearanceText, appearanceDesc, "theme", "liquid glass", "font")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == appearanceText),
          icon = painterResource(R.drawable.palette),
          title = { Text(appearanceText) },
          description = { Text(appearanceDesc) },
          onClick = { navController.navigate("settings/appearance") },
        ),
      )
    }
    if (matches(aiLyricsText, aiLyricsDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == aiLyricsText),
          customIcon = {
            Text(
              text = "Ai",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color =
                if (highlightKey == aiLyricsText) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          },
          title = { Text(aiLyricsText) },
          description = { Text(aiLyricsDesc) },
          onClick = { navController.navigate("settings/ai") },
        ),
      )
    }
  }

  val libraryItems = buildList {
    if (matches("listening summary", "history", "stats")) {
      add(
        Material3SettingsItem(
          icon = painterResource(R.drawable.history),
          title = { Text(stringResource(R.string.listening_summary)) },
          description = { Text(stringResource(R.string.listening_summary_desc)) },
          onClick = { navController.navigate("settings/listening_summary") },
        ),
      )
    }
    if (matches(contentText, contentDesc, "language", "country", "lyrics")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == contentText),
          icon = painterResource(R.drawable.language),
          title = { Text(contentText) },
          description = { Text(contentDesc) },
          onClick = { navController.navigate("settings/content") },
        ),
      )
    }
    if (matches(storageText, storageDesc, "cache", "downloads")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == storageText),
          icon = painterResource(R.drawable.storage),
          title = { Text(storageText) },
          description = { Text(storageDesc) },
          onClick = { navController.navigate("settings/storage") },
        ),
      )
    }
    if (matches(backupText, backupDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == backupText),
          icon = painterResource(R.drawable.restore),
          title = { Text(backupText) },
          description = { Text(backupDesc) },
          onClick = { navController.navigate("settings/backup_restore") },
        ),
      )
    }
    if (matches(privacyText, privacyDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == privacyText),
          icon = painterResource(R.drawable.security),
          title = { Text(privacyText) },
          description = { Text(privacyDesc) },
          onClick = { navController.navigate("settings/privacy") },
        ),
      )
    }
  }

  val systemItems = buildList {
    if (matches(systemUpdateText, systemUpdateDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == systemUpdateText),
          icon =
            painterResource(
              if (isUpdateAvailable) R.drawable.ic_launcher_nobg else R.drawable.update,
            ),
          title = { Text(systemUpdateText) },
          description =
            if (isUpdateAvailable) {
              {
                Text(
                  text = stringResource(R.string.update_available),
                  color = MaterialTheme.colorScheme.error,
                )
              }
            } else {
              { Text(systemUpdateDesc) }
            },
          onClick = { navController.navigate("settings/update") },
        ),
      )
    }
    if (matches("troubleshoot", "fix", "stuck", "not playing", "loading", "spotify")) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == "Troubleshoot"),
          icon = painterResource(R.drawable.ic_troubleshoot),
          title = { Text("Troubleshoot") },
          description = { Text("Fix music stuck loading or not playing") },
          onClick = { navController.navigate("settings/troubleshoot") },
        ),
      )
    }
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && matches("supported links", "app linking")
    ) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == "supported links"),
          icon = painterResource(R.drawable.link),
          title = { Text("Supported Links") },
          description = { Text("App linking settings") },
          onClick = {
            try {
              val intent =
                Intent(
                  Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                  Uri.parse("package:${context.packageName}"),
                )
              intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              context.startActivity(intent)
            } catch (e: Exception) {
              when (e) {
                is ActivityNotFoundException,
                is SecurityException -> {
                  Toast.makeText(context, "Cannot open settings", Toast.LENGTH_SHORT).show()
                }
                else -> {
                  Toast.makeText(context, "An error occurred", Toast.LENGTH_SHORT).show()
                }
              }
            }
          },
        ),
      )
    }
    if (matches("notifications", "lock screen", "playback notification")) {
      add(
        Material3SettingsItem(
          icon = painterResource(R.drawable.info),
          title = { Text("Notifications") },
          description = { Text("Playback notifications and lock-screen controls") },
          onClick = {
            runCatching {
              val intent =
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                  putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
              context.startActivity(intent)
            }.onFailure {
              Toast.makeText(context, "Cannot open notification settings", Toast.LENGTH_SHORT).show()
            }
          },
        ),
      )
    }
    if (
      (supportEnabled || searchQuery.isNotBlank()) &&
        matches("buy me a coffee", "support", "developer", "upi", "donate", "coffee", "paypal")
    ) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == "Buy Me a Coffee"),
          customIcon = {
            Icon(
              imageVector = Icons.Rounded.Coffee,
              contentDescription = null,
              tint =
                if (highlightKey == "Buy Me a Coffee") MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(24.dp),
            )
          },
          title = { Text("Buy Me a Coffee ☕") },
          description = { Text("Support the developer and help VYRA Music grow.") },
          onClick = { navController.navigate("settings/support") },
        ),
      )
    }
    if (matches(aboutText, aboutDesc)) {
      add(
        Material3SettingsItem(
          isHighlighted = (highlightKey == aboutText),
          icon = painterResource(R.drawable.info),
          title = { Text(aboutText) },
          description = { Text(aboutDesc) },
          onClick = { navController.navigate("settings/about") },
        ),
      )
    }
  }

  val allTopLevelItems =
    accountItems + searchOnlyItems + audioItems + personalizeItems + libraryItems + systemItems

  val scrollState = rememberScrollState()
  val isNothing = MaterialTheme.isNothingTheme
  val tokens = MaterialTheme.nothing
  val isCyberpunk = MaterialTheme.isCyberpunkTheme
  val cyber = MaterialTheme.cyberpunk
  Column(
    Modifier.windowInsetsPadding(
        LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal),
      )
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp),
  ) {
    Spacer(
      Modifier.windowInsetsPadding(
        LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top),
      ),
    )
    if (isCyberpunk) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 16.dp),
      ) {
        Box(modifier = Modifier.size(width = 4.dp, height = 22.dp).background(cyber.accentCyan))
        Text(
          text = "// ${stringResource(R.string.settings).uppercase()}",
          style = CyberpunkTextStyles.displayHeader,
          color = cyber.textPrimary,
        )
      }
    } else if (isNothing) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 16.dp),
      ) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(NothingRed))
        Text(
          text = stringResource(R.string.settings).uppercase(),
          style = NothingTextStyles.displayHeader,
          color = tokens.textPrimary,
        )
      }
    } else {
      Text(
        text = stringResource(R.string.settings),
        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(start = 8.dp, top = 24.dp, bottom = 16.dp),
      )
    }

    if (searchQuery.isEmpty()) {
      val vyraState = vyra.music.nikk21.ui.theme.LocalVyraThemeState.current
      vyra.music.nikk21.ui.component.VyraThemedCard(
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 16.dp),
        highlighted = true,
        onClick = { navController.navigate("settings/appearance/theme") },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(
                  if (isNothing) tokens.textPrimary.copy(alpha = 0.12f)
                  else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                ),
          ) {
            Icon(
              painter = painterResource(R.drawable.palette),
              contentDescription = null,
              tint = if (isNothing) tokens.textPrimary else MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "VYRA THEME STUDIO",
              style = MaterialTheme.typography.labelMedium,
              color = if (isNothing) tokens.textSecondary else MaterialTheme.colorScheme.primary,
            )
            Text(
              text = vyraState.preset.name,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.SemiBold,
              color = if (isNothing) tokens.textPrimary else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${vyraState.designSystem.label} · Tap to customize design systems",
              style = MaterialTheme.typography.bodySmall,
              color =
                if (isNothing) tokens.textSecondary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(
            painter = painterResource(R.drawable.arrow_forward),
            contentDescription = null,
            tint = if (isNothing) tokens.textPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }

    TextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = {
        Text(
          text =
            if (isNothing || isCyberpunk) stringResource(R.string.search).uppercase()
            else stringResource(R.string.search),
          style =
            when {
              isCyberpunk -> CyberpunkTextStyles.monoTimer
              isNothing -> NothingTextStyles.monoTimer
              else -> MaterialTheme.typography.bodyLarge
            },
          color =
            when {
              isCyberpunk -> cyber.textSecondary
              isNothing -> tokens.textSecondary
              else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Rounded.Search,
          contentDescription = stringResource(R.string.search),
        )
      },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Clear")
          }
        }
      },
      shape =
        when {
          isCyberpunk -> cyber.cardShape
          isNothing -> CircleShape
          else -> RoundedCornerShape(28.dp)
        },
      colors =
        TextFieldDefaults.colors(
          focusedContainerColor =
            when {
              isCyberpunk -> cyber.surface2
              isNothing -> tokens.surface2
              else -> TextFieldDefaults.colors().focusedContainerColor
            },
          unfocusedContainerColor =
            when {
              isCyberpunk -> cyber.surface1
              isNothing -> tokens.surface1
              else -> TextFieldDefaults.colors().unfocusedContainerColor
            },
          focusedIndicatorColor = Color.Transparent,
          unfocusedIndicatorColor = Color.Transparent,
          disabledIndicatorColor = Color.Transparent,
        ),
      modifier =
        Modifier.fillMaxWidth()
          .padding(start = 4.dp, end = 4.dp, bottom = 12.dp)
          .then(
            when {
              isCyberpunk -> Modifier.cyberpunkNeonBorder(cyber.cardShape, highlighted = true)
              isNothing -> Modifier.border(1.dp, tokens.border, CircleShape)
              else -> Modifier
            }
          ),
    )

    if (searchQuery.isEmpty()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SettingsCategory.entries.forEach { category ->
          val isSelected = selectedCategory == category
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = category },
            shape =
              when {
                isCyberpunk -> cyber.pillShape
                isNothing -> CircleShape
                else -> FilterChipDefaults.shape
              },
            border =
              when {
                isCyberpunk ->
                  BorderStroke(1.dp, if (isSelected) cyber.accentCyan else cyber.border)
                isNothing ->
                  BorderStroke(1.dp, if (isSelected) tokens.textPrimary else tokens.border)
                else -> FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected)
              },
            colors =
              when {
                isCyberpunk ->
                  FilterChipDefaults.filterChipColors(
                    containerColor = cyber.surface1,
                    labelColor = cyber.textSecondary,
                    selectedContainerColor = cyber.accentCyan.copy(alpha = 0.2f),
                    selectedLabelColor = cyber.accentCyan,
                  )
                isNothing ->
                  FilterChipDefaults.filterChipColors(
                    containerColor = tokens.surface1,
                    labelColor = tokens.textSecondary,
                    selectedContainerColor = tokens.textPrimary,
                    selectedLabelColor = tokens.canvas,
                  )
                else -> FilterChipDefaults.filterChipColors()
              },
            label = {
              Text(
                text =
                  if (isNothing || isCyberpunk) category.label.uppercase() else category.label,
                style =
                  when {
                    isCyberpunk -> CyberpunkTextStyles.monoBadge.copy(fontSize = 11.sp)
                    isNothing -> NothingTextStyles.monoBadge.copy(fontSize = 11.sp)
                    else -> MaterialTheme.typography.labelLarge
                  },
              )
            },
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }

    if (searchQuery.isNotEmpty()) {
      val matchedSubSettings =
        getAllSearchableSettings()
          .filter {
            it.title.lowercase().contains(searchLower) ||
              (it.description?.lowercase()?.contains(searchLower) == true)
          }
          .map { setting ->
            Material3SettingsItem(
              icon = painterResource(R.drawable.search),
              title = { Text(setting.title) },
              description = {
                if (setting.description != null) {
                  Text("${setting.category} • ${setting.description}")
                } else {
                  Text(setting.category)
                }
              },
              onClick = {
                val encodedTitle = Uri.encode(setting.title)
                val finalRoute =
                  if (setting.route.contains("?")) "${setting.route}&highlightKey=$encodedTitle"
                  else "${setting.route}?highlightKey=$encodedTitle"
                navController.navigate(finalRoute)
              },
            )
          }
      val searchResults = allTopLevelItems + matchedSubSettings
      if (searchResults.isEmpty()) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(
          text = "No settings found for \"$searchQuery\"",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
      } else {
        Spacer(modifier = Modifier.height(8.dp))
        Material3SettingsGroup(
          title = "Search Results (${searchResults.size})",
          scrollState = scrollState,
          items = searchResults,
        )
      }
    } else {
      if (
        (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.ACCOUNT) &&
          accountItems.isNotEmpty()
      ) {
        Material3SettingsGroup(
          scrollState = scrollState,
          items = accountItems,
        )
        Spacer(modifier = Modifier.height(16.dp))
      }

      if (
        (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.AUDIO) &&
          audioItems.isNotEmpty()
      ) {
        Material3SettingsGroup(
          title = "Audio & Playback",
          scrollState = scrollState,
          items = audioItems,
        )
        Spacer(modifier = Modifier.height(16.dp))
      }

      if (
        (selectedCategory == SettingsCategory.ALL ||
          selectedCategory == SettingsCategory.PERSONALIZE) && personalizeItems.isNotEmpty()
      ) {
        Material3SettingsGroup(
          title = "Personalization & AI",
          scrollState = scrollState,
          items = personalizeItems,
        )
        Spacer(modifier = Modifier.height(16.dp))
      }

      if (
        (selectedCategory == SettingsCategory.ALL ||
          selectedCategory == SettingsCategory.LIBRARY) && libraryItems.isNotEmpty()
      ) {
        Material3SettingsGroup(
          title = "Library & Data",
          scrollState = scrollState,
          items = libraryItems,
        )
        Spacer(modifier = Modifier.height(16.dp))
      }

      if (
        (selectedCategory == SettingsCategory.ALL || selectedCategory == SettingsCategory.SYSTEM) &&
          systemItems.isNotEmpty()
      ) {
        Material3SettingsGroup(
          title = "System & About",
          scrollState = scrollState,
          items = systemItems,
        )
      }
    }

    Spacer(modifier = Modifier.height(50.dp))
    Spacer(
      Modifier.windowInsetsPadding(
        LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Bottom),
      ),
    )
  }

  TopAppBar(
    title = {
      androidx.compose.animation.AnimatedVisibility(
        visible = scrollState.value > 100,
        enter = androidx.compose.animation.fadeIn(),
        exit = androidx.compose.animation.fadeOut(),
      ) {
        Text(
          text =
            if (isNothing) stringResource(R.string.settings).uppercase()
            else stringResource(R.string.settings),
          style =
            if (isNothing) NothingTextStyles.screenTitle else MaterialTheme.typography.titleLarge,
        )
      }
    },
    navigationIcon = {
      IconButton(
        onClick = { navController.navigateUp() },
        onLongClick = navController::backToMain,
      ) {
        Icon(painterResource(R.drawable.arrow_back), contentDescription = null)
      }
    },
    colors =
      if (isNothing) {
        TopAppBarDefaults.topAppBarColors(
          containerColor = tokens.canvas,
          scrolledContainerColor = tokens.canvas,
        )
      } else {
        TopAppBarDefaults.topAppBarColors()
      },
    scrollBehavior = scrollBehavior,
  )
}
