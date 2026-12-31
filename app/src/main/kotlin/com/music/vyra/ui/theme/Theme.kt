package vyra.music.nikk21.ui.theme

import android.graphics.Bitmap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import vyra.music.nikk21.constants.AppFont
import vyra.music.nikk21.constants.SelectedFontKey
import vyra.music.nikk21.constants.VyraAnimationSpeedKey
import vyra.music.nikk21.constants.VyraAnimationsEnabledKey
import vyra.music.nikk21.constants.VyraArtworkShapeKey
import vyra.music.nikk21.constants.VyraCardStyleKey
import vyra.music.nikk21.constants.VyraCornerRadiusKey
import vyra.music.nikk21.constants.VyraDynamicColorModeKey
import vyra.music.nikk21.constants.VyraGradientIntensityKey
import vyra.music.nikk21.constants.VyraIconStyleKey
import vyra.music.nikk21.constants.VyraInterfaceModeKey
import vyra.music.nikk21.constants.VyraPlayerLayoutKey
import vyra.music.nikk21.constants.VyraReducedMotionKey
import vyra.music.nikk21.constants.VyraShadowIntensityKey
import vyra.music.nikk21.constants.VyraThemePresetKey
import vyra.music.nikk21.utils.rememberPreference

val DefaultThemeColor = Color(0xFFE52038)

