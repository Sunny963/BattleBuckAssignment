package com.app.battlebuckassignment.core_engine.domain.api

import com.app.battlebuckassignment.core_engine.domain.model.Player
import com.app.battlebuckassignment.core_engine.domain.model.ScoreUpdate
import kotlinx.coroutines.flow.Flow

interface GameEngine {
    fun getPlayers(): List<Player>
    fun getScores(): Map<String, Long> // New: Get current scores of all players
    fun observeScoreUpdates(): Flow<ScoreUpdate>
    fun startSimulation()
    fun stopSimulation()
}
