package vyra.music.nikk21.musicflow

import androidx.datastore.preferences.core.Preferences
import vyra.music.nikk21.constants.CanvasThumbnailAnimationKey
import vyra.music.nikk21.constants.DataSaverEnabledKey
import vyra.music.nikk21.constants.MusicFlowAnimatedBackgroundKey
import vyra.music.nikk21.constants.MusicFlowAutoNextKey
import vyra.music.nikk21.constants.MusicFlowAutoplayKey
import vyra.music.nikk21.constants.MusicFlowCellularPrefetchKey
import vyra.music.nikk21.constants.MusicFlowEnabledKey
import vyra.music.nikk21.constants.MusicFlowHideRecentKey
import vyra.music.nikk21.constants.MusicFlowLyricsKey

data class MusicFlowPreferences(
  val enabled: Boolean = true,
  val autoplay: Boolean = true,
  val autoNext: Boolean = true,
  val animatedBackground: Boolean = false,
  val lyrics: Boolean = true,
  val cellularPrefetch: Boolean = true,
  val hideRecent: Boolean = true,
  val dataSaver: Boolean = false,
) {
  companion object {
    fun from(preferences: Preferences) =
      MusicFlowPreferences(
        enabled = preferences[MusicFlowEnabledKey] ?: true,
        autoplay = preferences[MusicFlowAutoplayKey] ?: true,
        autoNext = preferences[MusicFlowAutoNextKey] ?: true,
        animatedBackground =
          preferences[MusicFlowAnimatedBackgroundKey]
            ?: preferences[CanvasThumbnailAnimationKey]
            ?: false,
        lyrics = preferences[MusicFlowLyricsKey] ?: true,
        cellularPrefetch = preferences[MusicFlowCellularPrefetchKey] ?: true,
        hideRecent = preferences[MusicFlowHideRecentKey] ?: true,
        dataSaver = preferences[DataSaverEnabledKey] ?: false,
      )
  }
}
