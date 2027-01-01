package vyra.music.nikk21.ui.theme

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette

enum class VyraDesignSystem(val label: String) {
  RADIO_STUDIO("Radio Studio"),
  IPHONE("iPhone Experience"),
  NOTHING("Nothing Monochrome"),
  TERMINAL("Hacker / Cyber Terminal"),
  PINK_AESTHETIC("Pink & Pastel Aesthetic"),
  DARK_LUXURY("Dark Luxury & Gothic"),
  GLASSMORPHISM("Glass & Atmospheric"),
  MINIMAL_CLASSIC("Minimal & Classic"),
}

enum class VyraThemeCategory(val label: String) {
  ALL("All"),
  FEATURED("Featured"),
  IOS_PREMIUM("iOS & Premium"),
  TECHNOLOGY("Technology"),
  PINK_AESTHETIC("Pink & Pastel"),
  DARK_ALTERNATIVE("Dark & Luxury"),
  CREATIVE("Creative"),
  FAVORITES("Favorites"),
  RECENT("Recent"),
}

enum class VyraInterfaceMode(
  val id: String,
  val title: String,
  val description: String,
) {
  CLASSIC("classic", "Theme Native", "Uses the selected theme's full native layout & chrome"),
  MINIMAL("minimal", "VYRA Minimal", "Stark high-contrast lines with zero visual clutter"),
  AMOLED("amoled", "VYRA AMOLED", "True #000000 pitch-black surfaces for OLED"),
  IOS("ios", "VYRA iOS", "Grouped surfaces, rounded pills & subtle translucency"),
  GLASS("glass", "VYRA Glass", "Frosted layered depth & luminous highlights"),
  DYNAMIC("dynamic", "VYRA Dynamic", "Adapts fluidly to current album artwork"),
  ;

  companion object {
    fun fromId(id: String): VyraInterfaceMode = entries.find { it.id == id } ?: CLASSIC
  }
}

enum class VyraCardStyle(val id: String, val label: String) {
  AUTO("auto", "Theme Default"),
  FLAT("flat", "Flat"),
  ELEVATED("elevated", "Elevated"),
  GLASS("glass", "Frosted Glass"),
  BORDERED("bordered", "Bordered"),
  NEUMORPHIC("neumorphic", "Neumorphic"),
  ;

  companion object {
    fun fromId(id: String): VyraCardStyle = entries.find { it.id == id } ?: AUTO
  }
}

enum class VyraArtworkShape(val id: String, val label: String) {
  AUTO("auto", "Theme Default"),
  ROUNDED("rounded", "Rounded"),
  CIRCLE("circle", "Circular"),
  VINYL("vinyl", "Vinyl Disc"),
  SHARP("sharp", "Sharp"),
  ;

  companion object {
    fun fromId(id: String): VyraArtworkShape = entries.find { it.id == id } ?: AUTO
  }
}

enum class VyraPlayerLayout(val id: String, val label: String) {
  AUTO("auto", "Theme Default"),
  RADIO_DIAL("radio_dial", "Radio Dial"),
  VINYL_DISC("vinyl_disc", "Vinyl Turntable"),
  IOS_CLEAN("ios_clean", "iPhone Clean"),
  TERMINAL("terminal", "Terminal HUD"),
  CLASSIC("classic", "VYRA Classic"),
  ;

  companion object {
    fun fromId(id: String): VyraPlayerLayout = entries.find { it.id == id } ?: AUTO
  }
}

enum class VyraDynamicColorMode(val id: String, val label: String) {
  FIXED("fixed", "Fixed Theme"),
  ALBUM_ART("album_art", "Dynamic Album Art"),
  CUSTOM("custom", "Custom Accent"),
  ;

  companion object {
    fun fromId(id: String): VyraDynamicColorMode = entries.find { it.id == id } ?: FIXED
  }
}

enum class VyraThemeMode(val id: String, val label: String) {
  DARK("dark", "Dark"),
  LIGHT("light", "Light"),
  SYSTEM("system", "System"),
  AMOLED("amoled", "AMOLED"),
  DYNAMIC("dynamic", "Dynamic"),
}

enum class VyraAnimationLevel(
  val id: String,
  val label: String,
  val description: String,
  val durationFactor: Float,
  val slideDivisor: Int,
  val scaleDelta: Float,
) {
  OFF("off", "Off", "Instant transitions, zero motion", 0f, 0, 0f),
  SUBTLE("subtle", "Subtle", "Crisp, gentle fades", 0.65f, 16, 0.01f),
  BALANCED("balanced", "Balanced", "Smooth slides & color fades", 1.0f, 8, 0.025f),
  EXPRESSIVE("expressive", "Expressive", "Fluid spring motion & depth", 1.25f, 5, 0.045f),
  ;

  companion object {
    fun fromId(id: String): VyraAnimationLevel = entries.find { it.id == id } ?: BALANCED
  }
}

@Immutable
data class VyraAccentSwatch(
  val id: String,
  val label: String,
  val color: Color,
)

val VyraOfficialAccents: List<VyraAccentSwatch> =
  listOf(
    VyraAccentSwatch("vyra_purple", "VYRA Purple", Color(0xFF8B5CF6)),
    VyraAccentSwatch("electric_blue", "Electric Blue", Color(0xFF2563EB)),
    VyraAccentSwatch("neon_green", "Neon Green", Color(0xFF10B981)),
    VyraAccentSwatch("sunset_orange", "Sunset Orange", Color(0xFFFF6A00)),
    VyraAccentSwatch("rose_pink", "Rose Pink", Color(0xFFEC4899)),
    VyraAccentSwatch("crimson_red", "Crimson Red", Color(0xFFE52038)),
    VyraAccentSwatch("cyan", "Cyan", Color(0xFF00F0FF)),
    VyraAccentSwatch("gold", "Gold", Color(0xFFF59E0B)),
  )

enum class VyraAnimationPersonality(val label: String) {
  SPRING_IOS("iOS Spring"),
  GLYPH_STEP("Glyph Step"),
  SCAN_DIGITAL("Digital Scan"),
  PARTICLE_FLOAT("Soft Float"),
  DIAL_ANALOG("Analog Dial"),
  GLASS_FLUID("Glass Fluid"),
  AURORA_FLOW("Aurora Flow"),
  GOTHIC_FADE("Gothic Fade"),
}

@Immutable
data class VyraThemePreset(
  val id: String,
  val name: String,
  val tagline: String,
  val description: String,
  val category: VyraThemeCategory,
  val designSystem: VyraDesignSystem,
  val animationPersonality: VyraAnimationPersonality,
  val isDark: Boolean,
  val accent: Color,
  val secondary: Color,
  val background: Color,
  val surface: Color,
  val surfaceContainer: Color,
  val onSurface: Color,
  val borderColor: Color = Color.Transparent,
  val defaultCornerRadius: Float = 20f,
  val defaultArtworkShape: VyraArtworkShape = VyraArtworkShape.ROUNDED,
  val defaultCardStyle: VyraCardStyle = VyraCardStyle.ELEVATED,
  val defaultPlayerLayout: VyraPlayerLayout = VyraPlayerLayout.CLASSIC,
  val gradientColors: List<Color>,
  val isFeatured: Boolean = false,
)

