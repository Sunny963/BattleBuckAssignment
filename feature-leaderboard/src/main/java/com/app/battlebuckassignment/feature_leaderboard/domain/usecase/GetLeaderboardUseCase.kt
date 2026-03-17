package com.app.battlebuckassignment.feature_leaderboard.domain.usecase

import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import com.app.battlebuckassignment.feature_leaderboard.domain.model.LeaderboardEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.scan

class GetLeaderboardUseCase(private val gameEngine: GameEngine) {

    data class InternalState(
        val scores: Map<String, Long>,
        val lastUpdatedPlayerId: String? = null
    )

    operator fun invoke(): Flow<List<LeaderboardEntry>> {
        val players = gameEngine.getPlayers().associateBy { it.id }
        
        // Load actual current scores from the engine at the start
        val currentScores = gameEngine.getScores()
        val initialState = InternalState(currentScores)

        return gameEngine.observeScoreUpdates()
            .onStart {
                // Initial emission to show current state immediately
                emit(com.app.battlebuckassignment.core_engine.domain.model.ScoreUpdate("", 0))
            }
            .scan(initialState) { acc, update ->
                if (update.playerId.isEmpty()) acc 
                else InternalState(
                    scores = acc.scores + (update.playerId to update.newScore),
                    lastUpdatedPlayerId = update.playerId
                )
            }
            .map { state ->
                calculateLeaderboard(state.scores, players, state.lastUpdatedPlayerId)
            }
    }

    private fun calculateLeaderboard(
        scores: Map<String, Long>,
        players: Map<String, com.app.battlebuckassignment.core_engine.domain.model.Player>,
        lastUpdatedPlayerId: String?
    ): List<LeaderboardEntry> {
        // Deterministic sort: By score (desc), then by username (asc), then by id (asc)
        val sortedScores = scores.toList().sortedWith(
            compareByDescending<Pair<String, Long>> { it.second }
                .thenBy { players[it.first]?.username }
                .thenBy { it.first }
        )
        
        return sortedScores.mapIndexed { index, (playerId, score) ->
            val player = players[playerId]
            LeaderboardEntry(
                playerId = playerId,
                rank = index + 1, // Deterministic unique rank (1, 2, 3...)
                username = player?.username ?: "Unknown",
                score = score,
                isUpdated = playerId == lastUpdatedPlayerId
            )
        }
    }
}
