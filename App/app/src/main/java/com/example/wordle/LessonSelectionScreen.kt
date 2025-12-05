package com.example.wordle

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.wordle.components.BackButtonAppBar

@Composable
fun LessonSelectionScreen(
    navController: NavController,
    onLessonSelected: (String) -> Unit
) {
    val lessons = listOf(
        Lesson(
            "Cloud Computing",
            {
                Icon(
                    painter = painterResource(id = R.drawable.cloud),
                    contentDescription = "Cloud",
                    tint = Color.White
                )
            },
            Color(0xFF64B5F6)
        ),
        Lesson(
            "Robots and AI",
            {
                Icon(
                    painter = painterResource(id = R.drawable.memory),
                    contentDescription = "AI",
                    tint = Color.White
                )
            },
            Color(0xFF9575CD)
        ),
        Lesson(
            "Safe Data Transfer",
            {
                Icon(
                    painter = painterResource(R.drawable.lock),
                    contentDescription = "Secure",
                    tint = Color.White
                )
            },
            Color(0xFF4DB6AC)
        ),
        Lesson(
            "Blockchain And Cryptocurrency",
            {
                Icon(
                    painter = painterResource(R.drawable.monetization),
                    contentDescription = "Blockchain",
                    tint = Color.White
                )
            },
            Color(0xFFFFB74D)
        )
    )

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(Color(0xFF1E1E2F), Color(0xFF121212))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BackButtonAppBar(title = "\uD83D\uDCDA Choose a Lesson", navController = navController)
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.fillMaxHeight()
            ) {
                lessons.forEach { lesson ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LessonCard(
                            title = lesson.title,
                            icon = lesson.icon,
                            backgroundColor = lesson.background,
                            onClick = { onLessonSelected(lesson.title) }
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lesson.title,
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LessonCard(
    title: String,
    icon: @Composable () -> Unit,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    val elevatedColor by animateColorAsState(
        targetValue = backgroundColor,
        label = "cardColorAnim"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = elevatedColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
    }
}

data class Lesson(
    val title: String,
    val icon: @Composable () -> Unit,
    val background: Color
)
