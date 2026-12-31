package com.music.vyra.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import echo.music.core.repository.PlaylistRepositoryImpl
import echo.music.core.repository.SongRepositoryImpl
import echo.music.domain.repositories.PlaylistRepository
import echo.music.domain.repositories.SongRepository
import vyra.music.nikk21.musicflow.MusicFlowFeedSource
import vyra.music.nikk21.musicflow.MusicFlowRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DomainBindingsModule {

  @Binds
  @Singleton
  abstract fun bindSongRepository(
    impl: SongRepositoryImpl,
  ): SongRepository

  @Binds
  @Singleton
  abstract fun bindPlaylistRepository(
    impl: PlaylistRepositoryImpl,
  ): PlaylistRepository

  @Binds
  @Singleton
  abstract fun bindMusicFlowFeedSource(
    impl: MusicFlowRepository,
  ): MusicFlowFeedSource
}
