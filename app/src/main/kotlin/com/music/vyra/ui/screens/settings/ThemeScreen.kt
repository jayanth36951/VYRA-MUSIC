@file:OptIn(
  ExperimentalMaterial3ExpressiveApi::class,
  ExperimentalLayoutApi::class,
  ExperimentalMaterial3Api::class,
)

package vyra.music.nikk21.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.vyra.music.R
import vyra.music.nikk21.constants.AlbumArtThemeRecoloringKey
import vyra.music.nikk21.constants.DarkModeKey
import vyra.music.nikk21.constants.IsCyberpunkThemeKey
import vyra.music.nikk21.constants.IsIosThemeKey
import vyra.music.nikk21.constants.IsMonochromeThemeKey
import vyra.music.nikk21.constants.IsNothingThemeKey
import vyra.music.nikk21.constants.PureBlackKey
import vyra.music.nikk21.constants.SelectedThemeColorKey
import vyra.music.nikk21.constants.VyraAnimationLevelKey
import vyra.music.nikk21.constants.VyraAnimationSpeedKey
import vyra.music.nikk21.constants.VyraAnimationsEnabledKey
import vyra.music.nikk21.constants.VyraArtworkShapeKey
import vyra.music.nikk21.constants.VyraCardStyleKey
import vyra.music.nikk21.constants.VyraCornerRadiusKey
import vyra.music.nikk21.constants.VyraDynamicColorModeKey
import vyra.music.nikk21.constants.VyraFavoriteThemesKey
import vyra.music.nikk21.constants.VyraGradientIntensityKey
import vyra.music.nikk21.constants.VyraIconStyleKey
import vyra.music.nikk21.constants.VyraInterfaceModeKey
import vyra.music.nikk21.constants.VyraPlayerLayoutKey
import vyra.music.nikk21.constants.VyraRecentThemesKey
import vyra.music.nikk21.constants.VyraReducedMotionKey
import vyra.music.nikk21.constants.VyraSavedThemesJsonKey
import vyra.music.nikk21.constants.VyraShadowIntensityKey
import vyra.music.nikk21.constants.VyraThemePresetKey
import vyra.music.nikk21.ui.component.VyraThemedBackground
import vyra.music.nikk21.ui.component.VyraThemedCard
import vyra.music.nikk21.ui.theme.DefaultThemeColor
import vyra.music.nikk21.ui.theme.NothingFonts
import vyra.music.nikk21.ui.theme.NothingRed
import vyra.music.nikk21.ui.theme.VyraAnimationLevel
import vyra.music.nikk21.ui.theme.VyraArtworkShape
import vyra.music.nikk21.ui.theme.VyraCardStyle
import vyra.music.nikk21.ui.theme.VyraDesignSystem
import vyra.music.nikk21.ui.theme.VyraDynamicColorMode
import vyra.music.nikk21.ui.theme.VyraInterfaceMode
import vyra.music.nikk21.ui.theme.VyraOfficialAccents
import vyra.music.nikk21.ui.theme.VyraPlayerLayout
import vyra.music.nikk21.ui.theme.VyraThemeCategory
import vyra.music.nikk21.ui.theme.VyraThemeMode
import vyra.music.nikk21.ui.theme.VyraThemePreset
import vyra.music.nikk21.ui.theme.VyraThemePresets
import vyra.music.nikk21.ui.theme.VyraThemeRuntimeState
import vyra.music.nikk21.ui.theme.echomusicTheme
import vyra.music.nikk21.utils.rememberEnumPreference
import vyra.music.nikk21.utils.rememberPreference
import org.json.JSONArray
import org.json.JSONObject

private enum class ThemePreviewScreenTab(val label: String) {
  HOME("Home"),
  PLAYER("Player"),
  LIBRARY("Library"),
  SETTINGS("Settings"),
}

private data class SavedPersonalTheme(
  val id: String,
  val label: String,
  val presetId: String,
  val modeId: String,
  val accentArgb: Int,
  val cornerRadius: Float,
  val gradientIntensity: Float,
  val shadowIntensity: Float,
  val cardStyleId: String,
  val artworkShapeId: String,
  val playerLayoutId: String,
  val dynamicModeId: String,
  val iconStyle: String,
)