@Immutable
data class VyraThemeRuntimeState(
  val preset: VyraThemePreset = VyraThemePresets.RadioStudio,
  val interfaceMode: VyraInterfaceMode = VyraInterfaceMode.CLASSIC,
  val cornerRadiusDp: Float = 20f,
  val gradientIntensity: Float = 0.7f,
  val shadowIntensity: Float = 0.6f,
  val cardStyleOverride: VyraCardStyle = VyraCardStyle.AUTO,
  val artworkShapeOverride: VyraArtworkShape = VyraArtworkShape.AUTO,
  val playerLayoutOverride: VyraPlayerLayout = VyraPlayerLayout.AUTO,
  val dynamicColorMode: VyraDynamicColorMode = VyraDynamicColorMode.FIXED,
  val animationsEnabled: Boolean = true,
  val animationSpeed: Float = 1f,
  val animationLevel: VyraAnimationLevel = VyraAnimationLevel.BALANCED,
  val reducedMotion: Boolean = false,
  val iconStyle: String = "rounded",
) {
  val shouldAnimate: Boolean
    get() = animationsEnabled && !reducedMotion && animationLevel != VyraAnimationLevel.OFF
  val designSystem: VyraDesignSystem
    get() =
      when (interfaceMode) {
        VyraInterfaceMode.IOS -> VyraDesignSystem.IPHONE
        VyraInterfaceMode.MINIMAL -> VyraDesignSystem.NOTHING
        VyraInterfaceMode.GLASS -> VyraDesignSystem.GLASSMORPHISM
        else -> preset.designSystem
      }

  val effectiveCardStyle: VyraCardStyle
    get() = if (cardStyleOverride == VyraCardStyle.AUTO) preset.defaultCardStyle else cardStyleOverride

  val effectiveArtworkShape: VyraArtworkShape
    get() =
      if (artworkShapeOverride == VyraArtworkShape.AUTO) preset.defaultArtworkShape
      else artworkShapeOverride

  val effectivePlayerLayout: VyraPlayerLayout
    get() =
      if (playerLayoutOverride == VyraPlayerLayout.AUTO) preset.defaultPlayerLayout
      else playerLayoutOverride

  val isIosMode: Boolean
    get() = interfaceMode == VyraInterfaceMode.IOS || designSystem == VyraDesignSystem.IPHONE
  val isAmoledMode: Boolean
    get() = interfaceMode == VyraInterfaceMode.AMOLED
  val isGlassMode: Boolean
    get() =
      interfaceMode == VyraInterfaceMode.GLASS ||
        designSystem == VyraDesignSystem.GLASSMORPHISM ||
        effectiveCardStyle == VyraCardStyle.GLASS
  val isMinimalMode: Boolean
    get() = interfaceMode == VyraInterfaceMode.MINIMAL
  val isRadioStudio: Boolean
    get() = designSystem == VyraDesignSystem.RADIO_STUDIO
  val isTerminal: Boolean
    get() = designSystem == VyraDesignSystem.TERMINAL
  val isPinkAesthetic: Boolean
    get() = designSystem == VyraDesignSystem.PINK_AESTHETIC
  val isDarkLuxury: Boolean
    get() = designSystem == VyraDesignSystem.DARK_LUXURY
  val isNothingSystem: Boolean
    get() = designSystem == VyraDesignSystem.NOTHING
}

val LocalVyraThemeState = staticCompositionLocalOf { VyraThemeRuntimeState() }

object VyraThemePresets {
  // === 16 CORE DESIGN SYSTEM THEMES ===

  val RadioStudio =
    VyraThemePreset(
      id = "vyra_radio_studio",
      name = "VYRA Radio Studio",
      tagline = "Tactile white hardware & FM dial",
      description = "Neumorphic off-white studio deck with circular dial, orange frequency readout & acoustic waveform",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.RADIO_STUDIO,
      animationPersonality = VyraAnimationPersonality.DIAL_ANALOG,
      isDark = false,
      accent = Color(0xFFF27D52),
      secondary = Color(0xFF4A6B82),
      background = Color(0xFFECEEEF),
      surface = Color(0xFFF6F7F9),
      surfaceContainer = Color(0xFFE6E9ED),
      onSurface = Color(0xFF1F242B),
      borderColor = Color(0xFFD5DAE0),
      defaultCornerRadius = 24f,
      defaultArtworkShape = VyraArtworkShape.CIRCLE,
      defaultCardStyle = VyraCardStyle.NEUMORPHIC,
      defaultPlayerLayout = VyraPlayerLayout.RADIO_DIAL,
      gradientColors = listOf(Color(0xFFF7F8FA), Color(0xFFE2E6EC)),
      isFeatured = true,
    )

