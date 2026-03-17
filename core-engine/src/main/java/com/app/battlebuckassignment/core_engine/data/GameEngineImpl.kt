package com.app.battlebuckassignment.core_engine.data

import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import com.app.battlebuckassignment.core_engine.domain.model.Player
import com.app.battlebuckassignment.core_engine.domain.model.ScoreUpdate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
internal class GameEngineImpl @Inject constructor() : GameEngine {
    private val players = listOf(
        Player("1", "Alice"),
        Player("2", "Bob"),
        Player("3", "Charlie"),
        Player("4", "David"),
        Player("5", "Eve"),
        Player("6", "Frank"),
        Player("7", "Grace"),
        Player("8", "Heidi"),
        Player("9", "Ivan"),
        Player("10", "Judy"),
        Player("11", "Frank"),
        Player("12", "Grace"),
        Player("13", "Heidi"),
        Player("14", "Ivan"),
        Player("15", "Judy"),
        Player("16", "Alice"),
        Player("17", "Bob"),
        Player("18", "Charlie"),
        Player("19", "David"),
        Player("20", "Eve"),
        Player("21", "Frank"),
        Player("22", "Grace"),
        Player("23", "Charlie"),
    )

    private val playerScores = mutableMapOf<String, Long>().apply {
        players.forEach { put(it.id, 0L) }
    }

    private val _scoreUpdates = MutableSharedFlow<ScoreUpdate>(replay = 1)
    private var simulationJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    override fun getPlayers(): List<Player> = players
    
    override fun getScores(): Map<String, Long> = playerScores.toMap()

    override fun observeScoreUpdates(): SharedFlow<ScoreUpdate> = _scoreUpdates.asSharedFlow()

    override fun startSimulation() {
        if (simulationJob != null) return
        simulationJob = scope.launch {
            while (true) {
                delay(Random.nextLong(500, 2000))
                val randomPlayer = players.random()
                val currentScore = playerScores[randomPlayer.id] ?: 0L
                val increment = Random.nextLong(1, 100)
                val newScore = currentScore + increment
                playerScores[randomPlayer.id] = newScore
                _scoreUpdates.emit(ScoreUpdate(randomPlayer.id, newScore))
            }
        }
    }

    override fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
    }
}
