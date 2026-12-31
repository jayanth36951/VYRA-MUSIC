package vyra.music.nikk21.ui.screens.library

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import vyra.music.nikk21.constants.SpotifySpDcKey
import vyra.music.nikk21.spotify.Spotify
import vyra.music.nikk21.spotify.models.SpotifyPlaylist
import vyra.music.nikk21.spotifyimport.SpotifyImportRepository
import vyra.music.nikk21.utils.dataStore
import vyra.music.nikk21.utils.reportException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean

data class SpotifyLibraryUiState(
  val isAuthenticated: Boolean = false,
  val accountName: String? = null,
  val avatarUrl: String? = null,
  val playlists: List<SpotifyPlaylist> = emptyList(),
  val likedSongsCount: Int? = null,
  val isLoading: Boolean = false,
  val error: String? = null,
)

@HiltViewModel
class LibrarySpotifyViewModel
@Inject
constructor(
  @ApplicationContext private val context: Context,
  private val spotifyImportRepository: SpotifyImportRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(SpotifyLibraryUiState(isLoading = true))
  val uiState: StateFlow<SpotifyLibraryUiState> = _uiState.asStateFlow()
  private val isFetchInFlight = AtomicBoolean(false)

  init {
    viewModelScope.launch {
      context.dataStore.data
        .map { prefs -> prefs[SpotifySpDcKey].orEmpty() }
        .distinctUntilChanged()
        .collect {
          loadLibrary()
        }
    }
  }

  fun refresh() {
    loadLibrary(forceRefresh = true)
  }

  fun loadLibrary(forceRefresh: Boolean = false) {
    if (!forceRefresh && isFetchInFlight.get()) return
    viewModelScope.launch {
      fetchLibrary()
    }
  }

  suspend fun refreshAndAwait(): Boolean = fetchLibrary()

  private suspend fun fetchLibrary(): Boolean =
    withContext(Dispatchers.IO) {
      if (!isFetchInFlight.compareAndSet(false, true)) {
        return@withContext false
      }
      _uiState.update { it.copy(isLoading = true, error = null) }
      try {
        val result =
          withTimeoutOrNull(FETCH_TIMEOUT_MS) {
            val session = spotifyImportRepository.restoreSession()
            if (!session.isAuthenticated) {
              _uiState.update {
                it.copy(
                  isAuthenticated = false,
                  accountName = null,
                  avatarUrl = null,
                  playlists = emptyList(),
                  likedSongsCount = null,
                )
              }
              return@withTimeoutOrNull false
            }

            // Fetch liked songs count
            val likedResult = runCatching {
              Spotify.likedSongs(limit = 1, offset = 0).getOrNull()?.total
            }
            val likedCount = likedResult.getOrNull()

            // Fetch user playlists
            val playlists = Spotify.myPlaylists(limit = 50, offset = 0).getOrThrow().items

            _uiState.update {
              it.copy(
                isAuthenticated = true,
                accountName = session.accountName,
                avatarUrl = session.accountAvatarUrl,
                playlists = playlists,
                likedSongsCount = likedCount ?: it.likedSongsCount,
                error = null,
              )
            }
            true
          }
        if (result == null) {
          _uiState.update { it.copy(error = "Spotify refresh timed out. Please try again.") }
          false
        } else {
          result
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        reportException(e)
        _uiState.update {
          it.copy(
            error = e.message ?: "Failed to load Spotify library",
          )
        }
        false
      } finally {
        isFetchInFlight.set(false)
        _uiState.update { it.copy(isLoading = false) }
      }
    }

  private companion object {
    const val FETCH_TIMEOUT_MS = 20_000L
  }
}
