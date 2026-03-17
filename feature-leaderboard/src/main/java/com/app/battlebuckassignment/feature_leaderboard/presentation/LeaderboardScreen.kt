package com.app.battlebuckassignment.feature_leaderboard.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.battlebuckassignment.feature_leaderboard.R
import com.app.battlebuckassignment.feature_leaderboard.domain.model.LeaderboardEntry
import com.app.battlebuckassignment.feature_leaderboard.presentation.util.smoothTo
import kotlin.math.min

@Composable
fun LeaderboardScreen(viewModel: LeaderboardViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    LeaderboardContent(
        uiState = uiState
    )
}

@Composable
fun LeaderboardContent(uiState: LeaderboardUiState) {
    val listState = rememberLazyListState()

    // Calculate collapse fraction based on scroll offset
    // 0.0 means fully expanded, 1.0 means fully collapsed
    val scrollOffset = remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }
    val firstItemIndex = remember { derivedStateOf { listState.firstVisibleItemIndex } }

    val collapseFraction = if (firstItemIndex.value > 0) 1f
    else min(1f, scrollOffset.value / 400f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkGrey900)
    ) {
        // Collapsible Header
        Header(
            collapseFraction = collapseFraction,
            currentUserRank = uiState.currentUserRank,
            currentUserScore = uiState.currentUserScore
        )

        // Leaderboard List
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = 320.dp.smoothTo(120.dp, collapseFraction).toPx()
                }
                .background(
                    DarkGrey800,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.leaderboard_title),
                    color = White,
                    style = MaterialTheme.typography.titleMedium
                )
                ClarificationIcon()
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(uiState.leaderboard, key = { it.playerId }) { entry ->
                    LeaderboardItem(entry)
                }
            }
        }
    }
}

@Composable
private fun ClarificationIcon() {
    Spacer(Modifier.width(8.dp))
    Icon(
        Icons.Default.Info,
        contentDescription = null,
        tint = Color.Gray,
        modifier = Modifier.size(16.dp)
    )
}

@Composable
fun Header(
    collapseFraction: Float,
    currentUserRank: String,
    currentUserScore: String
) {
    val headerHeight = 340.dp.smoothTo(140.dp, collapseFraction)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepOrange800, DarkGrey900)
                )
            )
    ) {
        // Toolbar
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, tint = White)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.genesis_season),
                color = White,
                style = TypographyLabelSmall
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.legends),
                color = DeepOrange500,
                style = TypographyTitleLarge,
                modifier = Modifier.graphicsLayer {
                    alpha = collapseFraction
                }
            )
        }

        // Expanded Content (Avatar, etc)
        if (collapseFraction < 0.8f) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp)
                    .graphicsLayer {
                        alpha = 1f.smoothTo(0f, (collapseFraction * 1.5f).coerceAtMost(1f))
                        val scale = 1f.smoothTo(0f, collapseFraction)
                        scaleX = scale
                        scaleY = scale
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(DeepOrange500, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(LeaderboardIcons.Fire, fontSize = 40.sp)
                }
                Text(
                    text = stringResource(R.string.legends),
                    color = White,
                    style = TypographyDisplayLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Stats Badges
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp.smoothTo(80.dp, collapseFraction))
                .padding(horizontal = 16.dp)
                .graphicsLayer {
                    // Move to the left when collapsed
                    translationX = 0.dp.smoothTo((-80).dp, collapseFraction).toPx()
                    val scale = 1f.smoothTo(0.8f, collapseFraction)
                    scaleX = scale
                    scaleY = scale
                },
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Badge(text = currentUserRank, icon = LeaderboardIcons.RankArrow, color = DeepOrange900)
            Badge(text = currentUserScore, icon = LeaderboardIcons.Trophy, color = Amber800)
        }
    }
}

@Composable
fun Badge(text: String, icon: String, color: Color) {
    Surface(
        color = color,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, color = White, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Text(text, color = White, style = TypographyLabelSmall)
        }
    }
}

@Composable
fun LeaderboardItem(entry: LeaderboardEntry) {
    val highlightColor by animateColorAsState(
        targetValue = if (entry.isUpdated) DeepOrange500.copy(alpha = 0.2f) else Color.Transparent,
        label = "highlight"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(highlightColor)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(getRankColor(entry.rank)),
            contentAlignment = Alignment.Center
        ) {
            Text(LeaderboardIcons.PlayerPlaceholder, fontSize = 20.sp)
        }

        Spacer(Modifier.width(16.dp))

        Text(
            text = "${entry.rank}. ",
            color = White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = entry.username,
            color = White,
            modifier = Modifier.weight(1f)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(LeaderboardIcons.Trophy, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = entry.score.toString(),
                color = White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

fun getRankColor(rank: Int): Color = when (rank) {
    1 -> Rank1Red
    2 -> Rank2Orange
    3 -> Rank3Yellow
    else -> RankDefaultGreen
}
