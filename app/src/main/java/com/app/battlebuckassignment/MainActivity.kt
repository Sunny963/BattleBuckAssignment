package com.app.battlebuckassignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.battlebuckassignment.feature_leaderboard.presentation.LeaderboardScreen
import com.app.battlebuckassignment.feature_leaderboard.presentation.LeaderboardViewModel
import com.app.battlebuckassignment.ui.theme.BattleBuckAssignmentTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BattleBuckAssignmentTheme {
                val viewModel: LeaderboardViewModel = hiltViewModel()
                LeaderboardScreen(viewModel)
            }
        }
    }
}
