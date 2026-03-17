package com.app.battlebuckassignment.feature_leaderboard.presentation

import com.app.battlebuckassignment.feature_leaderboard.domain.model.LeaderboardEntry

data class LeaderboardUiState(
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val currentUserRank: String = "---",
    val currentUserScore: String = "0"
)
