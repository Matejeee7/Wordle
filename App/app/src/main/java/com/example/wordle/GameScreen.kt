package com.example.wordle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import kotlin.math.min

@Composable
fun GameScreen(
    navController: NavController,
    lessonId: String,
    difficulty: String = "BEGINNER"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1B2F))
    ) {
        BackButtonAppBar(title = "Competitive Mode", navController = navController)
        GameContent(navController, maxAttempts = 8, lessonId = lessonId, difficulty = difficulty)
    }
}

@Composable
fun GameContent(
    navController: NavController,
    maxAttempts: Int,
    lessonId: String,
    difficulty: String
) {
    var targetWord by remember { mutableStateOf<String?>(null) }
    var allWords by remember { mutableStateOf<List<String>>(emptyList()) }
    var guesses by remember { mutableStateOf(List(maxAttempts) { "" }) }
    var currentAttempt by remember { mutableIntStateOf(0) }
    var input by rememberSaveable { mutableStateOf("") }
    var gameWon by remember { mutableStateOf(false) }
    var wordDone by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(180) }
    var timerStarted by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var playerName by rememberSaveable { mutableStateOf("") }
    var savedScore by remember { mutableStateOf(false) }
    val revealedIndices = remember { mutableStateListOf<Int>() }
    var hintsUsed by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val maxTileSize = 48.dp
    val horizontalPadding = 32.dp
    val spacing = 6.dp

    val targetLength = targetWord?.length ?: 6
    val calculatedSize = (screenWidth - horizontalPadding - (spacing * (targetLength - 1))) / targetLength
    val tileSize = min(calculatedSize, maxTileSize)
    val fontSize: TextUnit = when {
        tileSize >= 45.dp -> 22.sp
        tileSize >= 35.dp -> 18.sp
        else -> 14.sp
    }

    LaunchedEffect(timerStarted) {
        if (timerStarted && timeLeft > 0) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            showSaveDialog = true
        }
    }

    fun revealHint() {
        targetWord?.let { word ->
            val unrevealed = word.indices.filterNot { it in revealedIndices }
            if (unrevealed.isNotEmpty()) {
                val index = unrevealed.random()
                revealedIndices.add(index)
                if (score >= 20) score -= 20
                hintsUsed++
            }
        }
    }

    suspend fun loadWordsFromFirebase() {
        try {
            val snapshot = Firebase.firestore.collection("words").document(lessonId).get().await()
            val words = snapshot.get("words") as? List<*>
            allWords = words?.mapNotNull { it?.toString()?.uppercase() }
                ?.filter {
                    if (difficulty == "BEGINNER") it.length <= 6 else it.length > 6
                } ?: emptyList()
        } catch (e: Exception) {
            allWords = emptyList()
        }
        loading = false
    }

    fun loadNextWord() {
        if (allWords.isEmpty()) {
            showSaveDialog = true
            return
        }
        val newWord = allWords.random()
        allWords = allWords - newWord
        targetWord = newWord
        guesses = List(maxAttempts) { "" }
        currentAttempt = 0
        input = ""
        gameWon = false
        wordDone = false
        revealedIndices.clear()
        hintsUsed = 0
    }

    LaunchedEffect(Unit) {
        loadWordsFromFirebase()
    }

    LaunchedEffect(allWords) {
        if (targetWord == null && allWords.isNotEmpty()) {
            loadNextWord()
        }
    }

    if (loading || targetWord == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = lessonId.uppercase(),
                color = Color(0xFF42A5F5),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .background(Color(0xFF0D47A1), shape = MaterialTheme.shapes.medium)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("⏳ ${timeLeft / 60}:${(timeLeft % 60).toString().padStart(2, '0')}", color = Color.White)
                Text("🏆 $score pts", color = Color.White)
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
                        val color = if (index in revealedIndices) Color(0xFF42A5F5)
                        else getTileColor(guess, targetWord!!, index)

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

            if (!wordDone) {
                OutlinedTextField(
                    value = input,
                    onValueChange = {
                        if (it.length <= targetWord!!.length) {
                            input = it.uppercase()
                            if (!timerStarted && it.isNotBlank()) timerStarted = true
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
                    text = if (gameWon) "🎉 Correct! The word was: $targetWord" else "❌ The word was: $targetWord",
                    color = if (gameWon) CongratsGreen else Color.Red,
                    fontSize = 18.sp
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!wordDone) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = {
                            if (input.length == targetWord!!.length) {
                                guesses = guesses.toMutableList().also { it[currentAttempt] = input }
                                if (input == targetWord) {
                                    gameWon = true
                                    score += (1000 - (currentAttempt * 100)).coerceAtLeast(0)
                                    wordDone = true
                                } else if (currentAttempt + 1 == maxAttempts) {
                                    wordDone = true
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

                    OutlinedButton(onClick = {
                        wordDone = true
                        gameWon = false
                    }) {
                        Text("Skip")
                    }

                    if (((currentAttempt == 2 && hintsUsed == 0) || (currentAttempt == 5 && hintsUsed == 1)) && hintsUsed < 2) {
                        OutlinedButton(onClick = { revealHint() }) {
                            Text("Hint (-20)")
                        }
                    }
                }
            } else {
                Button(onClick = {
                    loadNextWord()
                }) {
                    Text("Next Word")
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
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
                            "mode" to "COMPETITIVE",
                            "difficulty" to difficulty,
                            "timestamp" to FieldValue.serverTimestamp()
                        )
                        Firebase.firestore.collection("leaderboard").add(data)
                        savedScore = true
                        showSaveDialog = false
                        navController.popBackStack("home", inclusive = false)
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

fun getTileColor(guess: String, target: String, index: Int): Color {
    val guessChar = guess.getOrNull(index) ?: return Color(0xFF9E9E9E)
    return when {
        guessChar == target[index] -> Color(0xFF4CAF50)
        guessChar in target -> Color(0xFFFFEB3B)
        else -> Color(0xFFB0BEC5)
    }
}
