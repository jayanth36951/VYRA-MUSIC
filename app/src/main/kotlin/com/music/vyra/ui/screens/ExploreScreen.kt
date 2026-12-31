package vyra.music.nikk21.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.music.innertube.models.SongItem
import com.music.innertube.models.WatchEndpoint
import vyra.music.nikk21.LocalPlayerAwareWindowInsets
import vyra.music.nikk21.LocalPlayerConnection
import com.vyra.music.R
import vyra.music.nikk21.constants.ListItemHeight
import vyra.music.nikk21.models.toMediaMetadata
import vyra.music.nikk21.playback.queues.YouTubeQueue
import vyra.music.nikk21.ui.component.LocalMenuState
import vyra.music.nikk21.ui.component.NavigationTitle
import vyra.music.nikk21.ui.component.YouTubeGridItem
import vyra.music.nikk21.ui.component.YouTubeListItem
import vyra.music.nikk21.ui.component.shimmer.GridItemPlaceHolder
import vyra.music.nikk21.ui.component.shimmer.ShimmerHost
import vyra.music.nikk21.ui.component.shimmer.TextPlaceholder
import vyra.music.nikk21.ui.menu.YouTubeAlbumMenu
import vyra.music.nikk21.ui.menu.YouTubeSongMenu
import vyra.music.nikk21.ui.utils.SnapLayoutInfoProvider
import vyra.music.nikk21.utils.listItemShape
import vyra.music.nikk21.viewmodels.ChartsViewModel
import vyra.music.nikk21.viewmodels.ExploreViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExploreScreen(
  navController: NavController,
  exploreViewModel: ExploreViewModel = hiltViewModel(),
  chartsViewModel: ChartsViewModel = hiltViewModel(),
) {
  val menuState = LocalMenuState.current
  val haptic = LocalHapticFeedback.current
  val playerConnection = LocalPlayerConnection.current ?: return
  val isPlaying by playerConnection.isEffectivelyPlaying.collectAsState()
  val mediaMetadata by playerConnection.mediaMetadata.collectAsState()

  val explorePage by exploreViewModel.explorePage.collectAsState()
  val chartsPage by chartsViewModel.chartsPage.collectAsState()
  val isChartsLoading by chartsViewModel.isLoading.collectAsState()

  val coroutineScope = rememberCoroutineScope()
  val scrollState = rememberScrollState()

  val backStackEntry by navController.currentBackStackEntryAsState()
  val scrollToTop by
    backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsState() ?: return

  LaunchedEffect(Unit) {
    if (chartsPage == null) {
      chartsViewModel.loadCharts()
    }
  }

  LaunchedEffect(scrollToTop) {
    if (scrollToTop) {
      scrollState.animateScrollTo(0)
      backStackEntry?.savedStateHandle?.set("scrollToTop", false)
    }
  }

  Box(
    modifier = Modifier.fillMaxSize(),
  ) {
    Column(
      modifier = Modifier.verticalScroll(scrollState),
    ) {
      Spacer(
        Modifier.height(
          LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateTopPadding(),
        ),
      )

      // VYRA Discover Header
      val vyraState = vyra.music.nikk21.ui.theme.LocalVyraThemeState.current
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        androidx.compose.material3.Text(
          text =
            when {
              vyraState.isTerminal -> "> DISCOVER"
              vyraState.isNothingSystem || vyraState.isDarkLuxury -> "DISCOVER"
              else -> "Discover"
            },
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
          color = if (vyraState.isTerminal) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          IconButton(onClick = { navController.navigate("music_flow") }) {
            Icon(
              vyra.music.nikk21.ui.component.VyraIcons.Sparkles,
              contentDescription = "Music Flow",
            )
          }
          IconButton(onClick = { navController.navigate(Screens.Search.route) }) {
            Icon(
              vyra.music.nikk21.ui.component.VyraIcons.Search,
              contentDescription = "Search",
            )
          }
        }
      }

      if (isChartsLoading || chartsPage == null || explorePage == null) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          vyra.music.nikk21.ui.component.VyraHomeSectionSkeleton()
          vyra.music.nikk21.ui.component.VyraSongListSkeleton(count = 4)
        }
      } else {
        chartsPage
          ?.sections
          ?.filter { it.title != "Top music videos" }
          ?.forEach { section ->
            NavigationTitle(
              title =
                when (section.title) {
                  "Trending" -> stringResource(R.string.trending)
                  else -> section.title.ifEmpty { stringResource(R.string.charts) }
                },
            )
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
              val horizontalLazyGridItemWidthFactor =
                if (maxWidth * 0.475f >= 320.dp) 0.475f else 0.9f
              val horizontalLazyGridItemWidth = maxWidth * horizontalLazyGridItemWidthFactor

              val lazyGridState = rememberLazyGridState()
              val snapLayoutInfoProvider =
                remember(lazyGridState) {
                  SnapLayoutInfoProvider(
                    lazyGridState = lazyGridState,
                    positionInLayout = { layoutSize, itemSize ->
                      (layoutSize * horizontalLazyGridItemWidthFactor / 2f - itemSize / 2f)
                    },
                  )
                }

              LazyHorizontalGrid(
                state = lazyGridState,
                rows = GridCells.Fixed(4),
                flingBehavior = rememberSnapFlingBehavior(snapLayoutInfoProvider),
                contentPadding =
                  WindowInsets.systemBars.only(WindowInsetsSides.Horizontal).asPaddingValues(),
                modifier = Modifier.fillMaxWidth().height(ListItemHeight * 4),
              ) {
                itemsIndexed(
                  items = section.items.filterIsInstance<SongItem>().distinctBy { it.id },
                  key = { _, it -> it.id },
                ) { index, song ->
                  YouTubeListItem(
                    item = song,
                    isActive = song.id == mediaMetadata?.id,
                    isPlaying = isPlaying,
                    isSwipeable = false,
                    shape = listItemShape(index % 4, 4),
                    trailingContent = {
                      IconButton(
                        onClick = {
                          menuState.show {
                            YouTubeSongMenu(
                              song = song,
                              navController = navController,
                              onDismiss = menuState::dismiss,
                            )
                          }
                        },
                      ) {
                        Icon(
                          painter = painterResource(R.drawable.more_vert),
                          contentDescription = null,
                        )
                      }
                    },
                    modifier =
                      Modifier.width(horizontalLazyGridItemWidth)
                        .combinedClickable(
                          onClick = {
                            if (song.id == mediaMetadata?.id) {
                              playerConnection.togglePlayPause()
                            } else {
                              playerConnection.playQueue(
                                YouTubeQueue(
                                  endpoint = WatchEndpoint(videoId = song.id),
                                  preloadItem = song.toMediaMetadata(),
                                ),
                              )
                            }
                          },
                          onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            menuState.show {
                              YouTubeSongMenu(
                                song = song,
                                navController = navController,
                                onDismiss = menuState::dismiss,
                              )
                            }
                          },
                        ),
                  )
                }
              }
            }
          }

        explorePage?.newReleaseAlbums?.let { newReleaseAlbums ->
          NavigationTitle(
            title = stringResource(R.string.new_release_albums),
            onClick = { navController.navigate("new_release") },
          )
          LazyRow(
            contentPadding =
              WindowInsets.systemBars.only(WindowInsetsSides.Horizontal).asPaddingValues(),
          ) {
            items(
              items = newReleaseAlbums.distinctBy { it.id },
              key = { it.id },
            ) { album ->
              YouTubeGridItem(
                item = album,
                isActive = mediaMetadata?.album?.id == album.id,
                isPlaying = isPlaying,
                coroutineScope = coroutineScope,
                modifier =
                  Modifier.combinedClickable(
                      onClick = { navController.navigate("album/${album.id}") },
                      onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        menuState.show {
                          YouTubeAlbumMenu(
                            albumItem = album,
                            navController = navController,
                            onDismiss = menuState::dismiss,
                          )
                        }
                      },
                    )
                    .animateItem(),
              )
            }
          }
        }

        chartsPage
          ?.sections
          ?.find { it.title == "Top music videos" }
          ?.let { topVideosSection ->
            NavigationTitle(
              title = stringResource(R.string.top_music_videos),
            )
            LazyRow(
              contentPadding =
                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal).asPaddingValues(),
            ) {
              items(
                items = topVideosSection.items.filterIsInstance<SongItem>().distinctBy { it.id },
                key = { it.id },
              ) { video ->
                YouTubeGridItem(
                  item = video,
                  isActive = video.id == mediaMetadata?.id,
                  isPlaying = isPlaying,
                  coroutineScope = coroutineScope,
                  modifier =
                    Modifier.combinedClickable(
                        onClick = {
                          if (video.id == mediaMetadata?.id) {
                            playerConnection.togglePlayPause()
                          } else {
                            playerConnection.playQueue(
                              YouTubeQueue(
                                endpoint = WatchEndpoint(videoId = video.id),
                                preloadItem = video.toMediaMetadata(),
                              ),
                            )
                          }
                        },
                        onLongClick = {
                          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                          menuState.show {
                            YouTubeSongMenu(
                              song = video,
                              navController = navController,
                              onDismiss = menuState::dismiss,
                            )
                          }
                        },
                      )
                      .animateItem(),
                )
              }
            }
          }

        explorePage?.moodAndGenres?.let { moodAndGenres ->
          NavigationTitle(
            title = stringResource(R.string.mood_and_genres),
            onClick = { navController.navigate("mood_and_genres") },
          )
          LazyHorizontalGrid(
            rows = GridCells.Fixed(4),
            contentPadding = PaddingValues(6.dp),
            modifier = Modifier.height((MoodAndGenresButtonHeight + 12.dp) * 4 + 12.dp),
          ) {
            items(moodAndGenres) {
              MoodAndGenresButton(
                title = it.title,
                onClick = {
                  navController.navigate(
                    "youtube_browse/${it.endpoint.browseId}?params=${it.endpoint.params}",
                  )
                },
                modifier = Modifier.padding(6.dp).width(180.dp),
              )
            }
          }
        }
      }

      Spacer(
        Modifier.height(
          LocalPlayerAwareWindowInsets.current.asPaddingValues().calculateBottomPadding(),
        ),
      )
    }
  }
}