  val IphoneExperience =
    VyraThemePreset(
      id = "vyra_iphone",
      name = "VYRA iPhone Experience",
      tagline = "Pure iOS clarity & grouped cards",
      description = "Minimalist Apple-inspired interface with sharp rounded artwork, crisp typography & translucent dock",
      category = VyraThemeCategory.IOS_PREMIUM,
      designSystem = VyraDesignSystem.IPHONE,
      animationPersonality = VyraAnimationPersonality.SPRING_IOS,
      isDark = false,
      accent = Color(0xFF1C1C1E),
      secondary = Color(0xFFFF2D55),
      background = Color(0xFFF7F7FA),
      surface = Color(0xFFFFFFFF),
      surfaceContainer = Color(0xFFEEEEF3),
      onSurface = Color(0xFF121215),
      borderColor = Color(0xFFE2E2EA),
      defaultCornerRadius = 18f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.ELEVATED,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFE9EAF2)),
      isFeatured = true,
    )

  val NothingPhone =
    VyraThemePreset(
      id = "vyra_nothing_phone",
      name = "VYRA Nothing Phone",
      tagline = "Monochrome dot-matrix & vinyl dial",
      description = "Pure black hardware aesthetic with dot-matrix typography, spinning vinyl disc & sparse crimson dot",
      category = VyraThemeCategory.DARK_ALTERNATIVE,
      designSystem = VyraDesignSystem.NOTHING,
      animationPersonality = VyraAnimationPersonality.GLYPH_STEP,
      isDark = true,
      accent = Color(0xFFD71921),
      secondary = Color(0xFFFFFFFF),
      background = Color(0xFF000000),
      surface = Color(0xFF0D0D0D),
      surfaceContainer = Color(0xFF171717),
      onSurface = Color(0xFFF6F6F6),
      borderColor = Color(0xFF2B2B2B),
      defaultCornerRadius = 18f,
      defaultArtworkShape = VyraArtworkShape.VINYL,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.VINYL_DISC,
      gradientColors = listOf(Color(0xFF181818), Color(0xFF000000)),
      isFeatured = true,
    )

  val HackerTerminal =
    VyraThemePreset(
      id = "vyra_hacker_terminal",
      name = "VYRA Hacker Terminal",
      tagline = "Command-line audio HUD",
      description = "Deep terminal black with phosphor emerald accents, monospace metadata & live spectrum traces",
      category = VyraThemeCategory.TECHNOLOGY,
      designSystem = VyraDesignSystem.TERMINAL,
      animationPersonality = VyraAnimationPersonality.SCAN_DIGITAL,
      isDark = true,
      accent = Color(0xFF00FF88),
      secondary = Color(0xFF10B981),
      background = Color(0xFF030705),
      surface = Color(0xFF07110C),
      surfaceContainer = Color(0xFF0C1C14),
      onSurface = Color(0xFFD6FFE8),
      borderColor = Color(0xFF164A32),
      defaultCornerRadius = 8f,
      defaultArtworkShape = VyraArtworkShape.SHARP,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.TERMINAL,
      gradientColors = listOf(Color(0xFF082417), Color(0xFF030705)),
      isFeatured = true,
    )

  val CyberSecurity =
    VyraThemePreset(
      id = "vyra_cyber_security",
      name = "VYRA Cyber Security",
      tagline = "Obsidian grid & scanner telemetry",
      description = "Futuristic security operations deck with electric cyan-green telemetry & crisp digital grids",
      category = VyraThemeCategory.TECHNOLOGY,
      designSystem = VyraDesignSystem.TERMINAL,
      animationPersonality = VyraAnimationPersonality.SCAN_DIGITAL,
      isDark = true,
      accent = Color(0xFF00E5FF),
      secondary = Color(0xFF22FF99),
      background = Color(0xFF050A12),
      surface = Color(0xFF0A1424),
      surfaceContainer = Color(0xFF101F36),
      onSurface = Color(0xFFE6F7FF),
      borderColor = Color(0xFF1C3B61),
      defaultCornerRadius = 10f,
      defaultArtworkShape = VyraArtworkShape.SHARP,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.TERMINAL,
      gradientColors = listOf(Color(0xFF0D284D), Color(0xFF050A12)),
      isFeatured = true,
    )

  val BabyPinkDoll =
    VyraThemePreset(
      id = "vyra_baby_pink_doll",
      name = "VYRA Baby Pink Doll",
      tagline = "Soft blush gloss & pearl cards",
      description = "Dreamy baby-pink backdrop with frosted white pill cards, soft gloss & gentle floating shimmer",
      category = VyraThemeCategory.PINK_AESTHETIC,
      designSystem = VyraDesignSystem.PINK_AESTHETIC,
      animationPersonality = VyraAnimationPersonality.PARTICLE_FLOAT,
      isDark = false,
      accent = Color(0xFFE85D90),
      secondary = Color(0xFFFF9EC4),
      background = Color(0xFFFFECF3),
      surface = Color(0xFFFFF7FA),
      surfaceContainer = Color(0xFFFCD9E7),
      onSurface = Color(0xFF3A1424),
      borderColor = Color(0xFFF7BBD2),
      defaultCornerRadius = 26f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFFFD1E3), Color(0xFFFFF2F7)),
      isFeatured = true,
    )

  val BarbieDream =
    VyraThemePreset(
      id = "vyra_barbie_dream",
      name = "VYRA Barbie Dream",
      tagline = "Hot pink fashion & glossy white",
      description = "Vibrant runway rose-pink gradient with glossy white track pills, star badges & luminous glow",
      category = VyraThemeCategory.PINK_AESTHETIC,
      designSystem = VyraDesignSystem.PINK_AESTHETIC,
      animationPersonality = VyraAnimationPersonality.PARTICLE_FLOAT,
      isDark = false,
      accent = Color(0xFFFF2E88),
      secondary = Color(0xFFFF7EB6),
      background = Color(0xFFFFD6EA),
      surface = Color(0xFFFFF5FA),
      surfaceContainer = Color(0xFFFFC2DF),
      onSurface = Color(0xFF3B0922),
      borderColor = Color(0xFFFF8EC2),
      defaultCornerRadius = 26f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFFF5FA8), Color(0xFFFFC4E1)),
      isFeatured = true,
    )

  val LavenderDream =
    VyraThemePreset(
      id = "vyra_lavender_dream",
      name = "VYRA Lavender Dream",
      tagline = "Calm lilac mist & soft shadows",
      description = "Serene lavender and lilac surfaces with airy white cards & soothing violet accents",
      category = VyraThemeCategory.PINK_AESTHETIC,
      designSystem = VyraDesignSystem.PINK_AESTHETIC,
      animationPersonality = VyraAnimationPersonality.PARTICLE_FLOAT,
      isDark = false,
      accent = Color(0xFF7D5CE6),
      secondary = Color(0xFFB39DF5),
      background = Color(0xFFF3EEFF),
      surface = Color(0xFFFFFFFF),
      surfaceContainer = Color(0xFFE5DCFC),
      onSurface = Color(0xFF21173D),
      borderColor = Color(0xFFD2C4FA),
      defaultCornerRadius = 24f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.ELEVATED,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFD8CAFF), Color(0xFFF7F4FF)),
    )

  val DarkLuxury =
    VyraThemePreset(
      id = "vyra_dark_luxury",
      name = "VYRA Dark Luxury",
      tagline = "Obsidian charcoal & 24k gold",
      description = "Deep satin obsidian framed in champagne gold double-bezels, dramatic serif headings & metallic glow",
      category = VyraThemeCategory.DARK_ALTERNATIVE,
      designSystem = VyraDesignSystem.DARK_LUXURY,
      animationPersonality = VyraAnimationPersonality.GOTHIC_FADE,
      isDark = true,
      accent = Color(0xFFD4AF37),
      secondary = Color(0xFFF0D77B),
      background = Color(0xFF0A0908),
      surface = Color(0xFF14110E),
      surfaceContainer = Color(0xFF1E1914),
      onSurface = Color(0xFFFAF3E3),
      borderColor = Color(0xFF5A4820),
      defaultCornerRadius = 14f,
      defaultArtworkShape = VyraArtworkShape.VINYL,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.VINYL_DISC,
      gradientColors = listOf(Color(0xFF332610), Color(0xFF0A0908)),
      isFeatured = true,
    )

  val Glassmorphism =
    VyraThemePreset(
      id = "vyra_glassmorphism",
      name = "VYRA Glassmorphism",
      tagline = "Layered frosted glass & depth",
      description = "Translucent frosted surfaces floating over luminous depth gradients with crisp specular rims",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.GLASSMORPHISM,
      animationPersonality = VyraAnimationPersonality.GLASS_FLUID,
      isDark = true,
      accent = Color(0xFF70B8FF),
      secondary = Color(0xFFB388FF),
      background = Color(0xFF0B101D),
      surface = Color(0xFF131B2E),
      surfaceContainer = Color(0xFF1B2640),
      onSurface = Color(0xFFF2F6FF),
      borderColor = Color(0x44FFFFFF),
      defaultCornerRadius = 24f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF1E325C), Color(0xFF2B1B4D)),
    )

  val RetroAnalog =
    VyraThemePreset(
      id = "vyra_retro_analog",
      name = "VYRA Retro Analog",
      tagline = "Warm cassette cream & walnut",
      description = "Vintage hi-fi deck with warm parchment cream, walnut accents, analog frequency bar & vinyl sleeve",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.RADIO_STUDIO,
      animationPersonality = VyraAnimationPersonality.DIAL_ANALOG,
      isDark = false,
      accent = Color(0xFFC85A28),
      secondary = Color(0xFF6E4E37),
      background = Color(0xFFF4EDE0),
      surface = Color(0xFFFAF5EA),
      surfaceContainer = Color(0xFFE9DFCE),
      onSurface = Color(0xFF2D2016),
      borderColor = Color(0xFFD4C4AA),
      defaultCornerRadius = 20f,
      defaultArtworkShape = VyraArtworkShape.CIRCLE,
      defaultCardStyle = VyraCardStyle.NEUMORPHIC,
      defaultPlayerLayout = VyraPlayerLayout.RADIO_DIAL,
      gradientColors = listOf(Color(0xFFFAF3E4), Color(0xFFE4D6BE)),
    )

  val Aurora =
    VyraThemePreset(
      id = "vyra_aurora",
      name = "VYRA Aurora",
      tagline = "Northern lights teal & violet",
      description = "Polar midnight canvas washed in emerald, teal and violet light waves",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.GLASSMORPHISM,
      animationPersonality = VyraAnimationPersonality.AURORA_FLOW,
      isDark = true,
      accent = Color(0xFF22E6B8),
      secondary = Color(0xFF7B8BFF),
      background = Color(0xFF040D12),
      surface = Color(0xFF091820),
      surfaceContainer = Color(0xFF102530),
      onSurface = Color(0xFFECFCF8),
      borderColor = Color(0xFF1A4A52),
      defaultCornerRadius = 22f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF0D4D45), Color(0xFF1C2359)),
    )

  val Ocean =
    VyraThemePreset(
      id = "vyra_ocean",
      name = "VYRA Ocean",
      tagline = "Deep navy, aqua & crisp white",
      description = "Clean oceanic clarity pairing deep abyssal navy with bright aqua crests",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.GLASSMORPHISM,
      animationPersonality = VyraAnimationPersonality.AURORA_FLOW,
      isDark = true,
      accent = Color(0xFF2CC5FF),
      secondary = Color(0xFF78E3FF),
      background = Color(0xFF040C17),
      surface = Color(0xFF09172B),
      surfaceContainer = Color(0xFF102440),
      onSurface = Color(0xFFEEF8FF),
      borderColor = Color(0xFF1D416E),
      defaultCornerRadius = 22f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF0D477A), Color(0xFF040C17)),
    )

  val CherryBlossom =
    VyraThemePreset(
      id = "vyra_cherry_blossom",
      name = "VYRA Cherry Blossom",
      tagline = "Sakura minimalism & soft peach",
      description = "Japanese-inspired minimalism with soft white surfaces, sakura pink accents & delicate drift",
      category = VyraThemeCategory.PINK_AESTHETIC,
      designSystem = VyraDesignSystem.MINIMAL_CLASSIC,
      animationPersonality = VyraAnimationPersonality.PARTICLE_FLOAT,
      isDark = false,
      accent = Color(0xFFE06386),
      secondary = Color(0xFFF6A58A),
      background = Color(0xFFFFF8FA),
      surface = Color(0xFFFFFFFF),
      surfaceContainer = Color(0xFFFCEBF0),
      onSurface = Color(0xFF2D1920),
      borderColor = Color(0xFFF4D2DC),
      defaultCornerRadius = 20f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.ELEVATED,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFFCE0E9), Color(0xFFFFF4EE)),
    )

  val MidnightGothic =
    VyraThemePreset(
      id = "vyra_midnight_gothic",
      name = "VYRA Midnight Gothic",
      tagline = "Burgundy wine, silver & obsidian",
      description = "Dark romantic aesthetic with deep wine-red gradients, muted silver borders & serif typography",
      category = VyraThemeCategory.DARK_ALTERNATIVE,
      designSystem = VyraDesignSystem.DARK_LUXURY,
      animationPersonality = VyraAnimationPersonality.GOTHIC_FADE,
      isDark = true,
      accent = Color(0xFFB8293D),
      secondary = Color(0xFFC8CCD6),
      background = Color(0xFF080507),
      surface = Color(0xFF140A0E),
      surfaceContainer = Color(0xFF200F16),
      onSurface = Color(0xFFF5ECEF),
      borderColor = Color(0xFF5C1E2B),
      defaultCornerRadius = 12f,
      defaultArtworkShape = VyraArtworkShape.SHARP,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF470E1C), Color(0xFF080507)),
      isFeatured = true,
    )

  val MinimalWhite =
    VyraThemePreset(
      id = "vyra_minimal_white",
      name = "VYRA Minimal White",
      tagline = "Pure white & whisper-quiet lines",
      description = "Gallery-grade pure white canvas with soft grey dividers & clean editorial typography",
      category = VyraThemeCategory.IOS_PREMIUM,
      designSystem = VyraDesignSystem.MINIMAL_CLASSIC,
      animationPersonality = VyraAnimationPersonality.SPRING_IOS,
      isDark = false,
      accent = Color(0xFFE52038),
      secondary = Color(0xFF6B7280),
      background = Color(0xFFFFFFFF),
      surface = Color(0xFFFAFAFC),
      surfaceContainer = Color(0xFFF2F3F7),
      onSurface = Color(0xFF121317),
      borderColor = Color(0xFFE4E6EC),
      defaultCornerRadius = 16f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFFFFFFF), Color(0xFFF2F3F7)),
    )

  // === ADDITIONAL CATEGORY THEMES ===

  // iOS & Premium
  val IphoneMinimal =
    IphoneExperience.copy(
      id = "iphone_minimal",
      name = "iPhone Minimal",
      tagline = "Ultra-clean Cupertino monochrome",
      description = "Stark white iOS layout with pure black transport controls",
      accent = Color(0xFF000000),
      secondary = Color(0xFF636366),
      isFeatured = false,
    )

  val IphoneGlass =
    IphoneExperience.copy(
      id = "iphone_glass",
      name = "iPhone Glass",
      tagline = "Frosted iOS translucent layers",
      description = "Translucent Cupertino cards with sky-blue highlights & layered blur",
      accent = Color(0xFF0A84FF),
      secondary = Color(0xFF5AC8FA),
      defaultCardStyle = VyraCardStyle.GLASS,
      gradientColors = listOf(Color(0xFFEAF3FF), Color(0xFFF6F7FB)),
      isFeatured = false,
    )

  val IphoneDark =
    VyraThemePreset(
      id = "iphone_dark",
      name = "iPhone Dark",
      tagline = "Deep Cupertino dark mode",
      description = "True iOS dark-gray grouped cards, crisp white text & signature crimson accent",
      category = VyraThemeCategory.IOS_PREMIUM,
      designSystem = VyraDesignSystem.IPHONE,
      animationPersonality = VyraAnimationPersonality.SPRING_IOS,
      isDark = true,
      accent = Color(0xFFFF375F),
      secondary = Color(0xFF64D2FF),
      background = Color(0xFF000000),
      surface = Color(0xFF1C1C1E),
      surfaceContainer = Color(0xFF2C2C2E),
      onSurface = Color(0xFFFFFFFF),
      borderColor = Color(0xFF3A3A3C),
      defaultCornerRadius = 18f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.ELEVATED,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFF1C1C1E), Color(0xFF000000)),
    )

  val IphoneMusic =
    IphoneDark.copy(
      id = "iphone_music",
      name = "iPhone Music",
      tagline = "Apple-inspired crimson player",
      description = "Vibrant crimson-pink accents with full-bleed artwork & clean list hierarchy",
      accent = Color(0xFFFA2D48),
      secondary = Color(0xFFFF6B82),
      surface = Color(0xFF161618),
      surfaceContainer = Color(0xFF242428),
      gradientColors = listOf(Color(0xFF3A0E18), Color(0xFF0C0C0E)),
    )

  val ModernLiquidGlass =
    Glassmorphism.copy(
      id = "modern_liquid_glass",
      name = "Modern Liquid Glass",
      tagline = "Refractive crystal sheen",
      description = "High-clarity translucent glass layers with cool silver-cyan highlights",
      category = VyraThemeCategory.IOS_PREMIUM,
      accent = Color(0xFF64D2FF),
      secondary = Color(0xFFE5EEFF),
      gradientColors = listOf(Color(0xFF162C46), Color(0xFF0B111E)),
    )

  // Technology
  val HackerGreen =
    HackerTerminal.copy(
      id = "hacker_green",
      name = "Hacker Green",
      tagline = "Classic phosphor CRT matrix",
      description = "High-contrast neon green terminal styling over pure CRT black",
      accent = Color(0xFF39FF14),
      secondary = Color(0xFF00C853),
      background = Color(0xFF010402),
      gradientColors = listOf(Color(0xFF07210B), Color(0xFF010402)),
      isFeatured = false,
    )

  val TerminalBlack =
    HackerTerminal.copy(
      id = "terminal_black",
      name = "Terminal Black",
      tagline = "Minimal amber & white CLI",
      description = "Monospace developer console in pitch black with amber telemetry highlights",
      accent = Color(0xFFFFB000),
      secondary = Color(0xFFD8DEE9),
      background = Color(0xFF000000),
      surface = Color(0xFF0B0B0C),
      surfaceContainer = Color(0xFF141416),
      onSurface = Color(0xFFF2F4F8),
      borderColor = Color(0xFF2E2A1E),
      gradientColors = listOf(Color(0xFF1C170B), Color(0xFF000000)),
      isFeatured = false,
    )

  val CyberBlue =
    CyberSecurity.copy(
      id = "cyber_blue",
      name = "Cyber Blue",
      tagline = "Electric cobalt telemetry",
      description = "Deep cobalt grid panels with electric blue waveform graphics",
      accent = Color(0xFF2B8AFF),
      secondary = Color(0xFF00F0FF),
      gradientColors = listOf(Color(0xFF0B2963), Color(0xFF040914)),
      isFeatured = false,
    )

  val MatrixDigital =
    HackerTerminal.copy(
      id = "matrix_digital",
      name = "Matrix Digital",
      tagline = "Cascading emerald code stream",
      description = "Digital rain aesthetic with crisp emerald borders & tabular timestamps",
      accent = Color(0xFF00E676),
      secondary = Color(0xFF69F0AE),
      background = Color(0xFF020804),
      gradientColors = listOf(Color(0xFF052E16), Color(0xFF020804)),
      isFeatured = false,
    )

  val TechMinimal =
    VyraThemePreset(
      id = "tech_minimal",
      name = "Tech Minimal",
      tagline = "Precision dark engineering slate",
      description = "Clean slate-gray technical layout with sharp borders & crisp ice-blue accent",
      category = VyraThemeCategory.TECHNOLOGY,
      designSystem = VyraDesignSystem.TERMINAL,
      animationPersonality = VyraAnimationPersonality.GLYPH_STEP,
      isDark = true,
      accent = Color(0xFF5CE1E6),
      secondary = Color(0xFF94A3B8),
      background = Color(0xFF0B0E14),
      surface = Color(0xFF131720),
      surfaceContainer = Color(0xFF1C222E),
      onSurface = Color(0xFFEFF4FA),
      borderColor = Color(0xFF2B3445),
      defaultCornerRadius = 10f,
      defaultArtworkShape = VyraArtworkShape.SHARP,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.TERMINAL,
      gradientColors = listOf(Color(0xFF1A2232), Color(0xFF0B0E14)),
    )

  // Pink & Pastel Aesthetic
  val Dollcore =
    BabyPinkDoll.copy(
      id = "dollcore",
      name = "Dollcore",
      tagline = "Porcelain ribbon & pastel rose",
      description = "Delicate porcelain pink cards with satin ribbons & pearl borders",
      accent = Color(0xFFDB4C82),
      secondary = Color(0xFFF6A6C5),
      gradientColors = listOf(Color(0xFFFFD8E8), Color(0xFFFFF5F9)),
      isFeatured = false,
    )

  val SoftGirl =
    BabyPinkDoll.copy(
      id = "soft_girl",
      name = "Soft Girl",
      tagline = "Cloudy blush & warm cream",
      description = "Airy blush-cream aesthetic with gentle rounded pills & pastel shimmer",
      accent = Color(0xFFE96D8D),
      secondary = Color(0xFFFFB5C5),
      background = Color(0xFFFFF3F5),
      gradientColors = listOf(Color(0xFFFFDDE4), Color(0xFFFFF8F5)),
      isFeatured = false,
    )

  val PinkChrome =
    VyraThemePreset(
      id = "pink_chrome",
      name = "Pink Chrome",
      tagline = "Metallic rose & silver sheen",
      description = "Y2K liquid-silver chrome paired with glossy magenta-pink highlights",
      category = VyraThemeCategory.PINK_AESTHETIC,
      designSystem = VyraDesignSystem.PINK_AESTHETIC,
      animationPersonality = VyraAnimationPersonality.PARTICLE_FLOAT,
      isDark = true,
      accent = Color(0xFFFF5CA8),
      secondary = Color(0xFFD8DEE9),
      background = Color(0xFF140B12),
      surface = Color(0xFF20121D),
      surfaceContainer = Color(0xFF2E1A2A),
      onSurface = Color(0xFFFFEFF7),
      borderColor = Color(0xFF704565),
      defaultCornerRadius = 24f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF4A193C), Color(0xFF140B12)),
    )

  val StrawberryMilk =
    BabyPinkDoll.copy(
      id = "strawberry_milk",
      name = "Strawberry Milk",
      tagline = "Creamy berry & warm milk white",
      description = "Sweet strawberry-pastel surfaces with creamy white cards & berry accents",
      accent = Color(0xFFE6496E),
      secondary = Color(0xFFFFA6BC),
      background = Color(0xFFFFF0F3),
      surface = Color(0xFFFFFAFB),
      surfaceContainer = Color(0xFFFEDCE4),
      gradientColors = listOf(Color(0xFFFFCBD8), Color(0xFFFFF8FA)),
      isFeatured = false,
    )

  val RoseQuartz =
    BabyPinkDoll.copy(
      id = "rose_quartz",
      name = "Rose Quartz",
      tagline = "Mineral rose & soft stone",
      description = "Elegant rose-quartz tones with refined mineral borders",
      accent = Color(0xFFD15B7B),
      secondary = Color(0xFFE89DB0),
      background = Color(0xFFFAF2F4),
      gradientColors = listOf(Color(0xFFF2D4DC), Color(0xFFFAF2F4)),
      isFeatured = false,
    )

  val PeachBlossom =
    BabyPinkDoll.copy(
      id = "peach_blossom",
      name = "Peach Blossom",
      tagline = "Soft apricot & warm petal",
      description = "Sunlit pastel peach surfaces with coral highlights & soft rounded cards",
      accent = Color(0xFFE27452),
      secondary = Color(0xFFF5AA90),
      background = Color(0xFFFFF4EE),
      surface = Color(0xFFFFFAF7),
      surfaceContainer = Color(0xFFFCE2D4),
      onSurface = Color(0xFF331B12),
      borderColor = Color(0xFFF5C9B3),
      gradientColors = listOf(Color(0xFFFCD2BD), Color(0xFFFFF6F1)),
      isFeatured = false,
    )

  val PastelCandy =
    BabyPinkDoll.copy(
      id = "pastel_candy",
      name = "Pastel Candy",
      tagline = "Cotton candy pink & sky blue",
      description = "Playful pastel gradient blending soft cotton-candy pink with powder sky",
      accent = Color(0xFFD958A0),
      secondary = Color(0xFF6DB7EB),
      background = Color(0xFFFDF4FF),
      surface = Color(0xFFFFFFFF),
      surfaceContainer = Color(0xFFF5E3FC),
      onSurface = Color(0xFF2B1633),
      borderColor = Color(0xFFE8C8F5),
      gradientColors = listOf(Color(0xFFF5C6EA), Color(0xFFD2ECFA)),
      isFeatured = false,
    )

  // Dark & Alternative
  val DarkAcademia =
    DarkLuxury.copy(
      id = "dark_academia",
      name = "Dark Academia",
      tagline = "Espresso leather & brass serif",
      description = "Classic library aesthetic with dark espresso surfaces, brass accents & literary serif style",
      accent = Color(0xFFC79A5B),
      secondary = Color(0xFFA67B48),
      background = Color(0xFF100C08),
      surface = Color(0xFF1A140E),
      surfaceContainer = Color(0xFF261E16),
      borderColor = Color(0xFF4D3C2A),
      gradientColors = listOf(Color(0xFF302315), Color(0xFF100C08)),
      isFeatured = false,
    )

  val Gothic =
    MidnightGothic.copy(
      id = "gothic",
      name = "Gothic",
      tagline = "Cathedral onyx & crimson velvet",
      description = "High-contrast obsidian & cathedral crimson with sharp dramatic frames",
      accent = Color(0xFFCC1F36),
      secondary = Color(0xFFB4B8C4),
      background = Color(0xFF050406),
      gradientColors = listOf(Color(0xFF360B14), Color(0xFF050406)),
      isFeatured = false,
    )

  val MidnightBlack =
    DarkLuxury.copy(
      id = "midnight_black",
      name = "Midnight Black",
      tagline = "Deep onyx & VYRA crimson",
      description = "Pure dark obsidian paired with VYRA signature crimson accents",
      accent = Color(0xFFE52038),
      secondary = Color(0xFFFF6B7A),
      background = Color(0xFF060608),
      surface = Color(0xFF0E0E12),
      surfaceContainer = Color(0xFF17171D),
      borderColor = Color(0xFF2A2A34),
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF29080F), Color(0xFF060608)),
      isFeatured = false,
    )

  val CrimsonNoir =
    MidnightGothic.copy(
      id = "crimson_noir",
      name = "Crimson Noir",
      tagline = "Velvet shadow & scarlet edge",
      description = "Film-noir darkness illuminated by deep scarlet borders & controls",
      accent = Color(0xFFFF2442),
      secondary = Color(0xFFFF7588),
      background = Color(0xFF090406),
      surface = Color(0xFF14090C),
      surfaceContainer = Color(0xFF1F0E13),
      gradientColors = listOf(Color(0xFF520A18), Color(0xFF090406)),
      isFeatured = false,
    )

  val Monochrome =
    NothingPhone.copy(
      id = "monochrome",
      name = "Monochrome",
      tagline = "Pure grayscale contrast",
      description = "Zero-color slate and pure white high-contrast minimalist aesthetic",
      accent = Color(0xFFFFFFFF),
      secondary = Color(0xFFB0B3BA),
      background = Color(0xFF0D0D0F),
      surface = Color(0xFF16161A),
      surfaceContainer = Color(0xFF212126),
      borderColor = Color(0xFF33333B),
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      gradientColors = listOf(Color(0xFF26262C), Color(0xFF0D0D0F)),
      isFeatured = false,
    )

  val IndustrialDark =
    NothingPhone.copy(
      id = "industrial_dark",
      name = "Industrial Dark",
      tagline = "Brushed steel & amber indicator",
      description = "Matte industrial charcoal with precision grid lines & safety-orange indicator",
      accent = Color(0xFFFF5C1C),
      secondary = Color(0xFF9EA5B0),
      background = Color(0xFF0C0D10),
      surface = Color(0xFF15171C),
      surfaceContainer = Color(0xFF1F222A),
      borderColor = Color(0xFF323642),
      defaultCornerRadius = 10f,
      gradientColors = listOf(Color(0xFF232730), Color(0xFF0C0D10)),
      isFeatured = false,
    )

  // Creative
  val RetroRadio =
    RadioStudio.copy(
      id = "retro_radio",
      name = "Retro Radio",
      tagline = "1970s hi-fi tuner deck",
      description = "Classic silver-and-amber radio receiver with circular frequency dial",
      accent = Color(0xFFE86B35),
      secondary = Color(0xFF3E6B89),
      isFeatured = false,
    )

  val VinylStudio =
    VyraThemePreset(
      id = "vinyl_studio",
      name = "Vinyl Studio",
      tagline = "Warm listening room & turntable",
      description = "Deep mahogany studio deck with spinning vinyl disc & warm copper glow",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.RADIO_STUDIO,
      animationPersonality = VyraAnimationPersonality.DIAL_ANALOG,
      isDark = true,
      accent = Color(0xFFE58A4E),
      secondary = Color(0xFFF3C19D),
      background = Color(0xFF120E0C),
      surface = Color(0xFF1C1613),
      surfaceContainer = Color(0xFF28201B),
      onSurface = Color(0xFFFAF2EB),
      borderColor = Color(0xFF42342C),
      defaultCornerRadius = 22f,
      defaultArtworkShape = VyraArtworkShape.VINYL,
      defaultCardStyle = VyraCardStyle.ELEVATED,
      defaultPlayerLayout = VyraPlayerLayout.VINYL_DISC,
      gradientColors = listOf(Color(0xFF3B2418), Color(0xFF120E0C)),
    )

  val Y2K =
    VyraThemePreset(
      id = "y2k",
      name = "Y2K",
      tagline = "2000s glossy pop & chrome",
      description = "Retro-2000s translucent gloss, bubble pills, icy cyan & hot magenta pop",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.PINK_AESTHETIC,
      animationPersonality = VyraAnimationPersonality.PARTICLE_FLOAT,
      isDark = false,
      accent = Color(0xFFFF3D9A),
      secondary = Color(0xFF38BDF8),
      background = Color(0xFFEBF5FF),
      surface = Color(0xFFFFFFFF),
      surfaceContainer = Color(0xFFDCEBFF),
      onSurface = Color(0xFF172038),
      borderColor = Color(0xFFA8D1FF),
      defaultCornerRadius = 26f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFF8ED6FF), Color(0xFFFFB8DE)),
    )

  val Sunset =
    Glassmorphism.copy(
      id = "sunset",
      name = "Sunset",
      tagline = "Amber horizon & twilight coral",
      description = "Warm dusk gradient sweeping from burnt coral to deep twilight plum",
      accent = Color(0xFFFF6E40),
      secondary = Color(0xFFFFB74D),
      background = Color(0xFF14080A),
      surface = Color(0xFF210E11),
      surfaceContainer = Color(0xFF30151A),
      borderColor = Color(0xFF66292E),
      gradientColors = listOf(Color(0xFF7D241E), Color(0xFF240F24)),
      isFeatured = false,
    )

  val Vaporwave =
    Glassmorphism.copy(
      id = "vaporwave",
      name = "Vaporwave",
      tagline = "Synth neon violet & aqua haze",
      description = "Retro-synth atmosphere with electric magenta, neon cyan & deep purple depth",
      accent = Color(0xFFFF4FD8),
      secondary = Color(0xFF00F0FF),
      background = Color(0xFF0F061E),
      surface = Color(0xFF1A0B33),
      surfaceContainer = Color(0xFF28114D),
      borderColor = Color(0xFF562596),
      gradientColors = listOf(Color(0xFF5A189A), Color(0xFF0F2C59)),
      isFeatured = false,
    )

  // === 3 CURATED MOCKUP-INSPIRED SIGNATURE PRESETS ===

  val VelvetPurple =
    VyraThemePreset(
      id = "vyra_velvet_purple",
      name = "VYRA Velvet Purple",
      tagline = "Glowing violet-indigo stage mood",
      description = "Rich purple-to-indigo gradient surfaces, circular artwork frame, and luminous violet controls.",
      category = VyraThemeCategory.FEATURED,
      designSystem = VyraDesignSystem.GLASSMORPHISM,
      animationPersonality = VyraAnimationPersonality.AURORA_FLOW,
      isDark = true,
      accent = Color(0xFF8B5CF6),
      secondary = Color(0xFFC084FC),
      background = Color(0xFF130B2E),
      surface = Color(0xFF1B1140),
      surfaceContainer = Color(0xFF281A59),
      onSurface = Color(0xFFF6F3FF),
      borderColor = Color(0x40C084FC),
      defaultCornerRadius = 24f,
      defaultArtworkShape = VyraArtworkShape.CIRCLE,
      defaultCardStyle = VyraCardStyle.GLASS,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF6D28D9), Color(0xFF2E1065), Color(0xFF0F0A24)),
      isFeatured = true,
    )

  val DeepRoseAmoled =
    VyraThemePreset(
      id = "vyra_deep_rose_amoled",
      name = "VYRA Deep Rose AMOLED",
      tagline = "Obsidian black with neon rose rims",
      description = "Minimalist true-black listening canvas accented by crisp rose-pink rings and clean circular icons.",
      category = VyraThemeCategory.DARK_ALTERNATIVE,
      designSystem = VyraDesignSystem.DARK_LUXURY,
      animationPersonality = VyraAnimationPersonality.GOTHIC_FADE,
      isDark = true,
      accent = Color(0xFFF43F5E),
      secondary = Color(0xFFEC4899),
      background = Color(0xFF050508),
      surface = Color(0xFF0D0D14),
      surfaceContainer = Color(0xFF161621),
      onSurface = Color(0xFFF8F8FC),
      borderColor = Color(0x33F43F5E),
      defaultCornerRadius = 20f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.BORDERED,
      defaultPlayerLayout = VyraPlayerLayout.CLASSIC,
      gradientColors = listOf(Color(0xFF1F0A16), Color(0xFF0A0A12), Color(0xFF050508)),
      isFeatured = true,
    )

  val SoftPeachLight =
    VyraThemePreset(
      id = "vyra_soft_peach_light",
      name = "VYRA Soft Peach Light",
      tagline = "Airy lavender-blush & warm orange",
      description = "Bright, serene pastel-lavender light canvas with soft peach cards and energetic sunset-orange highlights.",
      category = VyraThemeCategory.CREATIVE,
      designSystem = VyraDesignSystem.IPHONE,
      animationPersonality = VyraAnimationPersonality.SPRING_IOS,
      isDark = false,
      accent = Color(0xFFFF6A00),
      secondary = Color(0xFFFB923C),
      background = Color(0xFFF7EEFF),
      surface = Color(0xFFFDF9FF),
      surfaceContainer = Color(0xFFF6E3EE),
      onSurface = Color(0xFF1C1426),
      borderColor = Color(0x26FF6A00),
      defaultCornerRadius = 26f,
      defaultArtworkShape = VyraArtworkShape.ROUNDED,
      defaultCardStyle = VyraCardStyle.ELEVATED,
      defaultPlayerLayout = VyraPlayerLayout.IOS_CLEAN,
      gradientColors = listOf(Color(0xFFF5E6FF), Color(0xFFFDE7EC), Color(0xFFFFF4EA)),
      isFeatured = true,
    )

  val all: List<VyraThemePreset> =
    listOf(
      // Signature Mockup-Inspired Themes
      VelvetPurple,
      DeepRoseAmoled,
      SoftPeachLight,
      // 16 Main Systems
      RadioStudio,
      IphoneExperience,
      NothingPhone,
      HackerTerminal,
      CyberSecurity,
      BabyPinkDoll,
      BarbieDream,
      LavenderDream,
      DarkLuxury,
      Glassmorphism,
      RetroAnalog,
      Aurora,
      Ocean,
      CherryBlossom,
      MidnightGothic,
      MinimalWhite,
      // Additional Category Presets
      IphoneMinimal,
      IphoneGlass,
      IphoneDark,
      IphoneMusic,
      ModernLiquidGlass,
      HackerGreen,
      TerminalBlack,
      CyberBlue,
      MatrixDigital,
      TechMinimal,
      Dollcore,
      SoftGirl,
      PinkChrome,
      StrawberryMilk,
      RoseQuartz,
      PeachBlossom,
      PastelCandy,
      DarkAcademia,
      Gothic,
      MidnightBlack,
      CrimsonNoir,
      Monochrome,
      IndustrialDark,
      RetroRadio,
      VinylStudio,
      Y2K,
      Sunset,
      Vaporwave,
    )

  val ObsidianBlack = MidnightBlack

  fun findById(id: String): VyraThemePreset =
    when (id) {
      "obsidian_black" -> MidnightBlack
      "crimson_night" -> CrimsonNoir
      "midnight_blue" -> Ocean
      "graphite" -> IndustrialDark
      "dark_emerald" -> HackerTerminal
      "shadow_purple" -> Vaporwave
      "blush_pink" -> BabyPinkDoll
      "sakura_dream" -> CherryBlossom
      "lavender_mist" -> LavenderDream
      "soft_peach" -> PeachBlossom
      "cotton_candy" -> PastelCandy
      "pastel_sky" -> Y2K
      "vanilla_cream" -> RetroAnalog
      "dreamy_lilac" -> LavenderDream
      "champagne_gold" -> DarkLuxury
      "pearl_white" -> MinimalWhite
      "ivory" -> RetroAnalog
      "mocha" -> DarkAcademia
      "midnight_luxury" -> DarkLuxury
      "ocean_breeze" -> Ocean
      "neon_violet" -> Vaporwave
      "electric_blue" -> CyberBlue
      "sunset_glow" -> Sunset
      else -> all.find { it.id == id } ?: MidnightBlack
    }
}

