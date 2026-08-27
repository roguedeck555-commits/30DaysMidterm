package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.MasterclassData
import com.example.myapplication.data.SudokuLesson
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterclassMapScreen(
    unlockedDay: Int,
    lastCompletionTime: Long,
    completedDays: Set<Int>,
    onDayClick: (SudokuLesson) -> Unit,
    onSkipCooldown: () -> Unit
) {
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { currentTime = System.currentTimeMillis(); delay(1000) } }

    val lessons = MasterclassData.lessons
    val pagerState = rememberPagerState(pageCount = { lessons.size })

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("30-Days of Sudoku", fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp) },
                actions = {
                    IconButton(onClick = onSkipCooldown) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Skip Cooldown", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Progress Header
            ProgressHeader(completedCount = completedDays.size, totalCount = lessons.size)

            Box(modifier = Modifier.weight(1f)) {
                CyberpunkBackground()

                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 48.dp),
                    pageSpacing = 16.dp,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val lesson = lessons[page]
                    val cooldownMillis = 24 * 60 * 60 * 1000L
                    val nextAvailableTime = lastCompletionTime + cooldownMillis
                    val remaining = nextAvailableTime - currentTime
                    val isInCooldown = lesson.day == unlockedDay && remaining > 0 && unlockedDay > 1
                    val isUnlocked = lesson.day <= unlockedDay && !isInCooldown
                    
                    MasterclassCard(
                        lesson = lesson,
                        isUnlocked = isUnlocked,
                        isCompleted = completedDays.contains(lesson.day),
                        cooldownText = if (isInCooldown) formatTime(remaining) else null,
                        onStart = { onDayClick(lesson) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProgressHeader(completedCount: Int, totalCount: Int) {
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Progress: $completedCount / $totalCount Completed",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun CyberpunkBackground() {
    Box(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxSize()) {
            repeat(10) {
                Spacer(Modifier.weight(1f).fillMaxHeight().border(0.5.dp, Color.Cyan.copy(alpha = 0.05f)))
            }
        }
        Column(Modifier.fillMaxSize()) {
            repeat(20) {
                Spacer(Modifier.fillMaxWidth().weight(1f).border(0.5.dp, Color.Cyan.copy(alpha = 0.05f)))
            }
        }
    }
}

@Composable
fun MasterclassCard(
    lesson: SudokuLesson,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    cooldownText: String?,
    onStart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(vertical = 16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DAY ${lesson.day}: ${lesson.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "(${if (lesson.difficulty < 35) "EASY" else if (lesson.difficulty < 45) "HARD" else "EXPERT"})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                // Completion Checkbox (Read-only)
                Checkbox(
                    checked = isCompleted,
                    onCheckedChange = null, // Disable manual toggle
                    enabled = false,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.outline,
                        disabledCheckedColor = MaterialTheme.colorScheme.primary,
                        disabledUncheckedColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(modifier = Modifier.height(180.dp).fillMaxWidth()) {
                androidx.compose.foundation.Image(
                    painter = painterResource(id = lesson.imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f).aspectRatio(1f).background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))) {
                    Column { repeat(9) { Row(Modifier.weight(1f)) { repeat(9) { Box(Modifier.weight(1f).fillMaxHeight().border(0.2.dp, Color.White.copy(alpha = 0.1f))) } } } }
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row {
                    Text(lesson.lessonIcon, fontSize = 32.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "WELCOME TO DAY ${lesson.day}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = lesson.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            if (isUnlocked) {
                Button(
                    onClick = onStart,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("START DAY ${lesson.day}", fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
            } else if (cooldownText != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("LOCKED: $cooldownText", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Text("Come back later to continue your journey.", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            } else {
                Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Color.Gray, modifier = Modifier.size(48.dp))
                Text("COMPLETE PREVIOUS DAYS", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

private fun formatTime(millis: Long): String {
    val s = (millis / 1000) % 60; val m = (millis / 60000) % 60; val h = (millis / 3600000) % 24
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}
