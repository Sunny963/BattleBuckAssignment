package com.app.battlebuckassignment.feature_leaderboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import com.app.battlebuckassignment.feature_leaderboard.domain.usecase.GetLeaderboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    getLeaderboardUseCase: GetLeaderboardUseCase
) : ViewModel() {

    val uiState: StateFlow<LeaderboardUiState> = getLeaderboardUseCase()
        .map { entries ->
            // In a real app, you'd find the actual user's rank/score
            // For now, we'll simulate it or use a placeholder
            LeaderboardUiState(
                leaderboard = entries,
                currentUserRank = "718th",
                currentUserScore = "2100"
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LeaderboardUiState()
        )

    init {
        gameEngine.startSimulation()
    }

    override fun onCleared() {
        super.onCleared()
        gameEngine.stopSimulation()
    }
}