@Composable
fun echomusicTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  pureBlack: Boolean = false,
  isMonochrome: Boolean = false,
  isNothingTheme: Boolean = false,
  isCyberpunkTheme: Boolean = false,
  isIosTheme: Boolean = false,
  themeColor: Color = DefaultThemeColor,
  overrideState: VyraThemeRuntimeState? = null,
  overrideAccent: Color? = null,
  content: @Composable () -> Unit,
) {
  val selectedFontValue by rememberPreference(SelectedFontKey, AppFont.SYSTEM.value)
  val customFontPathValue by rememberPreference(vyra.music.nikk21.constants.CustomFontPathKey, "")
  val vyraPresetId by rememberPreference(VyraThemePresetKey, VyraThemePresets.MidnightBlack.id)
  val vyraModeId by rememberPreference(VyraInterfaceModeKey, VyraInterfaceMode.CLASSIC.id)
  val vyraCornerRadius by rememberPreference(VyraCornerRadiusKey, 20f)
  val vyraGradientIntensity by rememberPreference(VyraGradientIntensityKey, 0.7f)
  val vyraShadowIntensity by rememberPreference(VyraShadowIntensityKey, 0.6f)
  val vyraCardStyleId by rememberPreference(VyraCardStyleKey, VyraCardStyle.AUTO.id)
  val vyraArtworkShapeId by rememberPreference(VyraArtworkShapeKey, VyraArtworkShape.AUTO.id)
  val vyraPlayerLayoutId by rememberPreference(VyraPlayerLayoutKey, VyraPlayerLayout.AUTO.id)
  val vyraDynamicModeId by rememberPreference(VyraDynamicColorModeKey, VyraDynamicColorMode.FIXED.id)
  val vyraIconStyle by rememberPreference(VyraIconStyleKey, "rounded")
  val vyraAnimationsEnabled by rememberPreference(VyraAnimationsEnabledKey, true)
  val vyraAnimationSpeed by rememberPreference(VyraAnimationSpeedKey, 1f)
  val vyraReducedMotion by rememberPreference(VyraReducedMotionKey, false)

  val persistedState =
    remember(
      vyraPresetId,
      vyraModeId,
      vyraCornerRadius,
      vyraGradientIntensity,
      vyraShadowIntensity,
      vyraCardStyleId,
      vyraArtworkShapeId,
      vyraPlayerLayoutId,
      vyraDynamicModeId,
      vyraIconStyle,
      vyraAnimationsEnabled,
      vyraAnimationSpeed,
      vyraReducedMotion,
      isIosTheme,
      isNothingTheme,
    ) {
      val resolvedPreset = VyraThemePresets.findById(vyraPresetId)
      val resolvedMode = VyraInterfaceMode.fromId(vyraModeId)
      VyraThemeRuntimeState(
        preset = resolvedPreset,
        interfaceMode = resolvedMode,
        cornerRadiusDp = vyraCornerRadius,
        gradientIntensity = vyraGradientIntensity,
        shadowIntensity = vyraShadowIntensity,
        cardStyleOverride = VyraCardStyle.fromId(vyraCardStyleId),
        artworkShapeOverride = VyraArtworkShape.fromId(vyraArtworkShapeId),
        playerLayoutOverride = VyraPlayerLayout.fromId(vyraPlayerLayoutId),
        dynamicColorMode = VyraDynamicColorMode.fromId(vyraDynamicModeId),
        animationsEnabled = vyraAnimationsEnabled,
        animationSpeed = vyraAnimationSpeed,
        reducedMotion = vyraReducedMotion,
        iconStyle = vyraIconStyle,
      )
    }

  val vyraRuntimeState = overrideState ?: persistedState
  val vyraPreset = vyraRuntimeState.preset
  val effectiveIos = vyraRuntimeState.isIosMode
  val effectiveNothing = isNothingTheme || vyraRuntimeState.isNothingSystem
  val effectiveAmoled = pureBlack || vyraRuntimeState.isAmoledMode
  val effectiveDark =
    if (effectiveAmoled) true
    else if (isCyberpunkTheme) darkTheme
    else vyraPreset.isDark

  val brandFont =
    remember(selectedFontValue, customFontPathValue) {
      when (AppFont.fromValue(selectedFontValue)) {
        AppFont.SYSTEM -> FontFamily.Default
        AppFont.GOOGLE_SANS -> GoogleSansFontFamily
        AppFont.SANS_FLEX -> SansFlexFontFamily
        AppFont.OUTFIT -> OutfitFontFamily
        AppFont.PLUS_JAKARTA_SANS -> PlusJakartaSansFontFamily
        AppFont.CUSTOM -> {
          try {
            if (customFontPathValue.isNotEmpty() && java.io.File(customFontPathValue).exists()) {
              val typeface = android.graphics.Typeface.createFromFile(customFontPathValue)
              FontFamily(androidx.compose.ui.text.font.Typeface(typeface))
            } else {
              FontFamily.Default
            }
          } catch (e: Exception) {
            FontFamily.Default
          }
        }
      }
    }

  val resolvedAccent =
    remember(overrideAccent, themeColor, vyraRuntimeState.dynamicColorMode) {
      when {
        overrideAccent != null -> overrideAccent
        vyraRuntimeState.dynamicColorMode == VyraDynamicColorMode.CUSTOM -> themeColor
        vyraRuntimeState.dynamicColorMode == VyraDynamicColorMode.ALBUM_ART &&
          themeColor != DefaultThemeColor -> themeColor
        else -> null
      }
    }

  val baseColorScheme =
    if (isCyberpunkTheme) {
      remember(darkTheme) { cyberpunkColorScheme(darkTheme) }
    } else if (isMonochrome) {
      val dynamicMono =
        rememberDynamicColorScheme(
          seedColor = Color(0xFF808080),
          isDark = effectiveDark,
          specVersion = ColorSpec.SpecVersion.SPEC_2025,
          style = PaletteStyle.Monochrome,
        )
      remember(dynamicMono) { dynamicMono.toGrayscaleColorScheme() }
    } else {
      remember(vyraPreset, effectiveAmoled, resolvedAccent) {
        vyraPreset.toColorScheme(
          forceAmoled = effectiveAmoled,
          overrideAccent = resolvedAccent,
        )
      }
    }

  val animDuration =
    if (vyraRuntimeState.animationsEnabled && !vyraRuntimeState.reducedMotion) {
      (320 / vyraRuntimeState.animationSpeed).toInt().coerceIn(120, 680)
    } else 0
  val animatedPrimary by animateColorAsState(baseColorScheme.primary, tween(animDuration), label = "primaryColor")
  val animatedBackground by animateColorAsState(baseColorScheme.background, tween(animDuration), label = "bgColor")
  val animatedSurface by animateColorAsState(baseColorScheme.surface, tween(animDuration), label = "surfaceColor")

  val colorScheme =
    remember(
      baseColorScheme,
      animatedPrimary,
      animatedBackground,
      animatedSurface,
      effectiveAmoled,
      effectiveDark,
      isMonochrome,
      isCyberpunkTheme,
    ) {
      val smoothed =
        baseColorScheme.copy(
          primary = animatedPrimary,
          background = animatedBackground,
          surface = animatedSurface,
        )
      if (!isCyberpunkTheme && effectiveDark && effectiveAmoled) {
        smoothed.pureBlack(true)
      } else {
        smoothed
      }
    }

  val nothingTokens =
    remember(effectiveDark) {
      if (effectiveDark) NothingDarkTokens else NothingLightTokens
    }
  val cyberpunkTokens =
    remember(effectiveDark) {
      if (effectiveDark) CyberpunkDarkTokens else CyberpunkLightTokens
    }

  val activeTypography =
    remember(effectiveIos, effectiveNothing, isCyberpunkTheme, vyraRuntimeState.designSystem, brandFont) {
      when {
        isCyberpunkTheme -> cyberpunkTypography()
        effectiveNothing -> nothingTypography()
        else -> getTypography(vyraRuntimeState.designSystem.defaultFontFamily(brandFont))
      }
    }

  val activeRadius = vyraRuntimeState.cornerRadiusDp.coerceIn(0f, 32f)
  val activeShapes =
    when {
      isCyberpunkTheme -> remember { cyberpunkShapes() }
      effectiveNothing -> remember { nothingShapes() }
      effectiveIos ->
        MaterialTheme.shapes.copy(
          extraSmall = RoundedCornerShape(10.dp),
          small = RoundedCornerShape(14.dp),
          medium = RoundedCornerShape(18.dp),
          large = RoundedCornerShape(24.dp),
          extraLarge = RoundedCornerShape(30.dp),
        )
      else ->
        MaterialTheme.shapes.copy(
          extraSmall = RoundedCornerShape((activeRadius * 0.5f).dp),
          small = RoundedCornerShape((activeRadius * 0.75f).dp),
          medium = RoundedCornerShape(activeRadius.dp),
          large = RoundedCornerShape((activeRadius * 1.25f).dp),
          extraLarge = RoundedCornerShape((activeRadius * 1.45f).coerceAtMost(36f).dp),
        )
    }

  CompositionLocalProvider(
    LocalIsNothingTheme provides effectiveNothing,
    LocalNothingTokens provides nothingTokens,
    LocalIsCyberpunkTheme provides isCyberpunkTheme,
    LocalCyberpunkTokens provides cyberpunkTokens,
    LocalVyraThemeState provides vyraRuntimeState,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = activeTypography,
      shapes = activeShapes,
      content = content,
    )
  }
}

