package com.app.battlebuckassignment.feature_leaderboard.di

import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import com.app.battlebuckassignment.feature_leaderboard.domain.usecase.GetLeaderboardUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@Module
@InstallIn(ViewModelComponent::class)
object LeaderboardModule {

    @Provides
    @ViewModelScoped
    fun provideGetLeaderboardUseCase(gameEngine: GameEngine): GetLeaderboardUseCase {
        return GetLeaderboardUseCase(gameEngine)
    }
}
