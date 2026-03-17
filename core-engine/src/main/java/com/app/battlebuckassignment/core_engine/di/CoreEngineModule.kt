package com.app.battlebuckassignment.core_engine.di

import com.app.battlebuckassignment.core_engine.data.GameEngineImpl
import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CoreEngineModule {

    @Binds
    @Singleton
    abstract fun bindGameEngine(gameEngineImpl: GameEngineImpl): GameEngine
}
