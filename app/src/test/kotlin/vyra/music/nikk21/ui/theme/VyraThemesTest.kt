package vyra.music.nikk21.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class VyraThemesTest {
  @Test
  fun allPresetsHaveUniqueIdsAndCoverAll8DesignSystems() {
    val presets = VyraThemePresets.all
    assertTrue("Expected at least 30 presets, found ${presets.size}", presets.size >= 30)
    assertEquals(presets.size, presets.map { it.id }.toSet().size)

    val representedSystems = presets.map { it.designSystem }.toSet()
    assertEquals(VyraDesignSystem.entries.toSet(), representedSystems)
  }

  @Test
  fun legacyAliasIdsResolveCleanly() {
    assertEquals(VyraThemePresets.MidnightBlack.id, VyraThemePresets.findById("obsidian_black").id)
    assertEquals(VyraThemePresets.RadioStudio.id, VyraThemePresets.findById("vyra_radio_studio").id)
    assertEquals(VyraThemePresets.BabyPinkDoll.id, VyraThemePresets.findById("blush_pink").id)
    assertEquals(VyraThemePresets.DarkLuxury.id, VyraThemePresets.findById("champagne_gold").id)
  }

  @Test
  fun toColorSchemeRespectsDarkLightAmoledAndCustomAccent() {
    val radioScheme = VyraThemePresets.RadioStudio.toColorScheme()
    assertFalse(VyraThemePresets.RadioStudio.isDark)
    assertNotEquals(Color.Black, radioScheme.background)

    val terminalScheme = VyraThemePresets.HackerTerminal.toColorScheme(forceAmoled = true)
    assertTrue(VyraThemePresets.HackerTerminal.isDark)
    assertEquals(Color.Black, terminalScheme.background)

    val overrideColor = Color(0xFF00AAFF)
    val accentedScheme = VyraThemePresets.DarkLuxury.toColorScheme(overrideAccent = overrideColor)
    assertEquals(overrideColor, accentedScheme.primary)
  }

  @Test
  fun runtimeStateResolvesInterfaceOverridesCorrectly() {
    val radioState = VyraThemeRuntimeState(preset = VyraThemePresets.RadioStudio)
    assertEquals(VyraDesignSystem.RADIO_STUDIO, radioState.designSystem)
    assertEquals(VyraPlayerLayout.RADIO_DIAL, radioState.effectivePlayerLayout)
    assertTrue(radioState.isRadioStudio)

    val iosOverride =
      VyraThemeRuntimeState(
        preset = VyraThemePresets.MidnightBlack,
        interfaceMode = VyraInterfaceMode.IOS,
      )
    assertEquals(VyraDesignSystem.IPHONE, iosOverride.designSystem)
    assertTrue(iosOverride.isIosMode)

    val customPlayer =
      VyraThemeRuntimeState(
        preset = VyraThemePresets.BabyPinkDoll,
        playerLayoutOverride = VyraPlayerLayout.VINYL_DISC,
      )
    assertEquals(VyraPlayerLayout.VINYL_DISC, customPlayer.effectivePlayerLayout)
  }

  @Test
  fun newMockupInspiredPresetsAndOfficialAccentsAreConfigured() {
    val presetIds = VyraThemePresets.all.map { it.id }.toSet()
    assertTrue(presetIds.contains(VyraThemePresets.VelvetPurple.id))
    assertTrue(presetIds.contains(VyraThemePresets.DeepRoseAmoled.id))
    assertTrue(presetIds.contains(VyraThemePresets.SoftPeachLight.id))
    assertTrue(VyraThemePresets.VelvetPurple.isDark)
    assertTrue(VyraThemePresets.DeepRoseAmoled.isDark)
    assertFalse(VyraThemePresets.SoftPeachLight.isDark)

    assertEquals(8, VyraOfficialAccents.size)
    assertEquals(8, VyraOfficialAccents.map { it.id }.toSet().size)
    assertEquals(
      listOf(
        "VYRA Purple",
        "Electric Blue",
        "Neon Green",
        "Sunset Orange",
        "Rose Pink",
        "Crimson Red",
        "Cyan",
        "Gold",
      ),
      VyraOfficialAccents.map { it.label },
    )
  }

  @Test
  fun toColorSchemeSupportsForceDarkLightAndAmoledOnAnyPreset() {
    val radioAmoled = VyraThemePresets.RadioStudio.toColorScheme(forceAmoled = true, forceDark = true)
    assertEquals(Color.Black, radioAmoled.background)
    assertEquals(VyraThemePresets.RadioStudio.accent, radioAmoled.primary)

    val midnightLight = VyraThemePresets.MidnightBlack.toColorScheme(forceDark = false)
    assertNotEquals(Color.Black, midnightLight.background)
    assertTrue(midnightLight.background.red > 0.85f)
    assertEquals(VyraThemePresets.MidnightBlack.accent, midnightLight.primary)
  }

  @Test
  fun vyraMotionHonorsOffReducedMotionAndAnimationLevels() {
    val offState = VyraThemeRuntimeState(animationLevel = VyraAnimationLevel.OFF)
    assertFalse(offState.shouldAnimate)
    assertEquals(0, VyraMotion.colorDurationMs(offState))
    assertEquals(0, VyraMotion.navDurationMs(offState))
    assertEquals(0, VyraMotion.navSlideDivisor(offState))
    assertEquals(1f, VyraMotion.navScaleInitial(offState), 0.0001f)
    assertEquals(1f, VyraMotion.pressScale(offState), 0.0001f)

    val reducedState =
      VyraThemeRuntimeState(animationLevel = VyraAnimationLevel.EXPRESSIVE, reducedMotion = true)
    assertFalse(reducedState.shouldAnimate)
    assertEquals(0, VyraMotion.navDurationMs(reducedState))

    val disabledState =
      VyraThemeRuntimeState(animationLevel = VyraAnimationLevel.BALANCED, animationsEnabled = false)
    assertFalse(disabledState.shouldAnimate)
    assertEquals(0, VyraMotion.colorDurationMs(disabledState))

    val subtle = VyraThemeRuntimeState(animationLevel = VyraAnimationLevel.SUBTLE)
    val balanced = VyraThemeRuntimeState(animationLevel = VyraAnimationLevel.BALANCED)
    val expressive = VyraThemeRuntimeState(animationLevel = VyraAnimationLevel.EXPRESSIVE)
    assertTrue(VyraMotion.navDurationMs(subtle) < VyraMotion.navDurationMs(balanced))
    assertTrue(VyraMotion.navDurationMs(balanced) < VyraMotion.navDurationMs(expressive))
    assertTrue(VyraMotion.pressScale(subtle) > VyraMotion.pressScale(balanced))
    assertTrue(VyraMotion.pressScale(balanced) > VyraMotion.pressScale(expressive))
  }
}
