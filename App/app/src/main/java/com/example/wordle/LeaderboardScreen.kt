package com.example.wordle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.wordle.components.BackButtonAppBar
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

@Composable
fun LeaderboardScreen(navController: NavController) {
    val allLessons = listOf("Cloud Computing", "Robots and AI", "Safe Data Transfer", "Blockchain And Cryptocurrency")
    val allModes = listOf("COMPETITIVE", "CASUAL")
    val allDifficulties = listOf("BEGINNER", "INTERMEDIATE")

    var selectedLesson by remember { mutableStateOf(allLessons.first()) }
    var selectedMode by remember { mutableStateOf(allModes.first()) }
    var selectedDifficulty by remember { mutableStateOf(allDifficulties.first()) }
    var leaderboard by remember { mutableStateOf<List<PlayerScore>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    val gradientBackground = Brush.verticalGradient(
        colors = listOf(Color(0xFF1A2A3A), Color(0xFF345060))
    )

    LaunchedEffect(selectedLesson, selectedMode, selectedDifficulty) {
        loading = true
        try {
            val query = Firebase.firestore
                .collection("leaderboard")
                .whereEqualTo("lesson", selectedLesson)
                .whereEqualTo("mode", selectedMode)
                .whereEqualTo("difficulty", selectedDifficulty)
                .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()

            leaderboard = query.documents.mapNotNull { doc ->
                val name = doc.getString("name") ?: return@mapNotNull null
                val score = doc.getLong("score")?.toInt() ?: return@mapNotNull null
                PlayerScore(name, score)
            }
        } catch (e: Exception) {
            leaderboard = emptyList()
        } finally {
            loading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBackground)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BackButtonAppBar(title = "Leaderboard", navController = navController)

            Spacer(modifier = Modifier.height(8.dp))
            FilterDropdown("Lesson", allLessons, selectedLesson) { selectedLesson = it }
            Spacer(modifier = Modifier.height(10.dp))
            FilterDropdown("Mode", allModes, selectedMode) { selectedMode = it }
            Spacer(modifier = Modifier.height(10.dp))
            FilterDropdown("Difficulty", allDifficulties, selectedDifficulty) { selectedDifficulty = it }

            Spacer(modifier = Modifier.height(20.dp))

            if (loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color.White)
                }
            } else if (leaderboard.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No results for \"$selectedLesson\" [$selectedMode - $selectedDifficulty]", color = Color.White)
                }
            } else {
                Text(
                    "Top Players",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(leaderboard) { index, entry ->
                        LeaderboardItem(entry, index)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterDropdown(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
            ) {
                Text(selected)
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach {
                    DropdownMenuItem(
                        text = { Text(it) },
                        onClick = {
                            onSelect(it)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LeaderboardItem(entry: PlayerScore, index: Int) {
    val (color, medal) = when (index) {
        0 -> Color(0xFFFFD700) to "🥇"
        1 -> Color(0xFFC0C0C0) to "🥈"
        2 -> Color(0xFFCD7F32) to "🥉"
        else -> Color.White to "${index + 1}."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF263238)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(medal, style = MaterialTheme.typography.titleMedium, color = color, modifier = Modifier.padding(end = 8.dp))
            Text(entry.name, style = MaterialTheme.typography.bodyLarge, color = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                "${entry.score} pts",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = color
            )
        }
    }
}

data class PlayerScore(val name: String, val score: Int)
