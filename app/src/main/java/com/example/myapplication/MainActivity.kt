package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.data.SudokuLesson
import com.example.myapplication.ui.screens.MasterclassMapScreen
import com.example.myapplication.ui.screens.SudokuScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.util.PreferenceManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    MainContainer()
                }
            }
        }
    }
}

@Composable
fun MainContainer() {
    val context = LocalContext.current
    val prefManager = remember { PreferenceManager(context) }
    var unlockedDay by remember { mutableStateOf(prefManager.getUnlockedDay()) }
    var lastCompletionTime by remember { mutableStateOf(prefManager.getLastCompletionTime()) }
    var completedDays by remember { mutableStateOf(prefManager.getCompletedDays()) }
    var selectedLesson by remember { mutableStateOf<SudokuLesson?>(null) }

    if (selectedLesson == null) {
        MasterclassMapScreen(
            unlockedDay = unlockedDay,
            lastCompletionTime = lastCompletionTime,
            completedDays = completedDays,
            onDayClick = { lesson -> selectedLesson = lesson },
            onSkipCooldown = {
                prefManager.skipCooldown()
                lastCompletionTime = prefManager.getLastCompletionTime()
            }
        )
    } else {
        SudokuScreen(selectedLesson!!, onBack = { selectedLesson = null }, onVictory = { day ->
            prefManager.unlockNextDay(day)
            unlockedDay = prefManager.getUnlockedDay()
            lastCompletionTime = prefManager.getLastCompletionTime()
            completedDays = prefManager.getCompletedDays()
            selectedLesson = null
        })
    }
}
