package vyra.music.nikk21.utils

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class AppIconType(
  val value: Int,
  val aliasClassName: String,
) {
  DEFAULT(0, "vyra.music.nikk21.MainActivityAlias"),
  BLACK_GLASS(1, "vyra.music.nikk21.MainActivityVyraBlackGlass"),
  CHROME(2, "vyra.music.nikk21.MainActivityVyraChrome"),
  CRIMSON_WAVE(3, "vyra.music.nikk21.MainActivityVyraCrimsonWave"),
  MINIMAL_WHITE(4, "vyra.music.nikk21.MainActivityVyraMinimalWhite"),
  AMOLED(5, "vyra.music.nikk21.MainActivityVyraAmoled"),
  CYBER_RED(6, "vyra.music.nikk21.MainActivityVyraCyberRed"),
  HOLOGRAPHIC(7, "vyra.music.nikk21.MainActivityVyraHolographic"),
  LIQUID_GLASS(8, "vyra.music.nikk21.MainActivityVyraLiquidGlass"),
  AURORA(9, "vyra.music.nikk21.MainActivityVyraAurora"),
  PURPLE_DREAM(10, "vyra.music.nikk21.MainActivityVyraPurpleDream"),
  LAVENDER(11, "vyra.music.nikk21.MainActivityVyraLavender"),
  BLUSH_PINK(12, "vyra.music.nikk21.MainActivityVyraBlushPink"),
  SAKURA(13, "vyra.music.nikk21.MainActivityVyraSakura"),
  ROSE_GOLD(14, "vyra.music.nikk21.MainActivityVyraRoseGold"),
  PASTEL_PEACH(15, "vyra.music.nikk21.MainActivityVyraPastelPeach"),
  EMERALD(16, "vyra.music.nikk21.MainActivityVyraEmerald"),
  OCEAN_BLUE(17, "vyra.music.nikk21.MainActivityVyraOceanBlue"),
  MIDNIGHT(18, "vyra.music.nikk21.MainActivityVyraMidnight"),
  LUXURY_GOLD(19, "vyra.music.nikk21.MainActivityVyraLuxuryGold"),
  MONOCHROME(20, "vyra.music.nikk21.MainActivityVyraMonochrome"),
  GRADIENT(21, "vyra.music.nikk21.MainActivityVyraGradient"),
  CRYSTAL(22, "vyra.music.nikk21.MainActivityVyraCrystal"),
  SUNSET(23, "vyra.music.nikk21.MainActivityVyraSunset"),
  HERO_SENTINEL(24, "vyra.music.nikk21.MainActivityVyraHeroSentinel"),
  HERO_VANGUARD(25, "vyra.music.nikk21.MainActivityVyraHeroVanguard"),
  HEROINE_STAR(26, "vyra.music.nikk21.MainActivityVyraHeroineStar"),
  HEROINE_ORACLE(27, "vyra.music.nikk21.MainActivityVyraHeroineOracle"),
  CARTOON_CLOUD(28, "vyra.music.nikk21.MainActivityVyraCartoonCloud"),
  CARTOON_BOT(29, "vyra.music.nikk21.MainActivityVyraCartoonBot"),
  ANIME_RONIN(30, "vyra.music.nikk21.MainActivityVyraAnimeRonin"),
  ANIME_KITSUNE(31, "vyra.music.nikk21.MainActivityVyraAnimeKitsune"),
  PET_PUPPY(32, "vyra.music.nikk21.MainActivityVyraPetPuppy"),
  PET_KITTY(33, "vyra.music.nikk21.MainActivityVyraPetKitty"),
  NATURE_SUNFLOWER(34, "vyra.music.nikk21.MainActivityVyraNatureSunflower"),
  NATURE_BUTTERFLY(35, "vyra.music.nikk21.MainActivityVyraNatureButterfly"),
}

object IconUtils {
  fun setIcon(context: Context, iconType: AppIconType) {
    val pm = context.packageManager

    // Enable the target alias first so Android never briefly sees zero launcher activities
    val targetComponent = ComponentName(context, iconType.aliasClassName)
    pm.setComponentEnabledSetting(
      targetComponent,
      PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
      PackageManager.DONT_KILL_APP,
    )

    for (entry in AppIconType.entries) {
      if (entry == iconType) continue
      val component = ComponentName(context, entry.aliasClassName)
      pm.setComponentEnabledSetting(
        component,
        PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        PackageManager.DONT_KILL_APP,
      )
    }
  }

  fun getActiveIconType(context: Context): AppIconType {
    val pm = context.packageManager
    for (entry in AppIconType.entries) {
      val state = pm.getComponentEnabledSetting(ComponentName(context, entry.aliasClassName))
      if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
        return entry
      }
    }
    return AppIconType.DEFAULT
  }
}
