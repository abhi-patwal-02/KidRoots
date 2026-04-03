package com.example.kidroots.ui.child

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.viewmodel.ChildViewModel

@Composable
fun ChildHomeTab(viewModel: ChildViewModel, navTo: (String) -> Unit) {
    val userProfile by viewModel.userProfile.collectAsState()
    val name = userProfile?.displayName?.split(" ")?.get(0) ?: "Explorer"

    val xp by viewModel.xp.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF6B6BD6), Color(0xFFEC4899))))
                    .padding(32.dp)
            ) {
                Column {
                    Text("Hi, $name! 🌟", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("You're on a ${viewModel.streak}-day learning streak. Keep it up!", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))
                    
                    Box(modifier = Modifier.padding(top = 16.dp).background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(30.dp)).padding(horizontal = 16.dp, vertical = 6.dp)) {
                        Text("Level ${viewModel.level} Explorer ✨", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ActivityCard(Modifier.weight(1f), "🧠", "Daily Quiz", "Earn XP with every question", listOf(Color(0xFF6B6BD6), Color(0xFF8B5CF6))) { navTo("quiz") }
                ActivityCard(Modifier.weight(1f), "🏆", "Achievements", "${viewModel.level} badges earned", listOf(Color(0xFFF59E0B), Color(0xFFEF4444))) { /* Badges handled in home bottom */ }
            }
        }
        
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ActivityCard(Modifier.weight(1f), "📖", "Story Mode", "${viewModel.stories.size} stories about values", listOf(Color(0xFF3AA67C), Color(0xFF06B6D4))) { navTo("stories") }
                ActivityCard(Modifier.weight(1f), "🎨", "Creative Zone", "Coming soon!", listOf(Color(0xFFEC4899), Color(0xFFF43F5E))) {}
            }
        }
        
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("🏆 Your Badges", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Badge("🔥 3-Day", true)
                        Badge("🧠 Quiz", xp >= 100)
                        Badge("⚡ 100 XP", xp >= 100)
                        Badge("📖 Books", xp >= 200)
                    }
                    
                    Box(modifier = Modifier.fillMaxWidth().padding(top = 24.dp).background(Color(0xFFF4F6FB), RoundedCornerShape(12.dp)).padding(16.dp)) {
                        Column {
                            Text("Total XP: ${xp}", fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                            Text("${100 - viewModel.progress} XP more to reach Level ${viewModel.level + 1}", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityCard(modifier: Modifier = Modifier, emoji: String, title: String, sub: String, colors: List<Color>, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors))
            .clickable { onClick() }
            .padding(22.dp)
        
    ) {
        Column {
            Text(emoji, fontSize = 30.sp, modifier = Modifier.padding(bottom = 8.dp))
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(sub, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
fun Badge(label: String, earned: Boolean) {
    val bg = if (earned) Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500))) else Brush.linearGradient(listOf(Color(0xFFEEEEEE), Color(0xFFEEEEEE)))
    val color = if (earned) Color(0xFF7C4700) else Color.Gray

    Box(modifier = Modifier.background(bg, RoundedCornerShape(30.dp)).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}
