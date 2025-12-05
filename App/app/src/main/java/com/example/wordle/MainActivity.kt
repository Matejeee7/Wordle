package com.example.wordle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.wordle.ui.theme.WordleTheme
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)

        enableEdgeToEdge()
        setContent {
            val viewModel: ThemeViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            WordleTheme(darkTheme = isDarkTheme) {
                WordleApp(viewModel)
            }
        }
    }
}

@Composable
fun WordleApp(themeViewModel: ThemeViewModel) {
    val navController = rememberNavController()
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        WordleNavHost(
            navController = navController,
            themeViewModel = themeViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun WordleNavHost(
    navController: NavHostController,
    themeViewModel: ThemeViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(navController)
        }
        composable("lessonSelection") {
            LessonSelectionScreen(navController = navController) { lessonId ->
                // default mode is COMPETITIVE
                navController.navigate("difficulty/$lessonId/COMPETITIVE")
            }
        }
        composable("lessonSelection?mode={mode}") { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "COMPETITIVE"
            LessonSelectionScreen(navController = navController) { lessonId ->
                navController.navigate("difficulty/$lessonId/$mode")
            }
        }
        composable("difficulty/{lessonId}/{mode}") { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            val mode = backStackEntry.arguments?.getString("mode") ?: "COMPETITIVE"
            DifficultyScreen(navController, lessonId, isCasual = mode == "CASUAL")
        }
        composable("game/{lessonId}/{difficulty}") { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "BEGINNER"
            GameScreen(navController = navController, lessonId = lessonId, difficulty = difficulty)
        }
        composable("casual/{lessonId}/{difficulty}") { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            val difficulty = backStackEntry.arguments?.getString("difficulty") ?: "BEGINNER"
            CasualGameScreen(navController = navController, lessonId = lessonId, difficulty = difficulty)
        }
        composable("practice") {
            PracticeGameScreen(navController)
        }
        composable("leaderboard") {
            LeaderboardScreen(navController)
        }
        composable("settings") {
            SettingsScreen(themeViewModel = themeViewModel, navController = navController)
        }
        composable("how_to_play") {
            HowToPlayScreen(navController = navController)
        }
    }
}
