package vyra.music.nikk21.ui.screens.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vyra.music.R
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.constants.ChipSortTypeKey
import vyra.music.nikk21.constants.LibraryFilter
import vyra.music.nikk21.ui.component.CreateAiPlaylistDialog
import vyra.music.nikk21.ui.component.CreateFromTasteDialog
import vyra.music.nikk21.ui.component.CreatePlaylistDialog
import vyra.music.nikk21.ui.component.TextFieldDialog
import vyra.music.nikk21.ui.component.VyraThemedCard
import vyra.music.nikk21.ui.screens.Screens
import vyra.music.nikk21.ui.theme.LocalVyraThemeState
import vyra.music.nikk21.ui.theme.NothingTextStyles
import vyra.music.nikk21.ui.theme.isNothingTheme
import vyra.music.nikk21.ui.theme.nothing
import vyra.music.nikk21.utils.onlinePlaylistIdFromUrl
import vyra.music.nikk21.utils.onlinePlaylistRoute
import vyra.music.nikk21.utils.rememberEnumPreference

private val SpotifyGreen = Color(0xFF1DB954)
private val ElectricCyan = Color(0xFF22D3EE)
private val DeepElectricBlue = Color(0xFF0EA5E9)

private enum class LibraryDestination {
  HOME,
  LOCAL_MUSIC,
  SPOTIFY,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(navController: NavController) {
  var filterType by rememberEnumPreference(ChipSortTypeKey, LibraryFilter.LIBRARY)
  var destination by rememberSaveable {
    mutableStateOf(
      when (filterType) {
        LibraryFilter.SPOTIFY -> LibraryDestination.SPOTIFY
        LibraryFilter.LIBRARY -> LibraryDestination.HOME
        else -> LibraryDestination.LOCAL_MUSIC
      },
    )
  }

  // Keep legacy SPOTIFY chip fallback mapped cleanly to independent Spotify destination
  LaunchedEffect(filterType) {
    if (filterType == LibraryFilter.SPOTIFY) {
      destination = LibraryDestination.SPOTIFY
      filterType = LibraryFilter.LIBRARY
    }
  }

  var showFabMenu by remember { mutableStateOf(false) }
  var showImportMenu by remember { mutableStateOf(false) }
  var showYoutubeImportDialog by remember { mutableStateOf(false) }
  var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
  var showAiChoiceSheet by rememberSaveable { mutableStateOf(false) }
  var showTasteGenerationDialog by rememberSaveable { mutableStateOf(false) }
  var showAiPlaylistDialog by rememberSaveable { mutableStateOf(false) }

  val context = LocalContext.current
  val vyra = LocalVyraThemeState.current
  val isNothing = MaterialTheme.isNothingTheme
  val nothingTokens = MaterialTheme.nothing
  val colors = MaterialTheme.colorScheme
  val density = LocalDensity.current
  val layoutDirection = LocalLayoutDirection.current
  val currentInsets = LocalPlayerAwareWindowInsets.current
  val topPadding = with(density) { currentInsets.getTop(density).toDp() }
  val bottomPadding = with(density) { currentInsets.getBottom(density).toDp() }

  val fabPadding = 92.dp
  val contentInsets =
    remember(currentInsets, density, layoutDirection) {
      object : WindowInsets {
        override fun getLeft(density: Density, layoutDirection: LayoutDirection) =
          currentInsets.getLeft(density, layoutDirection)

        override fun getTop(density: Density) = 0

        override fun getRight(density: Density, layoutDirection: LayoutDirection) =
          currentInsets.getRight(density, layoutDirection)

        override fun getBottom(density: Density) =
          currentInsets.getBottom(density) + with(density) { fabPadding.roundToPx() }
      }
    }

  val localEffectiveFilter =
    if (filterType == LibraryFilter.SPOTIFY) LibraryFilter.LIBRARY else filterType

  BackHandler(enabled = destination != LibraryDestination.HOME || localEffectiveFilter != LibraryFilter.LIBRARY) {
    when {
      destination == LibraryDestination.LOCAL_MUSIC && localEffectiveFilter != LibraryFilter.LIBRARY ->
        filterType = LibraryFilter.LIBRARY
      else -> {
        filterType = LibraryFilter.LIBRARY
        destination = LibraryDestination.HOME
      }
    }
  }

  val localCategoryChips =
    @Composable {
      val scroll = rememberScrollState()
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(scroll)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val items =
          listOf(
            Triple("Overview", LibraryFilter.LIBRARY, Icons.Rounded.LibraryMusic),
            Triple("Playlists", LibraryFilter.PLAYLISTS, Icons.Rounded.PlaylistAdd),
            Triple("Songs", LibraryFilter.SONGS, Icons.Rounded.GraphicEq),
            Triple("Albums", LibraryFilter.ALBUMS, Icons.Rounded.LibraryMusic),
            Triple("Artists", LibraryFilter.ARTISTS, Icons.Rounded.AccountCircle),
            Triple("Folders", LibraryFilter.LOCAL, Icons.Rounded.Folder),
          )
        items.forEach { (label, targetFilter, icon) ->
          val selected = localEffectiveFilter == targetFilter
          Surface(
            shape = CircleShape,
            color =
              when {
                selected && isNothing -> nothingTokens.textPrimary
                selected -> colors.primary
                isNothing -> nothingTokens.surface1
                else -> colors.surfaceContainerHigh.copy(alpha = 0.72f)
              },
            border =
              BorderStroke(
                width = 1.dp,
                color =
                  when {
                    selected -> Color.Transparent
                    isNothing -> nothingTokens.border
                    else -> colors.outlineVariant.copy(alpha = 0.25f)
                  },
              ),
            modifier =
              Modifier.clip(CircleShape).clickable {
                filterType = targetFilter
              },
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint =
                  when {
                    selected && isNothing -> nothingTokens.canvas
                    selected -> colors.onPrimary
                    else -> colors.onSurfaceVariant
                  },
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = if (isNothing) label.uppercase() else label,
                style =
                  if (isNothing) NothingTextStyles.monoBadge
                  else MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color =
                  when {
                    selected && isNothing -> nothingTokens.canvas
                    selected -> colors.onPrimary
                    else -> colors.onSurface
                  },
                maxLines = 1,
              )
            }
          }
        }
        // Genres pill routes directly to real Mood & Genres screen
        Surface(
          shape = CircleShape,
          color = if (isNothing) nothingTokens.surface1 else colors.surfaceContainerHigh.copy(alpha = 0.72f),
          border =
            BorderStroke(
              width = 1.dp,
              color = if (isNothing) nothingTokens.border else colors.outlineVariant.copy(alpha = 0.25f),
            ),
          modifier = Modifier.clip(CircleShape).clickable { navController.navigate("mood_and_genres") },
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Category,
              contentDescription = null,
              tint = colors.onSurfaceVariant,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = if (isNothing) "GENRES" else "Genres",
              style = if (isNothing) NothingTextStyles.monoBadge else MaterialTheme.typography.labelLarge,
              color = colors.onSurface,
              maxLines = 1,
            )
          }
        }
      }
    }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .then(if (isNothing) Modifier.background(nothingTokens.canvas) else Modifier),
  ) {
    AnimatedContent(
      targetState = destination,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "library_destination",
    ) { currentDest ->
      when (currentDest) {
        LibraryDestination.HOME -> {
          LazyColumn(
            modifier = Modifier.fillMaxSize().padding(top = topPadding),
            contentPadding =
              PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomPadding + fabPadding,
              ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            // Single sleek Library header
            item {
              Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = if (vyra.isTerminal) "> SYS.LIBRARY" else "VYRA LIBRARY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isNothing) nothingTokens.textSecondary else ElectricCyan,
                  )
                  Text(
                    text =
                      if (vyra.isTerminal || isNothing) "LIBRARY"
                      else "Your Collection",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                  )
                }
                IconButton(onClick = { navController.navigate(Screens.Search.route) }) {
                  Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.search),
                    tint = colors.onBackground,
                  )
                }
                IconButton(onClick = { navController.navigate("stats") }) {
                  Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = "Music Statistics",
                    tint = colors.onBackground,
                  )
                }
                IconButton(onClick = { navController.navigate("settings") }) {
                  Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Library Settings",
                    tint = colors.onBackground,
                  )
                }
              }
            }

            // Two independent source cards: LOCAL MUSIC & SPOTIFY
            item {
              Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LibrarySourceHeroCard(
                  title = "Local Music",
                  subtitle = "Your device music and personal collection.",
                  badge = "LOCAL",
                  accentColor = if (isNothing) nothingTokens.textPrimary else ElectricCyan,
                  secondaryColor = if (isNothing) nothingTokens.surface2 else DeepElectricBlue,
                  icon = {
                    Icon(
                      imageVector = Icons.Rounded.LibraryMusic,
                      contentDescription = null,
                      tint = if (isNothing) nothingTokens.canvas else Color.White,
                      modifier = Modifier.size(26.dp),
                    )
                  },
                  onClick = {
                    filterType = LibraryFilter.LIBRARY
                    destination = LibraryDestination.LOCAL_MUSIC
                  },
                )

                LibrarySourceHeroCard(
                  title = "Spotify",
                  subtitle = "Your Spotify collection and playlists.",
                  badge = "CONNECTED SOURCE",
                  accentColor = if (isNothing) nothingTokens.textPrimary else SpotifyGreen,
                  secondaryColor = if (isNothing) nothingTokens.surface2 else Color(0xFF0E7A38),
                  icon = {
                    Icon(
                      painter = painterResource(R.drawable.ic_spotify),
                      contentDescription = null,
                      tint = if (isNothing) nothingTokens.canvas else Color.White,
                      modifier = Modifier.size(26.dp),
                    )
                  },
                  onClick = { destination = LibraryDestination.SPOTIFY },
                )
              }
            }

            // Quick Access Section
            item {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = if (isNothing) "QUICK ACCESS" else "Quick Access",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onBackground,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  LibraryShortcutCard(
                    title = "Liked Songs",
                    subtitle = "Favorites",
                    icon = Icons.Rounded.Favorite,
                    accent = if (isNothing) nothingTokens.textPrimary else Color(0xFFF43F5E),
                    onClick = { navController.navigate("auto_playlist/liked") },
                    modifier = Modifier.weight(1f),
                  )
                  LibraryShortcutCard(
                    title = "Downloaded",
                    subtitle = "Offline ready",
                    icon = Icons.Rounded.DownloadDone,
                    accent = if (isNothing) nothingTokens.textPrimary else ElectricCyan,
                    onClick = { navController.navigate("auto_playlist/downloaded") },
                    modifier = Modifier.weight(1f),
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  LibraryShortcutCard(
                    title = "Recently Played",
                    subtitle = "History",
                    icon = Icons.Rounded.History,
                    accent = if (isNothing) nothingTokens.textPrimary else Color(0xFFA78BFA),
                    onClick = { navController.navigate("history") },
                    modifier = Modifier.weight(1f),
                  )
                  LibraryShortcutCard(
                    title = "My Top 50",
                    subtitle = "Most played",
                    icon = Icons.Rounded.TrendingUp,
                    accent = if (isNothing) nothingTokens.textPrimary else Color(0xFFF59E0B),
                    onClick = { navController.navigate("top_playlist/50") },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }

            // Local Collections & Tools
            item {
              Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                  text = if (isNothing) "COLLECTIONS & TOOLS" else "Collections & Tools",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onBackground,
                )
                val tools =
                  listOf(
                    Triple("Local Folders", "Device audio files", Icons.Rounded.Folder) to {
                      filterType = LibraryFilter.LOCAL
                      destination = LibraryDestination.LOCAL_MUSIC
                    },
                    Triple("Cached Music", "Stream cache", Icons.Rounded.Cached) to {
                      navController.navigate("cache_playlist/cached")
                    },
                    Triple("Genres", "Moods & styles", Icons.Rounded.Category) to {
                      navController.navigate("mood_and_genres")
                    },
                    Triple("Create with AI", "Smart taste mix", Icons.Rounded.AutoAwesome) to {
                      showAiChoiceSheet = true
                    },
                    Triple("Exported", "Saved tracks", Icons.Rounded.UploadFile) to {
                      navController.navigate("auto_playlist/exported")
                    },
                    Triple("My Bottom 50", "Least played", Icons.Rounded.TrendingDown) to {
                      navController.navigate("bottom_playlist/50")
                    },
                    Triple("Listening Summary", "Your habits", Icons.Rounded.Insights) to {
                      navController.navigate("settings/listening_summary")
                    },
                    Triple("Music Statistics", "Top artists & tracks", Icons.Rounded.BarChart) to {
                      navController.navigate("stats")
                    },
                  )
                tools.chunked(2).forEach { pair ->
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    pair.forEach { (meta, action) ->
                      LibraryShortcutCard(
                        title = meta.first,
                        subtitle = meta.second,
                        icon = meta.third,
                        accent = if (isNothing) nothingTokens.textPrimary else colors.primary,
                        onClick = action,
                        modifier = Modifier.weight(1f),
                      )
                    }
                  }
                }
              }
            }
          }
        }

        LibraryDestination.LOCAL_MUSIC -> {
          Column(modifier = Modifier.fillMaxSize().padding(top = topPadding)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(
                onClick = {
                  filterType = LibraryFilter.LIBRARY
                  destination = LibraryDestination.HOME
                },
              ) {
                Icon(
                  painter = painterResource(R.drawable.arrow_back),
                  contentDescription = "Back",
                  tint = colors.onBackground,
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isNothing) "LOCAL MUSIC" else "Local Music",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = colors.onBackground,
                )
                Text(
                  text = "Device library · Zero Spotify content",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isNothing) nothingTokens.textSecondary else ElectricCyan,
                )
              }
              IconButton(onClick = { navController.navigate(Screens.Search.route) }) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = stringResource(R.string.search),
                  tint = colors.onBackground,
                )
              }
            }

            localCategoryChips()

            CompositionLocalProvider(LocalPlayerAwareWindowInsets provides contentInsets) {
              Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (localEffectiveFilter) {
                  LibraryFilter.LIBRARY ->
                    LibraryMixScreen(
                      navController = navController,
                      filterContent = {},
                      onSelectFilter = { filterType = it },
                    )
                  LibraryFilter.PLAYLISTS ->
                    LibraryPlaylistsScreen(navController, filterContent = {})
                  LibraryFilter.SONGS ->
                    LibrarySongsScreen(navController, { filterType = LibraryFilter.LIBRARY })
                  LibraryFilter.ALBUMS ->
                    LibraryAlbumsScreen(navController, { filterType = LibraryFilter.LIBRARY })
                  LibraryFilter.ARTISTS ->
                    LibraryArtistsScreen(navController, { filterType = LibraryFilter.LIBRARY })
                  LibraryFilter.LOCAL ->
                    LocalSongScreen(
                      navController = navController,
                      onBack = { filterType = LibraryFilter.LIBRARY },
                      isEmbedded = true,
                      filterContent = {},
                    )
                  LibraryFilter.PODCASTS ->
                    LibraryPodcastsScreen(navController, { filterType = LibraryFilter.LIBRARY })
                  LibraryFilter.SPOTIFY -> Unit
                }
              }
            }
          }
        }

        LibraryDestination.SPOTIFY -> {
          Column(modifier = Modifier.fillMaxSize().padding(top = topPadding)) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              IconButton(onClick = { destination = LibraryDestination.HOME }) {
                Icon(
                  painter = painterResource(R.drawable.arrow_back),
                  contentDescription = "Back",
                  tint = colors.onBackground,
                )
              }
              Icon(
                painter = painterResource(R.drawable.ic_spotify),
                contentDescription = null,
                tint = if (isNothing) nothingTokens.textPrimary else SpotifyGreen,
                modifier = Modifier.size(22.dp),
              )
              Spacer(Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (isNothing) "SPOTIFY" else "Spotify",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = colors.onBackground,
                )
                Text(
                  text = "Separate Spotify collection",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (isNothing) nothingTokens.textSecondary else SpotifyGreen,
                )
              }
              IconButton(onClick = { navController.navigate("settings/spotify_import") }) {
                Icon(
                  imageVector = Icons.Rounded.FileDownload,
                  contentDescription = "Import from Spotify",
                  tint = colors.onBackground,
                )
              }
              IconButton(onClick = { navController.navigate("settings/spotify_login") }) {
                Icon(
                  imageVector = Icons.Rounded.AccountCircle,
                  contentDescription = "Spotify Account",
                  tint = colors.onBackground,
                )
              }
            }

            CompositionLocalProvider(LocalPlayerAwareWindowInsets provides contentInsets) {
              LibrarySpotifyScreen(navController = navController, filterContent = {})
            }
          }
        }
      }
    }

    // Floating Action Button for Playlist Creation (only on Home & Local Music)
    if (destination != LibraryDestination.SPOTIFY) {
      Box(
        modifier =
          Modifier.fillMaxSize().padding(end = 16.dp, bottom = bottomPadding + 20.dp),
      ) {
        FloatingActionButton(
          onClick = { showFabMenu = true },
          shape = if (isNothing) CircleShape else RoundedCornerShape(18.dp),
          containerColor = if (isNothing) nothingTokens.textPrimary else colors.primary,
          contentColor = if (isNothing) nothingTokens.canvas else colors.onPrimary,
          modifier = Modifier.align(Alignment.BottomEnd),
        ) {
          Icon(imageVector = Icons.Rounded.Add, contentDescription = "Create or Import Playlist")
        }
      }
    }
  }

  // Redesigned Modern Glass Create Playlist Bottom Sheet
  if (showFabMenu) {
    ModalBottomSheet(
      onDismissRequest = { showFabMenu = false },
      containerColor =
        if (isNothing) nothingTokens.surface1
        else BottomSheetDefaults.ContainerColor,
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Add to Library",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
        )
        Text(
          text = "Create a new playlist, generate one with AI, or import an existing collection.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )

        Spacer(Modifier.height(2.dp))

        PlaylistSheetActionCard(
          title = "Create Playlist",
          subtitle = "Name your playlist, add songs and customize it.",
          icon = Icons.Rounded.PlaylistAdd,
          accent = if (isNothing) nothingTokens.textPrimary else ElectricCyan,
          onClick = {
            showFabMenu = false
            showCreatePlaylistDialog = true
          },
        )

        PlaylistSheetActionCard(
          title = "Create with AI",
          subtitle = "Generate a playlist based on your music taste.",
          icon = Icons.Rounded.AutoAwesome,
          accent = if (isNothing) nothingTokens.textPrimary else Color(0xFFA78BFA),
          onClick = {
            showFabMenu = false
            showAiChoiceSheet = true
          },
        )

        PlaylistSheetActionCard(
          title = "Import Playlist",
          subtitle = "Import from Spotify or a YouTube Music URL.",
          icon = Icons.Rounded.FileDownload,
          accent = if (isNothing) nothingTokens.textPrimary else SpotifyGreen,
          onClick = {
            showFabMenu = false
            showImportMenu = true
          },
        )
      }
    }
  }

  // Create with AI Method Picker (both use proper vector sparkle/music icons — no tiny album art!)
  if (showAiChoiceSheet) {
    ModalBottomSheet(
      onDismissRequest = { showAiChoiceSheet = false },
      containerColor =
        if (isNothing) nothingTokens.surface1
        else BottomSheetDefaults.ContainerColor,
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Create with AI",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
        )
        Text(
          text = "Choose how you'd like VYRA Music to build your playlist.",
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )

        PlaylistSheetActionCard(
          title = "Smart Taste Mix",
          subtitle = "Generates offline from your listening habits, likes & top genres.",
          icon = Icons.Rounded.GraphicEq,
          accent = if (isNothing) nothingTokens.textPrimary else ElectricCyan,
          onClick = {
            showAiChoiceSheet = false
            showTasteGenerationDialog = true
          },
        )

        PlaylistSheetActionCard(
          title = "AI Prompt Generator",
          subtitle = "Describe a mood, genre, energy or artists using configured AI.",
          icon = Icons.Rounded.AutoAwesome,
          accent = if (isNothing) nothingTokens.textPrimary else Color(0xFFA78BFA),
          onClick = {
            showAiChoiceSheet = false
            showAiPlaylistDialog = true
          },
        )
      }
    }
  }

  // Import Playlist Bottom Sheet
  if (showImportMenu) {
    ModalBottomSheet(
      onDismissRequest = { showImportMenu = false },
      containerColor =
        if (isNothing) nothingTokens.surface1
        else BottomSheetDefaults.ContainerColor,
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Import Playlist",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
        )

        PlaylistSheetActionCard(
          title = stringResource(R.string.import_from_spotify),
          subtitle = "Bring playlists over from your connected Spotify account.",
          icon = Icons.Rounded.FileDownload,
          accent = if (isNothing) nothingTokens.textPrimary else SpotifyGreen,
          onClick = {
            showImportMenu = false
            navController.navigate("settings/spotify_import")
          },
        )

        PlaylistSheetActionCard(
          title = stringResource(R.string.import_from_youtube_music),
          subtitle = "Paste a YouTube Music playlist link to import tracks.",
          icon = Icons.Rounded.LibraryMusic,
          accent = if (isNothing) nothingTokens.textPrimary else ElectricCyan,
          onClick = {
            showImportMenu = false
            showYoutubeImportDialog = true
          },
        )
      }
    }
  }

  if (showYoutubeImportDialog) {
    var url by remember { mutableStateOf(TextFieldValue("")) }
    val invalidUrlMessage = stringResource(R.string.invalid_playlist_url)
    TextFieldDialog(
      icon = { Icon(painter = painterResource(R.drawable.link), contentDescription = null) },
      title = {
        Column {
          Text(text = stringResource(R.string.import_youtube_music_playlist_title))
          Text(
            text = stringResource(R.string.import_youtube_music_playlist_desc),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      },
      initialTextFieldValue = url,
      autoFocus = true,
      onDismiss = { showYoutubeImportDialog = false },
      onDone = { finalUrl ->
        val route = onlinePlaylistRoute(onlinePlaylistIdFromUrl(finalUrl))
        if (route != null) {
          navController.navigate(route)
        } else {
          android.widget.Toast.makeText(
              context,
              invalidUrlMessage,
              android.widget.Toast.LENGTH_SHORT,
            )
            .show()
        }
        showYoutubeImportDialog = false
      },
    )
  }

  if (showCreatePlaylistDialog) {
    CreatePlaylistDialog(
      onDismiss = { showCreatePlaylistDialog = false },
      initialTextFieldValue = null,
      allowSyncing = true,
      onPlaylistCreated = { playlistId ->
        showCreatePlaylistDialog = false
        navController.navigate("local_playlist/$playlistId")
      },
    )
  }

  if (showAiPlaylistDialog) {
    CreateAiPlaylistDialog(
      onDismiss = { showAiPlaylistDialog = false },
      onPlaylistCreated = { playlistId ->
        showAiPlaylistDialog = false
        navController.navigate("local_playlist/$playlistId")
      },
    )
  }

  if (showTasteGenerationDialog) {
    CreateFromTasteDialog(
      onDismiss = { showTasteGenerationDialog = false },
      onPlaylistCreated = { playlistId ->
        showTasteGenerationDialog = false
        navController.navigate("local_playlist/$playlistId")
      },
    )
  }
}

@Composable
private fun LibrarySourceHeroCard(
  title: String,
  subtitle: String,
  badge: String,
  accentColor: Color,
  secondaryColor: Color,
  icon: @Composable () -> Unit,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val isNothing = MaterialTheme.isNothingTheme
  VyraThemedCard(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .then(
            if (isNothing) Modifier
            else
              Modifier.background(
                Brush.horizontalGradient(
                  colors =
                    listOf(
                      accentColor.copy(alpha = 0.14f),
                      Color.Transparent,
                    ),
                ),
              ),
          )
          .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
              Brush.linearGradient(colors = listOf(accentColor, secondaryColor)),
            ),
        contentAlignment = Alignment.Center,
      ) {
        icon()
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = accentColor,
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun LibraryShortcutCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  VyraThemedCard(
    onClick = onClick,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(20.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = colors.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun PlaylistSheetActionCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = colors.surfaceContainerHigh.copy(alpha = 0.85f),
    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.25f)),
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(22.dp),
        )
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.Rounded.ChevronRight,
        contentDescription = null,
        tint = colors.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