@Composable
fun ThemeScreen(navController: NavController, highlightKey: String? = null) {
  val context = LocalContext.current
  val systemInDark = isSystemInDarkTheme()
  val (persistedDarkMode, onDarkModeChange) = rememberEnumPreference(DarkModeKey, DarkMode.AUTO)
  val (_, onPureBlackChange) = rememberPreference(PureBlackKey, defaultValue = false)
  val (_, onMonochromeChange) = rememberPreference(IsMonochromeThemeKey, defaultValue = false)
  val (_, onNothingThemeChange) = rememberPreference(IsNothingThemeKey, defaultValue = false)
  val (_, onCyberpunkThemeChange) = rememberPreference(IsCyberpunkThemeKey, defaultValue = false)
  val (_, onIosThemeChange) = rememberPreference(IsIosThemeKey, defaultValue = false)

  val (persistedPresetId, onPersistedPresetIdChange) =
    rememberPreference(VyraThemePresetKey, VyraThemePresets.MidnightBlack.id)
  val (persistedModeId, onPersistedModeIdChange) =
    rememberPreference(VyraInterfaceModeKey, VyraInterfaceMode.CLASSIC.id)
  val (persistedThemeColorInt, onPersistedThemeColorChange) =
    rememberPreference(SelectedThemeColorKey, DefaultThemeColor.toArgb())
  val (persistedDynamicAlbum, onPersistedDynamicAlbumChange) =
    rememberPreference(AlbumArtThemeRecoloringKey, defaultValue = false)
  val (persistedCornerRadius, onPersistedCornerRadiusChange) =
    rememberPreference(VyraCornerRadiusKey, 20f)
  val (persistedGradientIntensity, onPersistedGradientIntensityChange) =
    rememberPreference(VyraGradientIntensityKey, 0.7f)
  val (persistedShadowIntensity, onPersistedShadowIntensityChange) =
    rememberPreference(VyraShadowIntensityKey, 0.6f)
  val (persistedCardStyleId, onPersistedCardStyleChange) =
    rememberPreference(VyraCardStyleKey, VyraCardStyle.AUTO.id)
  val (persistedArtworkShapeId, onPersistedArtworkShapeChange) =
    rememberPreference(VyraArtworkShapeKey, VyraArtworkShape.AUTO.id)
  val (persistedPlayerLayoutId, onPersistedPlayerLayoutChange) =
    rememberPreference(VyraPlayerLayoutKey, VyraPlayerLayout.AUTO.id)
  val (persistedDynamicModeId, onPersistedDynamicModeChange) =
    rememberPreference(VyraDynamicColorModeKey, VyraDynamicColorMode.FIXED.id)
  val (persistedIconStyle, onPersistedIconStyleChange) =
    rememberPreference(VyraIconStyleKey, "rounded")
  val (persistedAnimationsEnabled, onPersistedAnimationsEnabledChange) =
    rememberPreference(VyraAnimationsEnabledKey, true)
  val (persistedAnimationSpeed, onPersistedAnimationSpeedChange) =
    rememberPreference(VyraAnimationSpeedKey, 1f)
  val (persistedAnimationLevelId, onPersistedAnimationLevelChange) =
    rememberPreference(VyraAnimationLevelKey, VyraAnimationLevel.BALANCED.id)
  val (persistedReducedMotion, onPersistedReducedMotionChange) =
    rememberPreference(VyraReducedMotionKey, false)

  val (favoriteThemeIds, onFavoriteThemeIdsChange) =
    rememberPreference(VyraFavoriteThemesKey, emptySet())
  val (recentThemeIdsCsv, onRecentThemeIdsCsvChange) =
    rememberPreference(VyraRecentThemesKey, "")
  val (savedThemesJson, onSavedThemesJsonChange) =
    rememberPreference(VyraSavedThemesJsonKey, "")

  val persistedPreset = remember(persistedPresetId) { VyraThemePresets.findById(persistedPresetId) }

  // === STAGED PREVIEW DRAFT STATE (does not mutate DataStore until user clicks Apply Theme) ===
  var draftPreset by remember(persistedPresetId) { mutableStateOf(persistedPreset) }
  var draftDarkMode by remember(persistedDarkMode) { mutableStateOf(persistedDarkMode) }
  var draftMode by
    remember(persistedModeId) { mutableStateOf(VyraInterfaceMode.fromId(persistedModeId)) }
  var draftDynamicColorMode by
    remember(persistedDynamicModeId) {
      mutableStateOf(VyraDynamicColorMode.fromId(persistedDynamicModeId))
    }
  var draftAccentInt by
    remember(persistedThemeColorInt, persistedPresetId, persistedDynamicModeId) {
      mutableStateOf(
        if (VyraDynamicColorMode.fromId(persistedDynamicModeId) == VyraDynamicColorMode.CUSTOM) {
          persistedThemeColorInt
        } else {
          persistedPreset.accent.toArgb()
        },
      )
    }
  var draftCornerRadius by remember(persistedCornerRadius) { mutableFloatStateOf(persistedCornerRadius) }
  var draftGradientIntensity by
    remember(persistedGradientIntensity) { mutableFloatStateOf(persistedGradientIntensity) }
  var draftShadowIntensity by
    remember(persistedShadowIntensity) { mutableFloatStateOf(persistedShadowIntensity) }
  var draftCardStyle by
    remember(persistedCardStyleId) { mutableStateOf(VyraCardStyle.fromId(persistedCardStyleId)) }
  var draftArtworkShape by
    remember(persistedArtworkShapeId) { mutableStateOf(VyraArtworkShape.fromId(persistedArtworkShapeId)) }
  var draftPlayerLayout by
    remember(persistedPlayerLayoutId) { mutableStateOf(VyraPlayerLayout.fromId(persistedPlayerLayoutId)) }
  var draftIconStyle by remember(persistedIconStyle) { mutableStateOf(persistedIconStyle) }
  var draftAnimationsEnabled by
    remember(persistedAnimationsEnabled) { mutableStateOf(persistedAnimationsEnabled) }
  var draftAnimationSpeed by
    remember(persistedAnimationSpeed) { mutableFloatStateOf(persistedAnimationSpeed) }
  var draftAnimationLevel by
    remember(persistedAnimationLevelId) {
      mutableStateOf(VyraAnimationLevel.fromId(persistedAnimationLevelId))
    }
  var draftReducedMotion by
    remember(persistedReducedMotion) { mutableStateOf(persistedReducedMotion) }
  var showCustomColorPicker by remember { mutableStateOf(false) }
  var customHexInput by
    remember(draftAccentInt) {
      mutableStateOf(String.format("#%06X", 0xFFFFFF and draftAccentInt))
    }

  val baselineAccentInt =
    if (VyraDynamicColorMode.fromId(persistedDynamicModeId) == VyraDynamicColorMode.CUSTOM) {
      persistedThemeColorInt
    } else {
      persistedPreset.accent.toArgb()
    }
  val hasPendingChanges =
    draftPreset.id != persistedPresetId ||
      draftDarkMode != persistedDarkMode ||
      draftMode.id != persistedModeId ||
      draftAccentInt != baselineAccentInt ||
      kotlin.math.abs(draftCornerRadius - persistedCornerRadius) > 0.5f ||
      kotlin.math.abs(draftGradientIntensity - persistedGradientIntensity) > 0.02f ||
      kotlin.math.abs(draftShadowIntensity - persistedShadowIntensity) > 0.02f ||
      draftCardStyle.id != persistedCardStyleId ||
      draftArtworkShape.id != persistedArtworkShapeId ||
      draftPlayerLayout.id != persistedPlayerLayoutId ||
      draftDynamicColorMode.id != persistedDynamicModeId ||
      draftIconStyle != persistedIconStyle ||
      draftAnimationsEnabled != persistedAnimationsEnabled ||
      kotlin.math.abs(draftAnimationSpeed - persistedAnimationSpeed) > 0.02f ||
      draftAnimationLevel.id != persistedAnimationLevelId ||
      draftReducedMotion != persistedReducedMotion

  val activeThemeMode =
    remember(draftDarkMode, draftMode, draftDynamicColorMode) {
      when {
        draftDynamicColorMode == VyraDynamicColorMode.ALBUM_ART ||
          draftMode == VyraInterfaceMode.DYNAMIC -> VyraThemeMode.DYNAMIC
        draftMode == VyraInterfaceMode.AMOLED -> VyraThemeMode.AMOLED
        draftDarkMode == DarkMode.AUTO -> VyraThemeMode.SYSTEM
        draftDarkMode == DarkMode.ON -> VyraThemeMode.DARK
        else -> VyraThemeMode.LIGHT
      }
    }

  val previewDarkTheme =
    remember(draftDarkMode, draftMode, systemInDark) {
      when {
        draftMode == VyraInterfaceMode.AMOLED -> true
        draftDarkMode == DarkMode.AUTO -> systemInDark
        else -> draftDarkMode == DarkMode.ON
      }
    }

  val previewState =
    remember(
      draftPreset,
      draftMode,
      draftCornerRadius,
      draftGradientIntensity,
      draftShadowIntensity,
      draftCardStyle,
      draftArtworkShape,
      draftPlayerLayout,
      draftDynamicColorMode,
      draftAnimationsEnabled,
      draftAnimationSpeed,
      draftAnimationLevel,
      draftReducedMotion,
      draftIconStyle,
    ) {
      VyraThemeRuntimeState(
        preset = draftPreset,
        interfaceMode = draftMode,
        cornerRadiusDp = draftCornerRadius,
        gradientIntensity = draftGradientIntensity,
        shadowIntensity = draftShadowIntensity,
        cardStyleOverride = draftCardStyle,
        artworkShapeOverride = draftArtworkShape,
        playerLayoutOverride = draftPlayerLayout,
        dynamicColorMode = draftDynamicColorMode,
        animationsEnabled = draftAnimationsEnabled,
        animationSpeed = draftAnimationSpeed,
        animationLevel = draftAnimationLevel,
        reducedMotion = draftReducedMotion,
        iconStyle = draftIconStyle,
      )
    }

  var selectedCategory by remember { mutableStateOf(VyraThemeCategory.ALL) }
  var searchQuery by remember { mutableStateOf("") }
  var previewTab by remember { mutableStateOf(ThemePreviewScreenTab.HOME) }
  var showImportDialog by remember { mutableStateOf(false) }
  var showSaveNameDialog by remember { mutableStateOf(false) }
  var importJsonText by remember { mutableStateOf("") }
  var customThemeName by remember { mutableStateOf("") }

  val recentIds =
    remember(recentThemeIdsCsv) {
      recentThemeIdsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

  val savedThemes =
    remember(savedThemesJson) { parseSavedPersonalThemes(savedThemesJson) }

  val selectPresetForPreview: (VyraThemePreset) -> Unit = { preset ->
    draftPreset = preset
    draftDarkMode = if (preset.isDark) DarkMode.ON else DarkMode.OFF
    draftMode =
      if (preset.designSystem == VyraDesignSystem.IPHONE) VyraInterfaceMode.IOS
      else VyraInterfaceMode.CLASSIC
    draftCornerRadius = preset.defaultCornerRadius
    draftAccentInt = preset.accent.toArgb()
    draftCardStyle = VyraCardStyle.AUTO
    draftArtworkShape = VyraArtworkShape.AUTO
    draftPlayerLayout = VyraPlayerLayout.AUTO
    if (draftDynamicColorMode == VyraDynamicColorMode.CUSTOM) {
      draftDynamicColorMode = VyraDynamicColorMode.FIXED
    }
  }

  val selectThemeMode: (VyraThemeMode) -> Unit = { mode ->
    when (mode) {
      VyraThemeMode.DARK -> {
        draftDarkMode = DarkMode.ON
        if (draftMode == VyraInterfaceMode.AMOLED || draftMode == VyraInterfaceMode.DYNAMIC) {
          draftMode = VyraInterfaceMode.CLASSIC
        }
        if (draftDynamicColorMode == VyraDynamicColorMode.ALBUM_ART) {
          draftDynamicColorMode = VyraDynamicColorMode.FIXED
        }
      }
      VyraThemeMode.LIGHT -> {
        draftDarkMode = DarkMode.OFF
        if (draftMode == VyraInterfaceMode.AMOLED || draftMode == VyraInterfaceMode.DYNAMIC) {
          draftMode = VyraInterfaceMode.CLASSIC
        }
        if (draftDynamicColorMode == VyraDynamicColorMode.ALBUM_ART) {
          draftDynamicColorMode = VyraDynamicColorMode.FIXED
        }
      }
      VyraThemeMode.SYSTEM -> {
        draftDarkMode = DarkMode.AUTO
        if (draftMode == VyraInterfaceMode.AMOLED || draftMode == VyraInterfaceMode.DYNAMIC) {
          draftMode = VyraInterfaceMode.CLASSIC
        }
        if (draftDynamicColorMode == VyraDynamicColorMode.ALBUM_ART) {
          draftDynamicColorMode = VyraDynamicColorMode.FIXED
        }
      }
      VyraThemeMode.AMOLED -> {
        draftDarkMode = DarkMode.ON
        draftMode = VyraInterfaceMode.AMOLED
        if (draftDynamicColorMode == VyraDynamicColorMode.ALBUM_ART) {
          draftDynamicColorMode = VyraDynamicColorMode.FIXED
        }
      }
      VyraThemeMode.DYNAMIC -> {
        draftMode = VyraInterfaceMode.DYNAMIC
        draftDynamicColorMode = VyraDynamicColorMode.ALBUM_ART
      }
    }
  }

  val cancelPreview: () -> Unit = {
    draftPreset = persistedPreset
    draftDarkMode = persistedDarkMode
    draftMode = VyraInterfaceMode.fromId(persistedModeId)
    draftAccentInt = persistedThemeColorInt
    draftCornerRadius = persistedCornerRadius
    draftGradientIntensity = persistedGradientIntensity
    draftShadowIntensity = persistedShadowIntensity
    draftCardStyle = VyraCardStyle.fromId(persistedCardStyleId)
    draftArtworkShape = VyraArtworkShape.fromId(persistedArtworkShapeId)
    draftPlayerLayout = VyraPlayerLayout.fromId(persistedPlayerLayoutId)
    draftDynamicColorMode = VyraDynamicColorMode.fromId(persistedDynamicModeId)
    draftIconStyle = persistedIconStyle
    draftAnimationsEnabled = persistedAnimationsEnabled
    draftAnimationSpeed = persistedAnimationSpeed
    draftAnimationLevel = VyraAnimationLevel.fromId(persistedAnimationLevelId)
    draftReducedMotion = persistedReducedMotion
    Toast.makeText(context, "Preview discarded", Toast.LENGTH_SHORT).show()
  }

  val resetToPresetDefaults: () -> Unit = {
    draftDarkMode = if (draftPreset.isDark) DarkMode.ON else DarkMode.OFF
    draftMode = VyraInterfaceMode.CLASSIC
    draftAccentInt = draftPreset.accent.toArgb()
    draftCornerRadius = draftPreset.defaultCornerRadius
    draftGradientIntensity = 0.7f
    draftShadowIntensity = 0.6f
    draftCardStyle = VyraCardStyle.AUTO
    draftArtworkShape = VyraArtworkShape.AUTO
    draftPlayerLayout = VyraPlayerLayout.AUTO
    draftDynamicColorMode = VyraDynamicColorMode.FIXED
    draftIconStyle = "rounded"
    draftAnimationsEnabled = true
    draftAnimationSpeed = 1f
    draftAnimationLevel = VyraAnimationLevel.BALANCED
    draftReducedMotion = false
    Toast.makeText(context, "Reset to ${draftPreset.name} defaults", Toast.LENGTH_SHORT).show()
  }

  val applyDraftTheme: () -> Unit = {
    val effectiveSystem = previewState.designSystem
    onPersistedPresetIdChange(draftPreset.id)
    onPersistedModeIdChange(draftMode.id)
    onPersistedThemeColorChange(draftAccentInt)
    onPersistedCornerRadiusChange(draftCornerRadius)
    onPersistedGradientIntensityChange(draftGradientIntensity)
    onPersistedShadowIntensityChange(draftShadowIntensity)
    onPersistedCardStyleChange(draftCardStyle.id)
    onPersistedArtworkShapeChange(draftArtworkShape.id)
    onPersistedPlayerLayoutChange(draftPlayerLayout.id)
    onPersistedDynamicModeChange(draftDynamicColorMode.id)
    onPersistedDynamicAlbumChange(
      draftDynamicColorMode == VyraDynamicColorMode.ALBUM_ART ||
        draftMode == VyraInterfaceMode.DYNAMIC,
    )
    onPersistedIconStyleChange(draftIconStyle)
    onPersistedAnimationsEnabledChange(draftAnimationsEnabled)
    onPersistedAnimationSpeedChange(draftAnimationSpeed)
    onPersistedAnimationLevelChange(draftAnimationLevel.id)
    onPersistedReducedMotionChange(draftReducedMotion)

    onNothingThemeChange(effectiveSystem == VyraDesignSystem.NOTHING)
    onCyberpunkThemeChange(false)
    onMonochromeChange(false)
    onIosThemeChange(draftMode == VyraInterfaceMode.IOS || effectiveSystem == VyraDesignSystem.IPHONE)
    onPureBlackChange(draftMode == VyraInterfaceMode.AMOLED)
    onDarkModeChange(
      if (draftMode == VyraInterfaceMode.AMOLED) DarkMode.ON else draftDarkMode,
    )

    val updatedRecent = (listOf(draftPreset.id) + recentIds.filter { it != draftPreset.id }).take(10)
    onRecentThemeIdsCsvChange(updatedRecent.joinToString(","))

    Toast.makeText(context, "Applied ${draftPreset.name}", Toast.LENGTH_SHORT).show()
  }

  val filteredThemes =
    remember(selectedCategory, searchQuery, favoriteThemeIds, recentIds) {
      val base =
        when (selectedCategory) {
          VyraThemeCategory.ALL -> VyraThemePresets.all
          VyraThemeCategory.FEATURED -> VyraThemePresets.all.filter { it.isFeatured }
          VyraThemeCategory.FAVORITES -> VyraThemePresets.all.filter { it.id in favoriteThemeIds }
          VyraThemeCategory.RECENT ->
            recentIds.mapNotNull { id -> VyraThemePresets.all.find { it.id == id } }
          else -> VyraThemePresets.all.filter { it.category == selectedCategory }
        }
      val q = searchQuery.trim().lowercase()
      if (q.isEmpty()) base
      else {
        base.filter { preset ->
          preset.name.lowercase().contains(q) ||
            preset.tagline.lowercase().contains(q) ||
            preset.description.lowercase().contains(q) ||
            preset.designSystem.label.lowercase().contains(q)
        }
      }
    }

  Scaffold(
    containerColor = Color.Transparent,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "VYRA Customize Studio",
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text =
                if (hasPendingChanges) "Previewing: ${draftPreset.name} (unsaved)"
                else "Active: ${persistedPreset.name} · ${previewState.designSystem.label}",
              style = MaterialTheme.typography.labelSmall,
              color =
                if (hasPendingChanges) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = { navController.navigateUp() }) {
            Icon(painterResource(R.drawable.arrow_back), contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = resetToPresetDefaults) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Reset to Theme Defaults")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
      )
    },
    bottomBar = {
      if (hasPendingChanges) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
          shadowElevation = 8.dp,
          modifier =
            Modifier.fillMaxWidth()
              .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 12.dp,
              ),
          shape = RoundedCornerShape(22.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = cancelPreview,
              shape = CircleShape,
              modifier = Modifier.weight(1f),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Cancel")
            }
            Button(
              onClick = applyDraftTheme,
              shape = CircleShape,
              modifier = Modifier.weight(1.4f),
            ) {
              Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Apply Theme")
            }
          }
        }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = innerPadding.calculateTopPadding() + 8.dp,
          bottom =
            WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() +
              if (hasPendingChanges) 92.dp else 32.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      // 1. MULTI-SCREEN LIVE INTERACTIVE PREVIEW
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Live Multi-Screen Preview",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              items(ThemePreviewScreenTab.entries) { tab ->
                FilterChip(
                  selected = previewTab == tab,
                  onClick = { previewTab = tab },
                  label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                )
              }
            }
          }

          LiveMultiScreenPreviewCard(
            previewState = previewState,
            previewDarkTheme = previewDarkTheme,
            accentColorOverride =
              if (draftDynamicColorMode == VyraDynamicColorMode.CUSTOM) Color(draftAccentInt)
              else null,
            activeTab = previewTab,
            isApplied = !hasPendingChanges && draftPreset.id == persistedPresetId,
          )
        }
      }

      // 1b. THEME MODE SELECTOR (Dark / Light / System / AMOLED / Dynamic)
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Theme Mode",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = activeThemeMode.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(VyraThemeMode.entries) { mode ->
                val selected = activeThemeMode == mode
                val containerColor by
                  animateColorAsState(
                    targetValue =
                      if (selected) MaterialTheme.colorScheme.primaryContainer
                      else MaterialTheme.colorScheme.surfaceContainer,
                    animationSpec = tween(220),
                    label = "modeBg",
                  )
                val borderColor by
                  animateColorAsState(
                    targetValue =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                    animationSpec = tween(220),
                    label = "modeBorder",
                  )
                val modeIcon =
                  when (mode) {
                    VyraThemeMode.DARK -> Icons.Rounded.DarkMode
                    VyraThemeMode.LIGHT -> Icons.Rounded.LightMode
                    VyraThemeMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                    VyraThemeMode.AMOLED -> Icons.Rounded.Contrast
                    VyraThemeMode.DYNAMIC -> Icons.Rounded.AutoAwesome
                  }
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = containerColor,
                  border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
                  modifier =
                    Modifier.clip(RoundedCornerShape(16.dp))
                      .clickable { selectThemeMode(mode) },
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Icon(
                      imageVector = modeIcon,
                      contentDescription = null,
                      tint =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = mode.label,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 2. SEARCH + CATEGORY FILTER PILLS
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search 40+ VYRA design themes (Radio, iPhone, Terminal, Pink...)") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Clear")
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(VyraThemeCategory.entries) { category ->
              val selected = selectedCategory == category
              FilterChip(
                selected = selected,
                onClick = { selectedCategory = category },
                label = { Text(category.label) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                  ),
              )
            }
          }
        }
      }

      // 3. DISTINCT VISUAL STYLE THEME CARDS
      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "${selectedCategory.label} Themes (${filteredThemes.size})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "Tap to preview",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          if (filteredThemes.isEmpty()) {
            VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
              Text(
                text =
                  when (selectedCategory) {
                    VyraThemeCategory.FAVORITES -> "Tap the heart on any theme card to bookmark it here."
                    VyraThemeCategory.RECENT -> "Themes you apply will appear here for quick switching."
                    else -> "No themes matched \"$searchQuery\"."
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(18.dp),
              )
            }
          } else {
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
              maxItemsInEachRow = 2,
            ) {
              filteredThemes.forEach { preset ->
                val isPreviewing = draftPreset.id == preset.id
                val isActive = persistedPresetId == preset.id
                val isFav = preset.id in favoriteThemeIds
                ThemeStyleGalleryCard(
                  preset = preset,
                  isPreviewing = isPreviewing,
                  isActive = isActive,
                  isFavorite = isFav,
                  onToggleFavorite = {
                    val updated =
                      if (isFav) favoriteThemeIds - preset.id
                      else favoriteThemeIds + preset.id
                    onFavoriteThemeIdsChange(updated)
                  },
                  onClick = { selectPresetForPreview(preset) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // 4. INTERFACE MODES
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Interface Mode Override",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(VyraInterfaceMode.entries) { mode ->
              val selected = draftMode == mode
              Surface(
                shape = RoundedCornerShape(18.dp),
                color =
                  if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceContainer,
                border =
                  BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outlineVariant,
                  ),
                modifier =
                  Modifier.width(156.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { draftMode = mode },
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (selected) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.onSurface,
                  )
                  Spacer(Modifier.height(4.dp))
                  Text(
                    text = mode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // 5. DYNAMIC ALBUM ART COLOR ENGINE & CUSTOM ACCENT
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text(
                text = "Dynamic Album Art Color Engine",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              VyraDynamicColorMode.entries.forEach { mode ->
                FilterChip(
                  selected = draftDynamicColorMode == mode,
                  onClick = { draftDynamicColorMode = mode },
                  label = { Text(mode.label) },
                )
              }
            }

            if (draftDynamicColorMode == VyraDynamicColorMode.CUSTOM || draftDynamicColorMode == VyraDynamicColorMode.FIXED) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "VYRA Accent Palette",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FilterChip(
                  selected = showCustomColorPicker,
                  onClick = {
                    showCustomColorPicker = !showCustomColorPicker
                    if (showCustomColorPicker) {
                      draftDynamicColorMode = VyraDynamicColorMode.CUSTOM
                    }
                  },
                  label = { Text("Custom Color", style = MaterialTheme.typography.labelSmall) },
                  leadingIcon = {
                    Icon(
                      Icons.Rounded.Palette,
                      contentDescription = null,
                      modifier = Modifier.size(15.dp),
                    )
                  },
                )
              }

              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VyraOfficialAccents, key = { it.id }) { swatch ->
                  val colorArgb = swatch.color.toArgb()
                  val isSelected =
                    draftDynamicColorMode == VyraDynamicColorMode.CUSTOM &&
                      draftAccentInt == colorArgb
                  val checkTint =
                    if (swatch.color.luminance() > 0.45f) Color(0xFF0E0E10) else Color.White
                  Surface(
                    shape = RoundedCornerShape(16.dp),
                    color =
                      if (isSelected) swatch.color.copy(alpha = 0.16f)
                      else MaterialTheme.colorScheme.surfaceContainer,
                    border =
                      BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color =
                          if (isSelected) swatch.color
                          else MaterialTheme.colorScheme.outlineVariant,
                      ),
                    modifier =
                      Modifier.clip(RoundedCornerShape(16.dp))
                        .clickable {
                          draftDynamicColorMode = VyraDynamicColorMode.CUSTOM
                          draftAccentInt = colorArgb
                        },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                      Box(
                        modifier =
                          Modifier.size(22.dp)
                            .clip(CircleShape)
                            .background(swatch.color),
                        contentAlignment = Alignment.Center,
                      ) {
                        if (isSelected) {
                          Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = checkTint,
                            modifier = Modifier.size(14.dp),
                          )
                        }
                      }
                      Text(
                        text = swatch.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                  }
                }
              }

              AnimatedVisibility(visible = showCustomColorPicker) {
                val hsl =
                  remember(draftAccentInt) {
                    FloatArray(3).also { ColorUtils.colorToHSL(draftAccentInt, it) }
                  }
                var hue by remember(draftAccentInt) { mutableFloatStateOf(hsl[0]) }
                var sat by remember(draftAccentInt) { mutableFloatStateOf(hsl[1].coerceIn(0f, 1f)) }
                var light by
                  remember(draftAccentInt) { mutableFloatStateOf(hsl[2].coerceIn(0.15f, 0.85f)) }

                val applyHsl: (Float, Float, Float) -> Unit = { h, s, l ->
                  val argb = ColorUtils.HSLToColor(floatArrayOf(h, s, l))
                  draftDynamicColorMode = VyraDynamicColorMode.CUSTOM
                  draftAccentInt = argb
                  customHexInput = String.format("#%06X", 0xFFFFFF and argb)
                }

                Surface(
                  shape = RoundedCornerShape(18.dp),
                  color = MaterialTheme.colorScheme.surfaceContainer,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      Box(
                        modifier =
                          Modifier.size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(draftAccentInt))
                            .border(
                              1.dp,
                              MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                              RoundedCornerShape(14.dp),
                            ),
                      )
                      OutlinedTextField(
                        value = customHexInput,
                        onValueChange = { raw ->
                          customHexInput = raw.take(7)
                          val cleaned = raw.trim().removePrefix("#")
                          if (cleaned.length == 6 && cleaned.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                            val parsed = (0xFF000000.toInt() or cleaned.toInt(16))
                            draftDynamicColorMode = VyraDynamicColorMode.CUSTOM
                            draftAccentInt = parsed
                          }
                        },
                        label = { Text("Hex Color") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                      )
                    }

                    Column {
                      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Hue", style = MaterialTheme.typography.labelSmall)
                        Text("${hue.toInt()}°", style = MaterialTheme.typography.labelSmall)
                      }
                      Slider(
                        value = hue,
                        onValueChange = {
                          hue = it
                          applyHsl(it, sat, light)
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(thumbColor = Color(draftAccentInt), activeTrackColor = Color(draftAccentInt)),
                      )
                    }

                    Column {
                      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Saturation", style = MaterialTheme.typography.labelSmall)
                        Text("${(sat * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                      }
                      Slider(
                        value = sat,
                        onValueChange = {
                          sat = it
                          applyHsl(hue, it, light)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = Color(draftAccentInt), activeTrackColor = Color(draftAccentInt)),
                      )
                    }

                    Column {
                      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Lightness", style = MaterialTheme.typography.labelSmall)
                        Text("${(light * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                      }
                      Slider(
                        value = light,
                        onValueChange = {
                          light = it
                          applyHsl(hue, sat, it)
                        },
                        valueRange = 0.15f..0.85f,
                        colors = SliderDefaults.colors(thumbColor = Color(draftAccentInt), activeTrackColor = Color(draftAccentInt)),
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // 6. FULL LAYOUT & COMPONENT CUSTOMIZATION
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
              Text(
                text = "Surface, Player & Geometry Studio",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }

            // Player Layout Override
            Text("Player Layout", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(VyraPlayerLayout.entries) { layout ->
                FilterChip(
                  selected = draftPlayerLayout == layout,
                  onClick = { draftPlayerLayout = layout },
                  label = { Text(layout.label) },
                )
              }
            }

            // Card Style Override
            Text("Card Style", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(VyraCardStyle.entries) { style ->
                FilterChip(
                  selected = draftCardStyle == style,
                  onClick = { draftCardStyle = style },
                  label = { Text(style.label) },
                )
              }
            }

            // Artwork Shape Override
            Text("Album Artwork Frame", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(VyraArtworkShape.entries) { shape ->
                FilterChip(
                  selected = draftArtworkShape == shape,
                  onClick = { draftArtworkShape = shape },
                  label = { Text(shape.label) },
                )
              }
            }

            // Icon Family
            Text("Icon Style", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("rounded" to "Rounded", "sharp" to "Minimal Sharp", "outlined" to "Outlined").forEach { (id, label) ->
                FilterChip(
                  selected = draftIconStyle == id,
                  onClick = { draftIconStyle = id },
                  label = { Text(label) },
                )
              }
            }

            // Geometry Sliders
            Column {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Corner Radius", style = MaterialTheme.typography.bodyMedium)
                Text("${draftCornerRadius.toInt()} dp", style = MaterialTheme.typography.labelMedium)
              }
              Slider(
                value = draftCornerRadius,
                onValueChange = { draftCornerRadius = it },
                valueRange = 4f..32f,
              )
            }

            Column {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Gradient & Ambient Intensity", style = MaterialTheme.typography.bodyMedium)
                Text("${(draftGradientIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
              }
              Slider(
                value = draftGradientIntensity,
                onValueChange = { draftGradientIntensity = it },
                valueRange = 0f..1f,
              )
            }

            Column {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Shadow Depth", style = MaterialTheme.typography.bodyMedium)
                Text("${(draftShadowIntensity * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
              }
              Slider(
                value = draftShadowIntensity,
                onValueChange = { draftShadowIntensity = it },
                valueRange = 0f..1f,
              )
            }

            OutlinedButton(
              onClick = resetToPresetDefaults,
              shape = CircleShape,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(8.dp))
              Text("Reset to ${draftPreset.name} Defaults")
            }
          }
        }
      }

      // 7. ANIMATION CONTROLS
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Motion & Theme Personality · ${draftPreset.animationPersonality.label}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )

            Text(
              text = "Animation Level",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              items(VyraAnimationLevel.entries) { level ->
                FilterChip(
                  selected = draftAnimationLevel == level,
                  onClick = { draftAnimationLevel = level },
                  label = { Text(level.label) },
                )
              }
            }
            Text(
              text = draftAnimationLevel.description,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Enable Theme Motion", style = MaterialTheme.typography.bodyMedium)
              Switch(checked = draftAnimationsEnabled, onCheckedChange = { draftAnimationsEnabled = it })
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text("Reduced Motion", style = MaterialTheme.typography.bodyMedium)
              Switch(checked = draftReducedMotion, onCheckedChange = { draftReducedMotion = it })
            }

            Column {
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Animation Speed", style = MaterialTheme.typography.bodyMedium)
                Text("${String.format("%.1f", draftAnimationSpeed)}x", style = MaterialTheme.typography.labelMedium)
              }
              Slider(
                value = draftAnimationSpeed,
                onValueChange = { draftAnimationSpeed = it },
                valueRange = 0.5f..2.0f,
                enabled =
                  draftAnimationsEnabled &&
                    !draftReducedMotion &&
                    draftAnimationLevel != VyraAnimationLevel.OFF,
              )
            }
          }
        }
      }

      // 8. PERSONAL SAVED THEMES & IMPORT/EXPORT
      item {
        VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Personal Themes · Export & Import",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )

            if (savedThemes.isNotEmpty()) {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(savedThemes, key = { it.id }) { saved ->
                  Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, Color(saved.accentArgb).copy(alpha = 0.5f)),
                    modifier =
                      Modifier.clip(RoundedCornerShape(14.dp))
                        .clickable {
                          draftPreset = VyraThemePresets.findById(saved.presetId)
                          draftMode = VyraInterfaceMode.fromId(saved.modeId)
                          draftAccentInt = saved.accentArgb
                          draftCornerRadius = saved.cornerRadius
                          draftGradientIntensity = saved.gradientIntensity
                          draftShadowIntensity = saved.shadowIntensity
                          draftCardStyle = VyraCardStyle.fromId(saved.cardStyleId)
                          draftArtworkShape = VyraArtworkShape.fromId(saved.artworkShapeId)
                          draftPlayerLayout = VyraPlayerLayout.fromId(saved.playerLayoutId)
                          draftDynamicColorMode = VyraDynamicColorMode.fromId(saved.dynamicModeId)
                          draftIconStyle = saved.iconStyle
                          Toast.makeText(context, "Previewing \"${saved.label}\"", Toast.LENGTH_SHORT).show()
                        },
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(saved.accentArgb)))
                      Text(saved.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = {
                  customThemeName = "${draftPreset.name} Mix"
                  showSaveNameDialog = true
                },
                modifier = Modifier.weight(1f),
                shape = CircleShape,
              ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Theme")
              }
              OutlinedButton(
                onClick = {
                  val exportJson =
                    JSONObject()
                      .put("presetId", draftPreset.id)
                      .put("modeId", draftMode.id)
                      .put("accentArgb", draftAccentInt)
                      .put("cornerRadius", draftCornerRadius.toDouble())
                      .put("gradientIntensity", draftGradientIntensity.toDouble())
                      .put("shadowIntensity", draftShadowIntensity.toDouble())
                      .put("cardStyle", draftCardStyle.id)
                      .put("artworkShape", draftArtworkShape.id)
                      .put("playerLayout", draftPlayerLayout.id)
                      .put("dynamicMode", draftDynamicColorMode.id)
                      .put("iconStyle", draftIconStyle)
                      .put("animationLevel", draftAnimationLevel.id)
                      .put("darkMode", draftDarkMode.name)
                      .toString(2)
                  val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                  clipboard.setPrimaryClip(ClipData.newPlainText("VYRA Theme", exportJson))
                  Toast.makeText(context, "Theme JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                shape = CircleShape,
              ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Export")
              }
            }

            OutlinedButton(
              onClick = { showImportDialog = true },
              modifier = Modifier.fillMaxWidth(),
              shape = CircleShape,
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(6.dp))
              Text("Import Theme JSON")
            }
          }
        }
      }
    }
  }

  if (showSaveNameDialog) {
    AlertDialog(
      onDismissRequest = { showSaveNameDialog = false },
      title = { Text("Save Personal Theme") },
      text = {
        OutlinedTextField(
          value = customThemeName,
          onValueChange = { customThemeName = it },
          label = { Text("Theme name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            val newItem =
              SavedPersonalTheme(
                id = "${System.currentTimeMillis()}",
                label = customThemeName.ifBlank { draftPreset.name },
                presetId = draftPreset.id,
                modeId = draftMode.id,
                accentArgb = draftAccentInt,
                cornerRadius = draftCornerRadius,
                gradientIntensity = draftGradientIntensity,
                shadowIntensity = draftShadowIntensity,
                cardStyleId = draftCardStyle.id,
                artworkShapeId = draftArtworkShape.id,
                playerLayoutId = draftPlayerLayout.id,
                dynamicModeId = draftDynamicColorMode.id,
                iconStyle = draftIconStyle,
              )
            onSavedThemesJsonChange(serializePersonalThemes((listOf(newItem) + savedThemes).take(12)))
            showSaveNameDialog = false
            Toast.makeText(context, "Saved \"${newItem.label}\"", Toast.LENGTH_SHORT).show()
          },
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveNameDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showImportDialog) {
    AlertDialog(
      onDismissRequest = { showImportDialog = false },
      title = { Text("Import VYRA Theme JSON") },
      text = {
        OutlinedTextField(
          value = importJsonText,
          onValueChange = { importJsonText = it },
          label = { Text("Paste theme JSON") },
          minLines = 4,
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            runCatching {
              val obj = JSONObject(importJsonText)
              val preset = VyraThemePresets.findById(obj.optString("presetId", VyraThemePresets.MidnightBlack.id))
              draftPreset = preset
              draftMode = VyraInterfaceMode.fromId(obj.optString("modeId", VyraInterfaceMode.CLASSIC.id))
              if (obj.has("accentArgb")) draftAccentInt = obj.getInt("accentArgb")
              draftCornerRadius = obj.optDouble("cornerRadius", preset.defaultCornerRadius.toDouble()).toFloat()
              draftGradientIntensity = obj.optDouble("gradientIntensity", 0.7).toFloat()
              draftShadowIntensity = obj.optDouble("shadowIntensity", 0.6).toFloat()
              draftCardStyle = VyraCardStyle.fromId(obj.optString("cardStyle", VyraCardStyle.AUTO.id))
              draftArtworkShape = VyraArtworkShape.fromId(obj.optString("artworkShape", VyraArtworkShape.AUTO.id))
              draftPlayerLayout = VyraPlayerLayout.fromId(obj.optString("playerLayout", VyraPlayerLayout.AUTO.id))
              draftDynamicColorMode = VyraDynamicColorMode.fromId(obj.optString("dynamicMode", VyraDynamicColorMode.FIXED.id))
              draftIconStyle = obj.optString("iconStyle", "rounded")
              if (obj.has("animationLevel")) {
                draftAnimationLevel = VyraAnimationLevel.fromId(obj.optString("animationLevel", VyraAnimationLevel.BALANCED.id))
              }
              if (obj.has("darkMode")) {
                runCatching { DarkMode.valueOf(obj.getString("darkMode")) }
                  .getOrNull()
                  ?.let { draftDarkMode = it }
              }
            }.onSuccess {
              showImportDialog = false
              importJsonText = ""
              Toast.makeText(context, "Loaded theme into preview", Toast.LENGTH_SHORT).show()
            }.onFailure {
              Toast.makeText(context, "Invalid theme JSON", Toast.LENGTH_SHORT).show()
            }
          },
        ) {
          Text("Preview Import")
        }
      },
      dismissButton = {
        TextButton(onClick = { showImportDialog = false }) { Text("Cancel") }
      },
    )
  }
}

/**
 * Interactive 4-screen live preview isolated inside [echomusicTheme] with [previewState],
 * showing how the actual Home, Player, Library, and Settings screens transform before applying.
 */
@Composable
private fun LiveMultiScreenPreviewCard(
  previewState: VyraThemeRuntimeState,
  previewDarkTheme: Boolean,
  accentColorOverride: Color?,
  activeTab: ThemePreviewScreenTab,
  isApplied: Boolean,
) {
  echomusicTheme(
    darkTheme = previewDarkTheme,
    pureBlack = previewState.isAmoledMode,
    isNothingTheme = previewState.isNothingSystem,
    isIosTheme = previewState.isIosMode,
    overrideState = previewState,
    overrideAccent = accentColorOverride,
  ) {
    val colors = MaterialTheme.colorScheme
    val preset = previewState.preset
    Surface(
      shape = RoundedCornerShape(previewState.cornerRadiusDp.coerceIn(10f, 30f).dp),
      color = colors.background,
      border =
        BorderStroke(
          1.2.dp,
          if (previewState.isTerminal) colors.primary.copy(alpha = 0.6f)
          else colors.outline.copy(alpha = 0.35f),
        ),
      shadowElevation = 6.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      VyraThemedBackground(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Preview Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text =
                  if (previewState.isTerminal) "> ${preset.name.uppercase()}"
                  else preset.name,
                fontFamily =
                  when {
                    previewState.isTerminal -> FontFamily.Monospace
                    previewState.isDarkLuxury -> FontFamily.Serif
                    previewState.isNothingSystem -> NothingFonts.DotMatrix
                    else -> MaterialTheme.typography.titleMedium.fontFamily
                  },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
              )
              Text(
                text = "${previewState.designSystem.label} · ${previewState.effectivePlayerLayout.label}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
              )
            }
            Surface(
              shape = CircleShape,
              color = colors.primary.copy(alpha = 0.16f),
            ) {
              Text(
                text = if (isApplied) "ACTIVE" else "PREVIEW",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          // Miniature Screen Viewport
          VyraThemedCard(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
              when (activeTab) {
                ThemePreviewScreenTab.HOME -> {
                  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = if (previewState.isTerminal) "SYS.VYRA // HOME" else "Good Evening",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                      )
                      Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                      listOf("Liked", "Radio Mix", "Recent").forEach { chip ->
                        Surface(
                          shape =
                            if (previewState.isTerminal) RoundedCornerShape(6.dp) else CircleShape,
                          color = colors.primary.copy(alpha = 0.14f),
                          modifier = Modifier.weight(1f),
                        ) {
                          Text(
                            text = chip,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                          )
                        }
                      }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                      repeat(3) { i ->
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                          Box(
                            modifier =
                              Modifier.fillMaxWidth()
                                .height(64.dp)
                                .clip(
                                  if (previewState.effectiveArtworkShape == VyraArtworkShape.CIRCLE ||
                                    previewState.effectiveArtworkShape == VyraArtworkShape.VINYL
                                  ) CircleShape else RoundedCornerShape(10.dp),
                                )
                                .background(
                                  Brush.linearGradient(
                                    listOf(
                                      preset.gradientColors.getOrElse(i % preset.gradientColors.size) { colors.primary },
                                      colors.secondary.copy(alpha = 0.65f),
                                    ),
                                  ),
                                ),
                          )
                          Text(
                            text = listOf("Midnight Mix", "Acoustic Set", "Top Hits")[i],
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                          )
                        }
                      }
                    }
                  }
                }

                ThemePreviewScreenTab.PLAYER -> {
                  Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier.size(84.dp)
                          .clip(
                            when (previewState.effectiveArtworkShape) {
                              VyraArtworkShape.CIRCLE,
                              VyraArtworkShape.VINYL -> CircleShape
                              VyraArtworkShape.SHARP -> RoundedCornerShape(4.dp)
                              else -> RoundedCornerShape(16.dp)
                            },
                          )
                          .background(Brush.radialGradient(listOf(colors.primary, colors.secondary))),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (previewState.isRadioStudio) {
                        Text("102,4", color = colors.onPrimary, fontWeight = FontWeight.Bold)
                      } else {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                      }
                    }
                    Text(
                      text = if (previewState.isTerminal) "> NOW_STREAMING.FLAC" else "Velvet Horizon",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = colors.onSurface,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                      Surface(shape = CircleShape, color = colors.primary, modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                          Icon(Icons.Rounded.Pause, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(20.dp))
                        }
                      }
                      Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                  }
                }

                ThemePreviewScreenTab.LIBRARY -> {
                  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                      Text("Local Library", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = colors.primary)
                      Text("Spotify", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                    }
                    listOf("Recently Played · 68 tracks", "Favorites · 142 tracks", "Playlists · 18").forEach { row ->
                      Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                          Box(modifier = Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).background(colors.primary.copy(alpha = 0.2f)))
                          Text(row, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                        }
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                      }
                    }
                  }
                }

                ThemePreviewScreenTab.SETTINGS -> {
                  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      text = if (previewState.isTerminal) "[ APPEARANCE ]" else "APPEARANCE",
                      style = MaterialTheme.typography.labelSmall,
                      color = colors.primary,
                      fontWeight = FontWeight.Bold,
                    )
                    listOf("Dynamic Album Colors", "Equalizer & Audio FX", "Notifications").forEachIndexed { idx, s ->
                      Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                      ) {
                        Text(s, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
                        Box(
                          modifier =
                            Modifier.size(width = 28.dp, height = 16.dp)
                              .clip(CircleShape)
                              .background(if (idx == 0) colors.primary else colors.outline.copy(alpha = 0.4f)),
                        )
                      }
                      if (idx < 2) {
                        HorizontalDivider(color = colors.outline.copy(alpha = 0.18f))
                      }
                    }
                  }
                }
              }
            }
          }

          // Miniature Bottom Nav Bar Preview
          Surface(
            shape = if (previewState.isTerminal) RoundedCornerShape(8.dp) else CircleShape,
            color = colors.surfaceContainerHigh,
            border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 12.dp),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              listOf(Icons.Rounded.Home, Icons.Rounded.Search, Icons.Rounded.LibraryMusic, Icons.Rounded.Settings).forEachIndexed { idx, icon ->
                val active =
                  (activeTab == ThemePreviewScreenTab.HOME && idx == 0) ||
                    (activeTab == ThemePreviewScreenTab.LIBRARY && idx == 2) ||
                    (activeTab == ThemePreviewScreenTab.SETTINGS && idx == 3)
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = if (active) colors.primary else colors.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Distinct gallery card rendering a design-system-authentic micro illustration for each theme.
 */
@Composable
private fun ThemeStyleGalleryCard(
  preset: VyraThemePreset,
  isPreviewing: Boolean,
  isActive: Boolean,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = preset.surface,
    border =
      BorderStroke(
        width = if (isPreviewing) 2.2.dp else 1.dp,
        color =
          when {
            isPreviewing -> preset.accent
            preset.borderColor.alpha > 0f -> preset.borderColor
            else -> preset.onSurface.copy(alpha = 0.14f)
          },
      ),
    shadowElevation = if (isPreviewing) 6.dp else 1.dp,
    modifier = modifier.clip(RoundedCornerShape(20.dp)).clickable(onClick = onClick),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      // Unique miniature artwork signature per design system
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(82.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
              Brush.linearGradient(
                listOf(
                  preset.gradientColors.getOrElse(0) { preset.surfaceContainer },
                  preset.gradientColors.getOrElse(1) { preset.background },
                ),
              ),
            ),
      ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
          val w = size.width
          val h = size.height
          when (preset.designSystem) {
            VyraDesignSystem.RADIO_STUDIO -> {
              drawCircle(Color.White.copy(alpha = 0.85f), radius = h * 0.42f, center = Offset(w * 0.3f, h * 0.5f))
              drawArc(
                color = preset.accent,
                startAngle = 140f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(w * 0.3f - h * 0.46f, h * 0.5f - h * 0.46f),
                size = Size(h * 0.92f, h * 0.92f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
              )
              for (i in 0 until 5) {
                val bh = h * (0.25f + 0.14f * ((i * 2) % 3 + 1))
                val x = w * 0.62f + i * 7.dp.toPx()
                drawLine(preset.secondary, Offset(x, h / 2f - bh / 2f), Offset(x, h / 2f + bh / 2f), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
              }
            }
            VyraDesignSystem.IPHONE -> {
              drawRoundRect(
                color = preset.accent.copy(alpha = 0.25f),
                topLeft = Offset(4f, 4f),
                size = Size(h - 8f, h - 8f),
                cornerRadius = CornerRadius(10.dp.toPx()),
              )
              drawRoundRect(
                color = preset.onSurface.copy(alpha = 0.8f),
                topLeft = Offset(h + 6f, h * 0.26f),
                size = Size(w - h - 12f, 6.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
              )
              drawRoundRect(
                color = preset.accent,
                topLeft = Offset(h + 6f, h * 0.56f),
                size = Size((w - h - 12f) * 0.6f, 6.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
              )
            }
            VyraDesignSystem.NOTHING -> {
              drawCircle(preset.onSurface.copy(alpha = 0.25f), radius = h * 0.40f, center = Offset(w * 0.28f, h * 0.5f), style = Stroke(width = 2.dp.toPx()))
              drawCircle(NothingRed, radius = 4.dp.toPx(), center = Offset(w * 0.85f, h * 0.22f))
              for (i in 0 until 6) {
                drawCircle(preset.onSurface.copy(alpha = 0.7f), radius = 1.6.dp.toPx(), center = Offset(w * 0.55f + i * 7.dp.toPx(), h * 0.55f))
              }
            }
            VyraDesignSystem.TERMINAL -> {
              val c = preset.accent
              drawLine(c, Offset(0f, 0f), Offset(14.dp.toPx(), 0f), 2.dp.toPx())
              drawLine(c, Offset(0f, 0f), Offset(0f, 14.dp.toPx()), 2.dp.toPx())
              for (i in 0 until 8) {
                val bh = h * (0.2f + 0.16f * ((i * 3) % 4 + 1))
                val x = w * 0.22f + i * 9.dp.toPx()
                drawRect(c.copy(alpha = 0.85f), Offset(x, h - bh), Size(5.dp.toPx(), bh))
              }
            }
            VyraDesignSystem.PINK_AESTHETIC -> {
              drawCircle(Color.White.copy(alpha = 0.75f), radius = h * 0.36f, center = Offset(w * 0.28f, h * 0.5f))
              drawCircle(preset.accent, radius = h * 0.22f, center = Offset(w * 0.28f, h * 0.5f))
              drawRoundRect(
                color = Color.White.copy(alpha = 0.75f),
                topLeft = Offset(w * 0.55f, h * 0.34f),
                size = Size(w * 0.4f, 14.dp.toPx()),
                cornerRadius = CornerRadius(99.dp.toPx()),
              )
            }
            VyraDesignSystem.DARK_LUXURY -> {
              drawRoundRect(
                color = preset.accent.copy(alpha = 0.75f),
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx()),
              )
              drawCircle(preset.accent, radius = 8.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
            }
            VyraDesignSystem.GLASSMORPHISM -> {
              drawCircle(preset.accent.copy(alpha = 0.65f), radius = h * 0.38f, center = Offset(w * 0.35f, h * 0.45f))
              drawCircle(preset.secondary.copy(alpha = 0.55f), radius = h * 0.32f, center = Offset(w * 0.65f, h * 0.58f))
              drawRoundRect(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(w * 0.14f, h * 0.26f),
                size = Size(w * 0.72f, h * 0.48f),
                cornerRadius = CornerRadius(10.dp.toPx()),
              )
            }
            VyraDesignSystem.MINIMAL_CLASSIC -> {
              drawRoundRect(
                color = preset.accent,
                topLeft = Offset(w * 0.12f, h * 0.42f),
                size = Size(w * 0.76f, 8.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx()),
              )
            }
          }
        }

        // Favorite heart button
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(6.dp)
              .size(26.dp)
              .clip(CircleShape)
              .background(preset.surface.copy(alpha = 0.78f))
              .clickable(onClick = onToggleFavorite),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = "Favorite theme",
            tint = if (isFavorite) preset.accent else preset.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.size(14.dp),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = preset.name,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = preset.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = preset.tagline,
          style = MaterialTheme.typography.bodySmall,
          color = preset.onSurface.copy(alpha = 0.72f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = preset.designSystem.label,
          style = MaterialTheme.typography.labelSmall,
          color = preset.accent,
          fontWeight = FontWeight.SemiBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (isActive || isPreviewing) {
          Surface(
            shape = CircleShape,
            color = preset.accent.copy(alpha = 0.16f),
          ) {
            Text(
              text = if (isActive && !isPreviewing) "ACTIVE" else if (isPreviewing) "SELECTED" else "ACTIVE",
              style = MaterialTheme.typography.labelSmall,
              color = preset.accent,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }
      }
    }
  }
}

private fun parseSavedPersonalThemes(raw: String): List<SavedPersonalTheme> {
  if (raw.isBlank()) return emptyList()
  return runCatching {
    val arr = JSONArray(raw)
    buildList {
      for (i in 0 until arr.length()) {
        val o = arr.getJSONObject(i)
        add(
          SavedPersonalTheme(
            id = o.optString("id", i.toString()),
            label = o.optString("label", "Custom Theme"),
            presetId = o.optString("presetId", VyraThemePresets.MidnightBlack.id),
            modeId = o.optString("modeId", VyraInterfaceMode.CLASSIC.id),
            accentArgb = o.optInt("accentArgb", DefaultThemeColor.toArgb()),
            cornerRadius = o.optDouble("cornerRadius", 20.0).toFloat(),
            gradientIntensity = o.optDouble("gradientIntensity", 0.7).toFloat(),
            shadowIntensity = o.optDouble("shadowIntensity", 0.6).toFloat(),
            cardStyleId = o.optString("cardStyleId", VyraCardStyle.AUTO.id),
            artworkShapeId = o.optString("artworkShapeId", VyraArtworkShape.AUTO.id),
            playerLayoutId = o.optString("playerLayoutId", VyraPlayerLayout.AUTO.id),
            dynamicModeId = o.optString("dynamicModeId", VyraDynamicColorMode.FIXED.id),
            iconStyle = o.optString("iconStyle", "rounded"),
          ),
        )
      }
    }
  }.getOrDefault(emptyList())
}

private fun serializePersonalThemes(list: List<SavedPersonalTheme>): String {
  val arr = JSONArray()
  list.forEach { item ->
    arr.put(
      JSONObject()
        .put("id", item.id)
        .put("label", item.label)
        .put("presetId", item.presetId)
        .put("modeId", item.modeId)
        .put("accentArgb", item.accentArgb)
        .put("cornerRadius", item.cornerRadius.toDouble())
        .put("gradientIntensity", item.gradientIntensity.toDouble())
        .put("shadowIntensity", item.shadowIntensity.toDouble())
        .put("cardStyleId", item.cardStyleId)
        .put("artworkShapeId", item.artworkShapeId)
        .put("playerLayoutId", item.playerLayoutId)
        .put("dynamicModeId", item.dynamicModeId)
        .put("iconStyle", item.iconStyle),
    )
  }
  return arr.toString()
}
