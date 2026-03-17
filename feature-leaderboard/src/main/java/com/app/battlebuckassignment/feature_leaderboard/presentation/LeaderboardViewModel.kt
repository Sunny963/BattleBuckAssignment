package com.app.battlebuckassignment.feature_leaderboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.battlebuckassignment.core_engine.domain.api.GameEngine
import com.app.battlebuckassignment.feature_leaderboard.domain.model.LeaderboardEntry
import com.app.battlebuckassignment.feature_leaderboard.domain.usecase.GetLeaderboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val gameEngine: GameEngine,
    getLeaderboardUseCase: GetLeaderboardUseCase
) : ViewModel() {

    val leaderboardState: StateFlow<List<LeaderboardEntry>> = getLeaderboardUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        gameEngine.startSimulation()
    }

    override fun onCleared() {
        super.onCleared()
        gameEngine.stopSimulation()
    }
}