fun VyraDesignSystem.defaultFontFamily(userBrandFont: FontFamily): FontFamily =
  when (this) {
    VyraDesignSystem.TERMINAL -> FontFamily.Monospace
    VyraDesignSystem.DARK_LUXURY -> FontFamily.Serif
    VyraDesignSystem.NOTHING -> NothingFonts.DotMatrix
    VyraDesignSystem.IPHONE -> FontFamily.Default
    else -> userBrandFont
  }

fun VyraThemePreset.toColorScheme(
  forceAmoled: Boolean = false,
  overrideAccent: Color? = null,
  forceDark: Boolean? = null,
): ColorScheme {
  val useDark = if (forceAmoled) true else (forceDark ?: isDark)
  val primaryColor = overrideAccent ?: accent
  val onPrimaryColor = if (primaryColor.luminance() > 0.45f) Color(0xFF0E0E10) else Color.White
  val bg =
    when {
      useDark && forceAmoled -> Color.Black
      useDark == isDark -> background
      useDark -> Color(0xFF0B0C10)
      else -> Color(0xFFF6F5FA)
    }
  val surf =
    when {
      useDark && forceAmoled -> Color.Black
      useDark == isDark -> surface
      useDark -> Color(0xFF13141B)
      else -> Color(0xFFFFFFFF)
    }
  val surfContainer =
    when {
      useDark && forceAmoled -> Color(0xFF0E0E10)
      useDark == isDark -> surfaceContainer
      useDark -> Color(0xFF1C1E28)
      else -> Color(0xFFEEEFF5)
    }
  val fg =
    when {
      useDark == isDark -> onSurface
      useDark -> Color(0xFFF3F4F8)
      else -> Color(0xFF161822)
    }
  val resolvedBorder = if (useDark == isDark) borderColor else Color.Transparent

  return if (useDark) {
    darkColorScheme(
      primary = primaryColor,
      onPrimary = onPrimaryColor,
      primaryContainer = primaryColor.copy(alpha = 0.22f),
      onPrimaryContainer = primaryColor,
      secondary = secondary,
      onSecondary = if (secondary.luminance() > 0.45f) Color(0xFF0E0E10) else Color.White,
      secondaryContainer = secondary.copy(alpha = 0.18f),
      onSecondaryContainer = secondary,
      tertiary = secondary,
      onTertiary = Color.White,
      background = bg,
      onBackground = fg,
      surface = surf,
      onSurface = fg,
      surfaceVariant = surfContainer,
      onSurfaceVariant = fg.copy(alpha = 0.72f),
      outline = if (resolvedBorder.alpha > 0f) resolvedBorder else fg.copy(alpha = 0.18f),
      outlineVariant = if (resolvedBorder.alpha > 0f) resolvedBorder.copy(alpha = 0.65f) else fg.copy(alpha = 0.10f),
    ).copy(
      surfaceContainerLowest = bg,
      surfaceContainerLow = surf,
      surfaceContainer = surfContainer,
      surfaceContainerHigh = Color(ColorUtils.blendARGB(surfContainer.toArgb(), Color.White.toArgb(), 0.06f)),
      surfaceContainerHighest = Color(ColorUtils.blendARGB(surfContainer.toArgb(), Color.White.toArgb(), 0.12f)),
    )
  } else {
    lightColorScheme(
      primary = primaryColor,
      onPrimary = onPrimaryColor,
      primaryContainer = primaryColor.copy(alpha = 0.15f),
      onPrimaryContainer = primaryColor,
      secondary = secondary,
      onSecondary = Color.White,
      secondaryContainer = secondary.copy(alpha = 0.16f),
      onSecondaryContainer = fg,
      tertiary = secondary,
      onTertiary = Color.White,
      background = bg,
      onBackground = fg,
      surface = surf,
      onSurface = fg,
      surfaceVariant = surfContainer,
      onSurfaceVariant = fg.copy(alpha = 0.68f),
      outline = if (resolvedBorder.alpha > 0f) resolvedBorder else fg.copy(alpha = 0.16f),
      outlineVariant = if (resolvedBorder.alpha > 0f) resolvedBorder.copy(alpha = 0.65f) else fg.copy(alpha = 0.09f),
    ).copy(
      surfaceContainerLowest = surf,
      surfaceContainerLow = bg,
      surfaceContainer = surfContainer,
      surfaceContainerHigh = Color(ColorUtils.blendARGB(surfContainer.toArgb(), Color.Black.toArgb(), 0.04f)),
      surfaceContainerHighest = Color(ColorUtils.blendARGB(surfContainer.toArgb(), Color.Black.toArgb(), 0.08f)),
    )
  }
}

