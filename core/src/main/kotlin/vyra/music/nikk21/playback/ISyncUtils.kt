package vyra.music.nikk21.playback

import vyra.music.nikk21.db.entities.SongEntity

interface ISyncUtils {
  fun likeSong(song: SongEntity)
}
