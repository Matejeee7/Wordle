package com.example.wordle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wordle.components.BackButtonAppBar

@Composable
fun DifficultyScreen(
    navController: NavController,
    lessonId: String,
    isCasual: Boolean
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E1E2F), Color(0xFF121212))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                BackButtonAppBar(title = "🎯 Choose Difficulty", navController = navController)

                Text(
                    text = "Pick a level to start the challenge:",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )

                DifficultyButton(
                    label = "Beginner (≤6 letters)",
                    color = Color(0xFF4CAF50)
                ) {
                    val route = if (isCasual) {
                        "casual/$lessonId/BEGINNER"
                    } else {
                        "game/$lessonId/BEGINNER"
                    }
                    navController.navigate(route)
                }

                DifficultyButton(
                    label = "Intermediate (>6 letters)",
                    color = Color(0xFFFF9800)
                ) {
                    val route = if (isCasual) {
                        "casual/$lessonId/INTERMEDIATE"
                    } else {
                        "game/$lessonId/INTERMEDIATE"
                    }
                    navController.navigate(route)
                }
            }

            Text(
                text = "💡 You can always switch difficulty later.",
                fontSize = 14.sp,
                color = Color.LightGray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
fun DifficultyButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}
