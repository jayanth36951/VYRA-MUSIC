package vyra.music.nikk21.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.music.innertube.YouTube
import com.music.innertube.models.SongItem
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalTime
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import vyra.music.nikk21.ai.AiPlaylistGenerator
import vyra.music.nikk21.api.OpenRouterService
import vyra.music.nikk21.constants.AiProviderKey
import vyra.music.nikk21.constants.OpenRouterApiKey
import vyra.music.nikk21.constants.OpenRouterBaseUrlKey
import vyra.music.nikk21.db.MusicDatabase
import vyra.music.nikk21.db.daos.RecommendationExclusionDao
import vyra.music.nikk21.db.entities.Artist
import vyra.music.nikk21.db.entities.Song
import vyra.music.nikk21.generate.LocalTasteEngine
import vyra.music.nikk21.utils.dataStore
import vyra.music.nikk21.utils.get
import vyra.music.nikk21.utils.reportException

data class AiRecommendedTrack(
  val song: Song,
  val reason: String,
  val section: String,
)

data class MusicDnaArtistStat(
  val artist: Artist,
  val playCount: Int,
  val share: Float,
)

data class MusicDnaTimeBucket(
  val label: String,
  val count: Int,
  val fraction: Float,
)

data class MusicDnaState(
  val totalSongsPlayed: Int = 0,
  val totalPlayMinutes: Long = 0L,
  val uniqueArtistsCount: Int = 0,
  val likedSongsCount: Int = 0,
  val diversityScore: Int = 0,
  val topArtists: List<MusicDnaArtistStat> = emptyList(),
  val topSongs: List<Song> = emptyList(),
  val recentArtists: List<Artist> = emptyList(),
  val timeBuckets: List<MusicDnaTimeBucket> = emptyList(),
  val exclusionsCount: Int = 0,
  val dominantTimeLabel: String = "Evening",
)

data class AiAssistantMessage(
  val id: String = UUID.randomUUID().toString(),
  val isUser: Boolean,
  val text: String,
  val tracks: List<SongItem> = emptyList(),
  val timestampMs: Long = System.currentTimeMillis(),
)

data class VyraAiHubUiState(
  val isLoading: Boolean = false,
  val error: String? = null,
  val providerName: String = "OpenRouter",
  val isProviderConfigured: Boolean = false,
  val recommendedTracks: List<AiRecommendedTrack> = emptyList(),
  val historyTracks: List<AiRecommendedTrack> = emptyList(),
  val favouriteSimilarTracks: List<AiRecommendedTrack> = emptyList(),
  val dna: MusicDnaState = MusicDnaState(),
  val isGeneratingTaste: Boolean = false,
  val tasteGenerationLog: String? = null,
  val tasteGenerationError: String? = null,
  val isAssistantBusy: Boolean = false,
  val includeHistoryInAssistant: Boolean = false,
  val assistantMessages: List<AiAssistantMessage> =
    listOf(
      AiAssistantMessage(
        isUser = false,
        text =
          "Ask me to find tracks by mood, language, or activity. I search real music catalogs directly, and you can connect an AI provider in Settings for deeper prompts.",
      ),
    ),
)

