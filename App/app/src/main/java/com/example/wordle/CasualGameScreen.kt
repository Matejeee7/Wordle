package com.example.wordle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wordle.components.BackButtonAppBar
import com.example.wordle.ui.theme.CongratsGreen
import com.example.wordle.ui.theme.DarkPurple
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

@Composable
fun CasualGameScreen(
    navController: NavController,
    lessonId: String,
    difficulty: String = "BEGINNER"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF2A2A3D))
    ) {
        BackButtonAppBar(title = "Casual Mode", navController = navController)
        CasualGameContent(navController, maxAttempts = 8, lessonId = lessonId, difficulty = difficulty)
    }
}

@Composable
fun CasualGameContent(navController: NavController, maxAttempts: Int, lessonId: String, difficulty: String) {
    var targetWord by remember { mutableStateOf<String?>(null) }
    var availableWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var guesses by remember { mutableStateOf(List(maxAttempts) { "" }) }
    var currentAttempt by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var gameOver by remember { mutableStateOf(false) }
    var gameWon by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var score by remember { mutableIntStateOf(0) }

    var showSaveDialog by remember { mutableStateOf(false) }
    var playerName by remember { mutableStateOf("") }
    var savedScore by remember { mutableStateOf(false) }

    var revealedIndices by remember { mutableStateOf(mutableListOf<Int>()) }
    var hintsUsed by remember { mutableIntStateOf(0) }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val maxTileSize = 48.dp
    val horizontalPadding = 32.dp
    val spacing = 4.dp
    val targetLength = targetWord?.length ?: 6
    val calculatedSize = (screenWidth - horizontalPadding - (spacing * (targetLength - 1))) / targetLength
    val tileSize: Dp = min(calculatedSize, maxTileSize)
    val fontSize: TextUnit = when {
        tileSize >= 45.dp -> 22.sp
        tileSize >= 35.dp -> 18.sp
        else -> 14.sp
    }

    // Hint funkcija - ne dira score, samo povećava hintsUsed
    fun revealHint() {
        if (targetWord == null) return
        val unrevealed = targetWord!!.indices.filter { it !in revealedIndices }
        if (unrevealed.isNotEmpty() && hintsUsed < 5) {
            val randomIndex = unrevealed.random()
            revealedIndices.add(randomIndex)
            hintsUsed++
        }
    }

    LaunchedEffect(lessonId, difficulty) {
        loading = true
        try {
            val db = Firebase.firestore
            val doc = db.collection("words").document(lessonId).get().await()
            val wordsList = doc.get("words") as? List<*>
            if (!wordsList.isNullOrEmpty()) {
                availableWords = wordsList
                    .mapNotNull { it?.toString()?.uppercase() }
                    .filter {
                        if (difficulty == "BEGINNER") it.length <= 6 else it.length > 6
                    }
            }
        } catch (e: Exception) {
            println("❌ Greška: ${e.message}")
        } finally {
            loading = false
        }
    }

    LaunchedEffect(targetWord, availableWords) {
        if (targetWord == null && availableWords.isNotEmpty()) {
            val newList = availableWords.toMutableList()
            val newWord = newList.random()
            newList.remove(newWord)
            targetWord = newWord
            availableWords = newList
            guesses = List(maxAttempts) { "" }
            currentAttempt = 0
            input = ""
            gameOver = false
            gameWon = false
            revealedIndices = mutableListOf()
            hintsUsed = 0
        } else if (availableWords.isEmpty() && targetWord == null && score > 0 && !savedScore) {
            showSaveDialog = true
        }
    }

    if (targetWord == null && !loading && availableWords.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No more words! Final Score: $score", fontSize = 22.sp, color = Color.White)
        }
        return
    }

    if (targetWord == null || loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, shape = MaterialTheme.shapes.medium)
                    .background(Color(0xFF81C784), shape = MaterialTheme.shapes.medium)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lessonId.uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Text("Score: $score", fontSize = 18.sp, color = Color.White)

            repeat(maxAttempts) { attempt ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val guess = guesses[attempt]
                    repeat(targetWord!!.length) { index ->
                        val char = when {
                            guess.getOrNull(index) != null -> guess[index].toString()
                            index in revealedIndices -> targetWord!![index].toString()
                            else -> ""
                        }
                        val color = getTileColorSafe(guess, targetWord!!, index, revealedIndices)
                        Box(
                            modifier = Modifier
                                .size(tileSize)
                                .border(2.dp, Color.Gray)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = char, fontSize = fontSize, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!gameOver) {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.length <= targetWord!!.length) {
                            input = it.uppercase()
                        }
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Characters),
                    label = { Text("Type a word.", color = Color.White) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.Gray,
                        cursorColor = Color.White
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            if (input.length == targetWord!!.length) {
                                guesses = guesses.toMutableList().also { it[currentAttempt] = input }
                                if (input == targetWord) {
                                    gameWon = true
                                    gameOver = true
                                    // Score = 1000 - attempts*100 - hints*20
                                    val wordScore = (1000 - (currentAttempt * 100) - hintsUsed * 20).coerceAtLeast(0)
                                    score += wordScore
                                } else if (currentAttempt + 1 == maxAttempts) {
                                    gameOver = true
                                } else {
                                    currentAttempt++
                                }
                                input = ""
                            }
                        },
                        enabled = input.length == targetWord!!.length
                    ) {
                        Text("Confirm")
                    }

                    OutlinedButton(onClick = { gameOver = true }) {
                        Text("Skip")
                    }

                    if (hintsUsed < 5) {
                        OutlinedButton(onClick = { revealHint() }) {
                            Text("Hint (${5 - hintsUsed} left)")
                        }
                    }

                    Button(onClick = { showSaveDialog = true }) {
                        Text("✔\uFE0F")
                    }
                }
            } else {
                Text(
                    text = if (gameWon) "🎉 Correct! Score for this word: ${(1000 - (currentAttempt * 100) - hintsUsed * 20).coerceAtLeast(0)}"
                    else "😥 The word was: $targetWord",
                    fontSize = 20.sp,
                    color = if (gameWon) CongratsGreen else Color.Red
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (availableWords.isNotEmpty()) {
                    Button(onClick = { targetWord = null }) {
                        Text("Next word")
                    }
                } else {
                    Button(onClick = { showSaveDialog = true }) {
                        Text("Finish")
                    }
                }
            }
        }
    }

    if (showSaveDialog && !savedScore) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    if (playerName.isNotBlank()) {
                        val data = hashMapOf(
                            "name" to playerName,
                            "score" to score,
                            "lesson" to lessonId,
                            "mode" to "CASUAL",
                            "difficulty" to difficulty,
                            "timestamp" to FieldValue.serverTimestamp()
                        )
                        Firebase.firestore.collection("leaderboard").add(data)
                        savedScore = true
                        showSaveDialog = false
                        navController.popBackStack("home", false)
                    }
                }) {
                    Text("Save")
                }
            },
            title = { Text("Save your score") },
            text = {
                Column {
                    Text("Enter your name:")
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { playerName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

fun getTileColorSafe(guess: String, target: String, index: Int, revealed: List<Int>): Color {
    if (index >= target.length) return Color(0xFF9E9E9E)
    if (index in revealed) return Color(0xFF42A5F5)
    val guessChar = guess.getOrNull(index) ?: return Color(0xFF9E9E9E)
    return when {
        guessChar == target[index] -> Color(0xFF4CAF50)
        guessChar in target -> Color(0xFFFFEB3B)
        else -> Color(0xFFB0BEC5)
    }
}
