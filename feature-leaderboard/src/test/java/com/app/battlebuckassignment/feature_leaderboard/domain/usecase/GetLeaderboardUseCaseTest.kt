package com.app.battlebuckassignment.feature_leaderboard.domain.usecase

import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import com.app.battlebuckassignment.core_engine.domain.model.Player
import com.app.battlebuckassignment.core_engine.domain.model.ScoreUpdate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GetLeaderboardUseCaseTest {

    private class FakeGameEngine : GameEngine {
        val updates = MutableSharedFlow<ScoreUpdate>()
        override fun getPlayers() = listOf(
            Player("1", "Alice"),
            Player("2", "Bob"),
            Player("3", "Charlie")
        )
        override fun observeScoreUpdates() = updates
        override fun startSimulation() {}
        override fun stopSimulation() {}
    }

    @Test
    fun `when scores are different, they are sorted descending with correct ranks`() = runTest {
        val fakeEngine = FakeGameEngine()
        val useCase = GetLeaderboardUseCase(fakeEngine)
        
        val job = launch {
            fakeEngine.updates.emit(ScoreUpdate("1", 100))
            fakeEngine.updates.emit(ScoreUpdate("2", 200))
            fakeEngine.updates.emit(ScoreUpdate("3", 150))
        }

        val result = useCase().take(3).toList().last()

        // Sorted: Bob (200, #1), Charlie (150, #2), Alice (100, #3)
        assertEquals("Bob", result[0].username)
        assertEquals(1, result[0].rank)
        
        assertEquals("Charlie", result[1].username)
        assertEquals(2, result[1].rank)
        
        assertEquals("Alice", result[2].username)
        assertEquals(3, result[2].rank)
        
        job.cancel()
    }

    @Test
    fun `when scores are same, they have same rank and next rank is skipped`() = runTest {
        val fakeEngine = FakeGameEngine()
        val useCase = GetLeaderboardUseCase(fakeEngine)
        
        val job = launch {
            fakeEngine.updates.emit(ScoreUpdate("1", 100))
            fakeEngine.updates.emit(ScoreUpdate("2", 100))
            fakeEngine.updates.emit(ScoreUpdate("3", 50))
        }

        val result = useCase().take(3).toList().last()

        // Sorted: Alice (100, #1), Bob (100, #1), Charlie (50, #3)
        assertEquals(1, result.find { it.username == "Alice" }?.rank)
        assertEquals(1, result.find { it.username == "Bob" }?.rank)
        assertEquals(3, result.find { it.username == "Charlie" }?.rank)
        
        job.cancel()
    }
}