/**
 * Centralized animation specification helper honoring enabled toggle, Reduced Motion,
 * Animation Level (Off / Subtle / Balanced / Expressive), and Animation Speed.
 */
object VyraMotion {
  fun colorDurationMs(state: VyraThemeRuntimeState): Int =
    if (!state.shouldAnimate) 0
    else (340f * state.animationLevel.durationFactor / state.animationSpeed).toInt().coerceIn(90, 720)

  fun navDurationMs(state: VyraThemeRuntimeState): Int =
    if (!state.shouldAnimate) 0
    else (360f * state.animationLevel.durationFactor / state.animationSpeed).toInt().coerceIn(120, 680)

  fun navSlideDivisor(state: VyraThemeRuntimeState): Int =
    if (!state.shouldAnimate) 0 else state.animationLevel.slideDivisor

  fun navScaleInitial(state: VyraThemeRuntimeState): Float =
    if (!state.shouldAnimate) 1f else (1f - state.animationLevel.scaleDelta).coerceIn(0.92f, 1f)

  fun pressScale(state: VyraThemeRuntimeState): Float =
    if (!state.shouldAnimate) 1f
    else when (state.animationLevel) {
      VyraAnimationLevel.OFF -> 1f
      VyraAnimationLevel.SUBTLE -> 0.985f
      VyraAnimationLevel.BALANCED -> 0.965f
      VyraAnimationLevel.EXPRESSIVE -> 0.94f
    }
}

/**
 * Cached dynamic color extraction engine for album artwork.
 * Ensures readable foreground contrast and smooth complementary palettes.
 */
object VyraDynamicColorEngine {
  private val colorCache = LruCache<String, List<Color>>(64)

  fun extractCached(key: String?, bitmap: Bitmap): List<Color> {
    if (!key.isNullOrBlank()) {
      colorCache.get(key)?.let { return it }
    }
    val palette = Palette.from(bitmap).maximumColorCount(16).generate()
    val primary =
      palette.vibrantSwatch?.rgb
        ?: palette.lightVibrantSwatch?.rgb
        ?: palette.dominantSwatch?.rgb
        ?: 0xFFE52038.toInt()
    val secondary =
      palette.mutedSwatch?.rgb
        ?: palette.darkVibrantSwatch?.rgb
        ?: ColorUtils.blendARGB(primary, 0xFF101014.toInt(), 0.45f)
    val result = listOf(Color(primary), Color(secondary))
    if (!key.isNullOrBlank()) {
      colorCache.put(key, result)
    }
    return result
  }
}
