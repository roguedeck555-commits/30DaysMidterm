package com.example.myapplication.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.SudokuLesson
import com.example.myapplication.util.SudokuLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SudokuScreen(lesson: SudokuLesson, onBack: () -> Unit, onVictory: (Int) -> Unit) {
    var solvedBoard by remember { mutableStateOf<Array<IntArray>?>(null) }
    var currentBoard by remember { mutableStateOf<Array<IntArray>?>(null) }
    var isEditable by remember { mutableStateOf<Array<BooleanArray>?>(null) }
    var selectedCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showVictoryDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(lesson, solvedBoard == null) {
        if (solvedBoard == null) {
            isLoading = true
            withContext(Dispatchers.Default) {
                val solved = SudokuLogic.generateBoard()
                val (puzzle, editable) = SudokuLogic.createPuzzle(solved, lesson.difficulty)
                solvedBoard = solved
                currentBoard = puzzle.map { it.copyOf() }.toTypedArray()
                isEditable = editable
            }
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("GAME IN PROGRESS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("(DAY ${lesson.day})", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
                actions = {
                    if (!isLoading) {
                        IconButton(onClick = { currentBoard = solvedBoard!!.map { it.copyOf() }.toTypedArray(); showVictoryDialog = true }) {
                            Icon(Icons.Default.CheckCircle, "Solve", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isLoading) Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
        else Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Main Game Area
            Column(modifier = Modifier.weight(1f)) {
                // Animated Expandable Tip Card
                MasterclassTipCard(lesson.tip)

                SudokuGrid(
                    currentBoard!!, 
                    solvedBoard!!, 
                    isEditable!!, 
                    selectedCell
                ) { r, c -> 
                    selectedCell = r to c
                }

                Spacer(Modifier.height(24.dp))

                NumberRow { num ->
                    selectedCell?.let { (r, c) ->
                        if (isEditable!![r][c]) {
                            val new = currentBoard!!.map { it.copyOf() }.toTypedArray()
                            new[r][c] = num; currentBoard = new
                            if (checkVictory(currentBoard!!, solvedBoard!!)) showVictoryDialog = true
                        }
                    }
                }
            }

            Spacer(Modifier.width(16.dp))

            // Assist Tools Sidebar
            Column(
                modifier = Modifier
                    .width(72.dp)
                    .fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ASSIST TOOLS", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, color = Color.Gray)
                Spacer(Modifier.height(12.dp))
                
                ToolButton(Icons.Default.Search, "HIGHLIGHT")
                ToolButton(Icons.Default.ThumbUp, "SMART HINT")
                ToolButton(Icons.Default.Refresh, "UNDO")
                ToolButton(Icons.Default.Delete, "ERASE") {
                    selectedCell?.let { (r, c) ->
                        if (isEditable!![r][c]) {
                            val new = currentBoard!!.map { it.copyOf() }.toTypedArray()
                            new[r][c] = 0; currentBoard = new
                        }
                    }
                }
            }
        }
    }

    if (showVictoryDialog) AlertDialog(
        onDismissRequest = { }, 
        title = { Text("Amazing! 🥳") }, 
        text = { Text("You've mastered today's technical challenge!") },
        confirmButton = { Button(onClick = { showVictoryDialog = false; onVictory(lesson.day) }) { Text("Next Challenge") } }
    )
}

@Composable
fun MasterclassTipCard(tip: String) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .animateContentSize()
            .clickable { isExpanded = !isExpanded }
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Accent side bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            
            Column(modifier = Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Info, 
                        contentDescription = null, 
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "MASTERCLASS TIP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (isExpanded) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ToolButton(icon: ImageVector, label: String, onClick: () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(52.dp).border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
        Text(label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun SudokuGrid(
    board: Array<IntArray>, 
    solved: Array<IntArray>, 
    editable: Array<BooleanArray>, 
    selected: Pair<Int, Int>?, 
    onClick: (Int, Int) -> Unit
) {
    val selectedValue = selected?.let { board[it.first][it.second] } ?: 0
    val selectedRow = selected?.first ?: -1
    val selectedCol = selected?.second ?: -1
    val selectedBlockRow = if (selectedRow != -1) (selectedRow / 3) * 3 else -1
    val selectedBlockCol = if (selectedCol != -1) (selectedCol / 3) * 3 else -1

    Box(
        Modifier
            .aspectRatio(1f)
            .border(1.dp, Color.Black)
            .background(Color.Black)
    ) {
        Column {
            for (r in 0 until 9) Row(Modifier.weight(1f)) {
                for (c in 0 until 9) {
                    val isS = selectedRow == r && selectedCol == c
                    val isSameValue = selectedValue != 0 && board[r][c] == selectedValue
                    val isSameRC = selectedRow == r || selectedCol == c
                    val isSameBlock = r >= selectedBlockRow && r < selectedBlockRow + 3 && c >= selectedBlockCol && c < selectedBlockCol + 3
                    
                    val v = board[r][c]
                    val isError = v != 0 && editable[r][c] && v != solved[r][c]

                    val isAltBlock = ((r / 3) + (c / 3)) % 2 != 0
                    val defaultCellColor = if (isAltBlock) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface

                    val bgColor = when {
                        isS -> MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        isSameValue -> MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        isSameBlock -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        isSameRC -> MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                        else -> defaultCellColor
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(
                                start = if (c % 3 == 0 && c > 0) 1.5.dp else 0.5.dp, 
                                top = if (r % 3 == 0 && r > 0) 1.5.dp else 0.5.dp, 
                                end = 0.5.dp, 
                                bottom = 0.5.dp
                            )
                            .background(bgColor)
                            .clickable { onClick(r, c) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (v != 0) {
                            Text(
                                text = v.toString(), 
                                fontSize = 20.sp, 
                                fontWeight = if (editable[r][c]) FontWeight.Normal else FontWeight.Bold,
                                color = if (isError) MaterialTheme.colorScheme.error else if (editable[r][c]) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NumberRow(onNumberClick: (Int) -> Unit) {
    Column {
        val rows = listOf(1..5, 6..9)
        rows.forEach { range ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                range.forEach { i ->
                    Surface(
                        onClick = { onNumberClick(i) }, 
                        shape = RoundedCornerShape(8.dp), 
                        color = MaterialTheme.colorScheme.surfaceVariant, 
                        modifier = Modifier.weight(1f).aspectRatio(1f).border(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center) { 
                            Text(i.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) 
                        }
                    }
                }
                if (range.count() < 5) {
                    repeat(5 - range.count()) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

fun checkVictory(c: Array<IntArray>, s: Array<IntArray>): Boolean {
    for (r in 0 until 9) for (col in 0 until 9) if (c[r][col] != s[r][col]) return false
    return true
}
