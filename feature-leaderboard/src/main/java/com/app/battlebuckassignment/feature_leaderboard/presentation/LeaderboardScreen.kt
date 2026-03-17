package com.app.battlebuckassignment.feature_leaderboard.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.app.battlebuckassignment.feature_leaderboard.domain.model.LeaderboardEntry
import kotlin.math.min

/**
 * Linear interpolation for Float values
 */
private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + fraction * (stop - start)
}

@Composable
fun LeaderboardScreen(viewModel: LeaderboardViewModel) {
    val leaderboard by viewModel.leaderboardState.collectAsState()
    val listState = rememberLazyListState()
    
    // Calculate collapse fraction based on scroll offset
    // 0.0 means fully expanded, 1.0 means fully collapsed
    val scrollOffset = remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }
    val firstItemIndex = remember { derivedStateOf { listState.firstVisibleItemIndex } }
    
    val collapseFraction = if (firstItemIndex.value > 0) 1f 
                           else min(1f, scrollOffset.value / 400f)

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        // Collapsible Header
        Header(collapseFraction)

        // Leaderboard List
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = lerp(320.dp, 120.dp, collapseFraction).toPx()
                }
                .background(
                    Color(0xFF1A1A1A),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Leaderboard",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(leaderboard, key = { it.playerId }) { entry ->
                    LeaderboardItem(entry)
                }
            }
        }
    }
}

@Composable
fun Header(collapseFraction: Float) {
    val headerHeight = lerp(340.dp, 140.dp, collapseFraction)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFD84315), Color(0xFF121212))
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
            Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
                "GENESIS SEASON",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(Modifier.weight(1f))
            Text(
                "LEGENDS",
                color = Color(0xFFFF5722),
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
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
                        alpha = lerpFloat(1f, 0f, (collapseFraction * 1.5f).coerceAtMost(1f))
                        val scale = lerpFloat(1f, 0f, collapseFraction)
                        scaleX = scale
                        scaleY = scale
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color(0xFFFF5722), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                   Text("🔥", fontSize = 40.sp)
                }
                Text(
                    "LEGENDS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Stats Badges
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = lerp(24.dp, 80.dp, collapseFraction))
                .padding(horizontal = 16.dp)
                .graphicsLayer {
                    // Move to the left when collapsed
                    translationX = lerp(0.dp, (-80).dp, collapseFraction).toPx()
                    val scale = lerpFloat(1f, 0.8f, collapseFraction)
                    scaleX = scale
                    scaleY = scale
                },
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Badge(text = "718th", icon = "▶", color = Color(0xFFBF360C))
            Badge(text = "2100", icon = "🏆", color = Color(0xFFFFA000))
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
            Text(icon, color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.width(4.dp))
            Text(text, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
fun LeaderboardItem(entry: LeaderboardEntry) {
    val highlightColor by animateColorAsState(
        targetValue = if (entry.isUpdated) Color(0xFFFF5722).copy(alpha = 0.2f) else Color.Transparent,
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
             Text("👤", fontSize = 20.sp)
        }
        
        Spacer(Modifier.width(16.dp))
        
        Text(
            text = "${entry.rank}. ",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = entry.username,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🏆", fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = entry.score.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

fun getRankColor(rank: Int): Color = when(rank) {
    1 -> Color(0xFFD32F2F)
    2 -> Color(0xFFF57C00)
    3 -> Color(0xFFFBC02D)
    else -> Color(0xFF388E3C)
}