@HiltViewModel
class VyraAiHubViewModel
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val database: MusicDatabase,
  private val localTasteEngine: LocalTasteEngine,
  private val recommendationExclusionDao: RecommendationExclusionDao,
) : ViewModel() {

  private val _uiState = MutableStateFlow(VyraAiHubUiState(isLoading = true))
  val uiState: StateFlow<VyraAiHubUiState> = _uiState.asStateFlow()

  init {
    refreshAll()
  }

  fun refreshAll() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, error = null) }
      try {
        withTimeoutOrNull(20_000L) {
          loadProviderStatus()
          loadRecommendationsAndDna()
        } ?: _uiState.update { it.copy(error = "Refresh timed out. Try again.") }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        reportException(e)
        _uiState.update { it.copy(error = e.message ?: "Unable to load AI Hub data") }
      } finally {
        _uiState.update { it.copy(isLoading = false) }
      }
    }
  }

  fun refreshProviderStatus() {
    viewModelScope.launch { loadProviderStatus() }
  }

  private suspend fun loadProviderStatus() {
    val provider = context.dataStore.get(AiProviderKey, "OpenRouter")
    val apiKey = context.dataStore.get(OpenRouterApiKey, "")
    val baseUrl =
      context.dataStore.get(
        OpenRouterBaseUrlKey,
        "https://openrouter.ai/api/v1/chat/completions",
      )
    val configured =
      apiKey.isNotBlank() &&
        (provider != "Custom" || baseUrl.isNotBlank()) &&
        OpenRouterService.isUrlSafe(baseUrl)
    _uiState.update {
      it.copy(
        providerName = provider,
        isProviderConfigured = configured,
      )
    }
  }

  private suspend fun loadRecommendationsAndDna() =
    withContext(Dispatchers.IO) {
      val topSongs = database.topSongs(limit = 30).firstOrNull().orEmpty()
      val recentSongs = database.recentlyPlayedSongs(limit = 30).firstOrNull().orEmpty()
      val likedSongs = database.likedSongsByRowIdAsc().firstOrNull().orEmpty()
      val allArtists = database.allArtistsByPlayTime().firstOrNull().orEmpty()
      val events = database.events().firstOrNull().orEmpty()
      val exclusionsCount = recommendationExclusionDao.count()

      val timeBucketCounts = mutableMapOf(
        "Morning" to 0,
        "Afternoon" to 0,
        "Evening" to 0,
        "Late Night" to 0,
      )
      val artistCounts = mutableMapOf<String, Int>()
      val artistById = mutableMapOf<String, Artist>()

      for (entry in events) {
        val hour = entry.event.timestamp.hour
        val bucket =
          when (hour) {
            in 5..11 -> "Morning"
            in 12..16 -> "Afternoon"
            in 17..21 -> "Evening"
            else -> "Late Night"
          }
        timeBucketCounts[bucket] = (timeBucketCounts[bucket] ?: 0) + 1
        entry.song.artists.forEach { artist ->
          artistCounts[artist.id] = (artistCounts[artist.id] ?: 0) + 1
        }
      }
      for (artist in allArtists) {
        artistById[artist.id] = artist
      }

      val maxBucket = timeBucketCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
      val timeBuckets =
        listOf("Morning", "Afternoon", "Evening", "Late Night").map { label ->
          val count = timeBucketCounts[label] ?: 0
          MusicDnaTimeBucket(label = label, count = count, fraction = count.toFloat() / maxBucket)
        }
      val dominantTime = timeBuckets.maxByOrNull { it.count }?.label ?: currentGreetingBucket()

      val totalPlays = events.size.coerceAtLeast(topSongs.size)
      val totalPlayMs = topSongs.sumOf { it.song.totalPlayTime }
      val uniqueArtists = allArtists.size.coerceAtLeast(artistCounts.keys.size)
      val diversityScore =
        if (totalPlays == 0) 0
        else ((uniqueArtists.toFloat() / totalPlays.toFloat()) * 100f).toInt().coerceIn(0, 100)

      val topArtistsSorted =
        artistCounts.entries
          .sortedByDescending { it.value }
          .mapNotNull { (id, count) ->
            val artist = artistById[id] ?: return@mapNotNull null
            val share = if (events.isEmpty()) 0f else count.toFloat() / events.size.toFloat()
            MusicDnaArtistStat(artist = artist, playCount = count, share = share)
          }
          .take(6)
          .ifEmpty {
            allArtists.take(6).mapIndexed { idx, artist ->
              MusicDnaArtistStat(
                artist = artist,
                playCount = 0,
                share = (6 - idx) / 21f,
              )
            }
          }

      val recentArtistIds =
        recentSongs
          .flatMap { it.artists }
          .map { it.id }
          .distinct()
          .take(8)
      val recentArtists = recentArtistIds.mapNotNull { artistById[it] }

      val topArtistName =
        topArtistsSorted.firstOrNull()?.artist?.artist?.name
          ?: topSongs.firstOrNull()?.artists?.firstOrNull()?.name

      val recommendedTracks =
        topSongs
          .take(10)
          .map { song ->
            val primaryArtist = song.artists.firstOrNull()?.name
            val reason =
              when {
                primaryArtist != null && primaryArtist == topArtistName ->
                  "Because you listen to $primaryArtist."
                else -> "Top match for your $dominantTime vibe."
              }
            AiRecommendedTrack(
              song = song,
              reason = reason,
              section = "Recommended for You",
            )
          }

      val historyTracks =
        recentSongs
          .distinctBy { it.song.id }
          .take(10)
          .map { song ->
            AiRecommendedTrack(
              song = song,
              reason = "Based on your recent listening history.",
              section = "Listening History",
            )
          }

      val favTracks =
        likedSongs
          .shuffled()
          .take(10)
          .map { song ->
            val artist = song.artists.firstOrNull()?.name
            AiRecommendedTrack(
              song = song,
              reason =
                if (artist != null) "From your favourites · $artist."
                else "Similar to songs in your favourites.",
              section = "Favourites",
            )
          }

      _uiState.update {
        it.copy(
          recommendedTracks = recommendedTracks,
          historyTracks = historyTracks,
          favouriteSimilarTracks = favTracks,
          dna =
            MusicDnaState(
              totalSongsPlayed = totalPlays,
              totalPlayMinutes = totalPlayMs / 60_000L,
              uniqueArtistsCount = uniqueArtists,
              likedSongsCount = likedSongs.size,
              diversityScore = diversityScore,
              topArtists = topArtistsSorted,
              topSongs = topSongs.take(8),
              recentArtists = recentArtists,
              timeBuckets = timeBuckets,
              exclusionsCount = exclusionsCount,
              dominantTimeLabel = dominantTime,
            ),
        )
      }
    }

  private fun currentGreetingBucket(): String =
    when (LocalTime.now().hour) {
      in 5..11 -> "Morning"
      in 12..16 -> "Afternoon"
      in 17..21 -> "Evening"
      else -> "Late Night"
    }

  fun toggleLike(song: Song) {
    viewModelScope.launch(Dispatchers.IO) {
      database.query { update(song.song.toggleLike()) }
      loadRecommendationsAndDna()
    }
  }

  fun clearRecommendationExclusions() {
    viewModelScope.launch(Dispatchers.IO) {
      recommendationExclusionDao.clear()
      loadRecommendationsAndDna()
    }
  }

  fun generateTastePlaylist(
    moods: Set<String>,
    genres: Set<String>,
    styles: Set<String>,
    songCount: Int,
    discoveryRatio: Float,
    useAiProviderIfAvailable: Boolean,
    onPlaylistCreated: (String) -> Unit,
  ) {
    if (_uiState.value.isGeneratingTaste) return
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isGeneratingTaste = true,
          tasteGenerationError = null,
          tasteGenerationLog = "Preparing your personalized playlist...",
        )
      }
      try {
        val state = _uiState.value
        val promptParts = buildList {
          if (moods.isNotEmpty()) add("Moods: ${moods.joinToString(", ")}")
          if (genres.isNotEmpty()) add("Genres/Languages: ${genres.joinToString(", ")}")
          if (styles.isNotEmpty()) add("Listening style: ${styles.joinToString(", ")}")
          val discoveryLabel =
            when {
              discoveryRatio < 0.35f -> "mostly familiar favourites"
              discoveryRatio > 0.65f -> "mostly new discoveries"
              else -> "a balanced mix of familiar tracks and new discoveries"
            }
          add("Selection bias: $discoveryLabel")
        }

        val createdId: String? =
          if (useAiProviderIfAvailable && state.isProviderConfigured && promptParts.isNotEmpty()) {
            _uiState.update { it.copy(tasteGenerationLog = "Connecting to ${state.providerName}...") }
            AiPlaylistGenerator.generatePlaylist(
              context = context,
              userPrompt = promptParts.joinToString(". "),
              numberOfSongs = songCount,
              weatherInfo = null,
              onLog = { log -> _uiState.update { it.copy(tasteGenerationLog = log) } },
            )
          } else {
            _uiState.update {
              it.copy(tasteGenerationLog = "Analyzing local listening history & taste...")
            }
            val result = localTasteEngine.generate(count = songCount)
            result.getOrElse { err ->
              _uiState.update {
                it.copy(
                  tasteGenerationError =
                    err.message ?: "Not enough listening history yet. Play a few songs first!",
                )
              }
              null
            }
          }

        if (createdId != null) {
          _uiState.update { it.copy(tasteGenerationLog = "Playlist created!") }
          onPlaylistCreated(createdId)
        } else if (_uiState.value.tasteGenerationError == null) {
          _uiState.update {
            it.copy(
              tasteGenerationError =
                "Could not generate playlist. Check your connection or AI provider settings.",
            )
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        reportException(e)
        _uiState.update {
          it.copy(tasteGenerationError = e.message ?: "Failed to generate playlist")
        }
      } finally {
        _uiState.update { it.copy(isGeneratingTaste = false) }
      }
    }
  }

  fun setIncludeHistoryInAssistant(include: Boolean) {
    _uiState.update { it.copy(includeHistoryInAssistant = include) }
  }

  fun clearAssistantConversation() {
    _uiState.update {
      it.copy(
        assistantMessages =
          listOf(
            AiAssistantMessage(
              isUser = false,
              text =
                "Conversation cleared. Ask for a mood, language, genre, or artist and I'll find real tracks for you.",
            ),
          ),
      )
    }
  }

  fun sendAssistantPrompt(rawPrompt: String) {
    val prompt = rawPrompt.trim()
    if (prompt.isEmpty() || _uiState.value.isAssistantBusy) return

    val userMessage = AiAssistantMessage(isUser = true, text = prompt)
    _uiState.update {
      it.copy(
        isAssistantBusy = true,
        assistantMessages = it.assistantMessages + userMessage,
      )
    }

    viewModelScope.launch {
      try {
        val topArtist =
          if (_uiState.value.includeHistoryInAssistant) {
            _uiState.value.dna.topArtists.firstOrNull()?.artist?.artist?.name
          } else null

        val searchQuery = buildSearchQuery(prompt, topArtist)
        val tracks =
          withContext(Dispatchers.IO) {
            withTimeoutOrNull(15_000L) {
              YouTube.search(searchQuery, YouTube.SearchFilter.FILTER_SONG)
                .getOrNull()
                ?.items
                .orEmpty()
                .filterIsInstance<SongItem>()
                .take(8)
            }.orEmpty()
          }

        val replyText =
          if (tracks.isNotEmpty()) {
            val contextNote =
              if (topArtist != null && prompt.contains("top artist", ignoreCase = true)) {
                " based on your top artist ($topArtist)"
              } else ""
            "Here are ${tracks.size} tracks for \"$searchQuery\"$contextNote. Tap any song to play or queue."
          } else {
            "I couldn't find matching songs for \"$searchQuery\" right now. Try another mood, genre, or artist."
          }

        val assistantReply =
          AiAssistantMessage(
            isUser = false,
            text = replyText,
            tracks = tracks,
          )
        _uiState.update {
          it.copy(assistantMessages = it.assistantMessages + assistantReply)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        reportException(e)
        _uiState.update {
          it.copy(
            assistantMessages =
              it.assistantMessages +
                AiAssistantMessage(
                  isUser = false,
                  text = "Search failed: ${e.message ?: "check your network connection"}",
                ),
          )
        }
      } finally {
        _uiState.update { it.copy(isAssistantBusy = false) }
      }
    }
  }

  private fun buildSearchQuery(prompt: String, topArtist: String?): String {
    val lowered = prompt.lowercase()
    if (lowered.contains("top artist") && !topArtist.isNullOrBlank()) {
      return "$topArtist best songs"
    }
    return prompt
      .replace(Regex("^(play|find|recommend|suggest|give me|create)\\s+", RegexOption.IGNORE_CASE), "")
      .replace(Regex("\\b(please|songs?|music|tracks?|playlist)\\b", RegexOption.IGNORE_CASE), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
      .ifBlank { prompt }
  }
}
