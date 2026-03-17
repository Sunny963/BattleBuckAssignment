package com.app.battlebuckassignment.feature_leaderboard.domain.model

data class LeaderboardEntry(
    val playerId: String,
    val rank: Int,
    val username: String,
    val score: Long,
    val isUpdated: Boolean = false // For UI highlight
)
