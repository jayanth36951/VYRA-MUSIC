package vyra.music.nikk21.models

import com.music.innertube.models.YTItem
import vyra.music.nikk21.db.entities.LocalItem

data class SimilarRecommendation(
  val title: LocalItem,
  val items: List<YTItem>,
)