fun Bitmap.extractThemeColor(): Color {
  val colorsToPopulation =
    Palette.from(this).maximumColorCount(8).generate().swatches.associate {
      it.rgb to it.population
    }
  val rankedColors = Score.score(colorsToPopulation)
  return Color(rankedColors.first())
}

fun Bitmap.extractGradientColors(): List<Color> {
  val extractedColors =
    Palette.from(this).maximumColorCount(64).generate().swatches.associate {
      it.rgb to it.population
    }

  val orderedColors =
    Score.score(extractedColors, 2, 0xff4285f4.toInt(), true).sortedByDescending {
      Color(it).luminance()
    }

  return if (orderedColors.size >= 2) listOf(Color(orderedColors[0]), Color(orderedColors[1]))
  else listOf(Color(0xFF595959), Color(0xFF0D0D0D))
}

fun ColorScheme.pureBlack(apply: Boolean) =
  if (apply)
    copy(
      surface = Color.Black,
      background = Color.Black,
      surfaceContainerLowest = Color.Black,
      surfaceContainerLow = Color(0xFF0C0C0C),
      surfaceContainer = Color(0xFF141414),
      surfaceContainerHigh = Color(0xFF1B1B1B),
      surfaceContainerHighest = Color(0xFF222222),
    )
  else this

fun ColorScheme.toGrayscaleColorScheme(): ColorScheme {
  fun convert(color: Color): Color {
    val hsl = FloatArray(3)
    androidx.core.graphics.ColorUtils.colorToHSL(color.toArgb(), hsl)
    hsl[1] = 0f
    return Color(androidx.core.graphics.ColorUtils.HSLToColor(hsl)).copy(alpha = color.alpha)
  }

  return copy(
    primary = convert(primary),
    onPrimary = convert(onPrimary),
    primaryContainer = convert(primaryContainer),
    onPrimaryContainer = convert(onPrimaryContainer),
    inversePrimary = convert(inversePrimary),
    secondary = convert(secondary),
    onSecondary = convert(onSecondary),
    secondaryContainer = convert(secondaryContainer),
    onSecondaryContainer = convert(onSecondaryContainer),
    tertiary = convert(tertiary),
    onTertiary = convert(onTertiary),
    tertiaryContainer = convert(tertiaryContainer),
    onTertiaryContainer = convert(onTertiaryContainer),
    background = convert(background),
    onBackground = convert(onBackground),
    surface = convert(surface),
    onSurface = convert(onSurface),
    surfaceVariant = convert(surfaceVariant),
    onSurfaceVariant = convert(onSurfaceVariant),
    surfaceTint = convert(surfaceTint),
    inverseSurface = convert(inverseSurface),
    inverseOnSurface = convert(inverseOnSurface),
    error = convert(error),
    onError = convert(onError),
    errorContainer = convert(errorContainer),
    onErrorContainer = convert(onErrorContainer),
    outline = convert(outline),
    outlineVariant = convert(outlineVariant),
    scrim = convert(scrim),
    surfaceBright = convert(surfaceBright),
    surfaceDim = convert(surfaceDim),
    surfaceContainer = convert(surfaceContainer),
    surfaceContainerHigh = convert(surfaceContainerHigh),
    surfaceContainerHighest = convert(surfaceContainerHighest),
    surfaceContainerLow = convert(surfaceContainerLow),
    surfaceContainerLowest = convert(surfaceContainerLowest),
  )
}

val ColorSaver =
  object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)

    override fun SaverScope.save(value: Color): Int = value.toArgb()
  }
