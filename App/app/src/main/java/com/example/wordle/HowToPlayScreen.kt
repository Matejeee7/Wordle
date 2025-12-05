package com.example.wordle

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.navigation.NavController
import com.example.wordle.components.BackButtonAppBar

@Composable
fun HowToPlayScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        BackButtonAppBar(title = "How to Play", navController = navController)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "🎯 Your Goal",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Guess the correct word before time runs out. Each correct word gives you points!",
                style = MaterialTheme.typography.bodyLarge
            )

            HowToPlayItem(
                icon = Icons.Default.DateRange,
                title = "Time Limit",
                description = "Each session has a fixed amount of time (e.g. 3 minutes). Use your time wisely!"
            )

            HowToPlayItem(
                icon = Icons.Default.Build,
                title = "Attempts",
                description = "You get 8 guesses per word. Make each one count!"
            )

            HowToPlayItem(
                icon = null,
                title = "Tile Colors",
                description = "🟩 Green = correct letter & position\n🟨 Yellow = correct letter, wrong position\n⬜ Gray = letter not in the word"
            )

            HowToPlayItem(
                icon = Icons.Default.Star,
                title = "Hints",
                description = "You can use hints at specific attempts (3rd and 6th). Each hint reveals one letter and costs points."
            )

            HowToPlayItem(
                icon = null,
                title = "Lessons",
                description = "Words are grouped by lessons. Each lesson has a theme and difficulty."
            )
        }
    }
}

@Composable
fun HowToPlayItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    title: String,
    description: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                icon?.let {
                    Icon(imageVector = it, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
