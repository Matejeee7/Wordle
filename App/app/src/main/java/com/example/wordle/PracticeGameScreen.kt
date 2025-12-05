package com.example.wordle

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import kotlin.math.min

@Composable
fun PracticeGameScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1B2A))
    ) {
        BackButtonAppBar(title = "Practice Mode", navController = navController)
        PracticeGameContent(maxAttempts = 8)
    }
}

@Composable
fun PracticeGameContent(maxAttempts: Int) {
    var targetWord by remember { mutableStateOf<String?>(null) }
    var allWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var guesses by remember { mutableStateOf(List(maxAttempts) { "" }) }
    var currentAttempt by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }
    var gameOver by remember { mutableStateOf(false) }
    var gameWon by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var revealedIndices by remember { mutableStateOf(mutableListOf<Int>()) }
    var lastWord by remember { mutableStateOf<String?>(null) }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val maxTileSize = 48.dp
    val horizontalPadding = 32.dp
    val spacing = 6.dp
    val targetLength = targetWord?.length ?: 6
    val calculatedSize = (screenWidth - horizontalPadding - (spacing * (targetLength - 1))) / targetLength
    val tileSize: Dp = min(calculatedSize, maxTileSize)
    val fontSize: TextUnit = when {
        tileSize >= 45.dp -> 22.sp
        tileSize >= 35.dp -> 18.sp
        else -> 14.sp
    }

    fun revealHint() {
        if (targetWord == null) return
        val unrevealed = targetWord!!.indices.filter { it !in revealedIndices }
        if (unrevealed.isNotEmpty()) {
            val randomIndex = unrevealed.random()
            revealedIndices = (revealedIndices + randomIndex).toMutableList()
        }
    }

    LaunchedEffect(Unit) {
        loading = true
        try {
            val snapshot = Firebase.firestore.collection("words").get().await()
            val mergedList = mutableListOf<String>()
            snapshot.documents.forEach { doc ->
                val words = doc.get("words") as? List<*>
                if (!words.isNullOrEmpty()) {
                    mergedList.addAll(words.mapNotNull { it?.toString()?.uppercase() })
                }
            }
            allWords = mergedList
        } catch (e: Exception) {
            println("❌ Greška: ${e.message}")
        } finally {
            loading = false
        }
    }

    LaunchedEffect(targetWord, allWords) {
        if (targetWord == null && allWords.isNotEmpty()) {
            val newWord = allWords.random()
            targetWord = newWord
            guesses = List(maxAttempts) { "" }
            currentAttempt = 0
            input = ""
            gameOver = false
            gameWon = false
            revealedIndices = mutableListOf()
        }
    }

    if (targetWord == null || loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PRACTICE MODE",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .background(color = Color(0xFFFF9800), shape = MaterialTheme.shapes.medium)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            lastWord?.let {
                Text(
                    text = "Previous word: $it",
                    color = Color.LightGray,
                    fontSize = 16.sp
                )
            }

            repeat(maxAttempts) { attempt ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    val guess = guesses[attempt]
                    repeat(targetWord!!.length) { index ->
                        val char = when {
                            guess.getOrNull(index) != null -> guess[index].toString()
                            index in revealedIndices -> targetWord!![index].toString()
                            else -> ""
                        }
                        val color = if (index in revealedIndices) Color(0xFF42A5F5) else getPracticeTileColor(guess, targetWord!!, index)
                        Box(
                            modifier = Modifier
                                .size(tileSize)
                                .clip(MaterialTheme.shapes.small)
                                .background(color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = char, fontSize = fontSize, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (!gameOver) {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.length <= targetWord!!.length) {
                            input = it.uppercase()
                        }
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(capitalization = KeyboardCapitalization.Characters),
                    label = { Text("Enter your guess", color = Color.White) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF64B5F6),
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            } else {
                Text(
                    text = if (gameWon) "🎉 Correct!" else "❌ The word was: $targetWord",
                    fontSize = 20.sp,
                    color = if (gameWon) CongratsGreen else Color.Red
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!gameOver) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            if (input.length == targetWord!!.length) {
                                guesses = guesses.toMutableList().also { it[currentAttempt] = input }
                                if (input == targetWord) {
                                    gameWon = true
                                    gameOver = true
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

                    OutlinedButton(onClick = { revealHint() }) {
                        Text("Hint")
                    }

                    OutlinedButton(onClick = {
                        lastWord = targetWord
                        targetWord = null
                    }) {
                        Text("Next word")
                    }
                }
            } else {
                Button(onClick = {
                    lastWord = targetWord
                    targetWord = null
                }) {
                    Text("Next word")
                }
            }
        }
    }
}

fun getPracticeTileColor(guess: String, target: String, index: Int): Color {
    val guessChar = guess.getOrNull(index) ?: return Color(0xFF9E9E9E)
    if (index >= target.length) return Color(0xFF9E9E9E)
    return when {
        guessChar == target[index] -> Color(0xFF4CAF50)
        guessChar in target -> Color(0xFFFFEB3B)
        else -> Color(0xFFB0BEC5)
    }
}
