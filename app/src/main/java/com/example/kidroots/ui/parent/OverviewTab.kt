package com.example.kidroots.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.domain.GrowthRecord
import com.example.kidroots.viewmodel.ParentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OverviewTab(
    viewModel: ParentViewModel,
    onNavigateToTab: (String) -> Unit,
    onLogout: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val growthHistory by viewModel.growthHistory.collectAsState()
    val communityPosts by viewModel.communityPosts.collectAsState()

    val name = userProfile?.displayName?.split(" ")?.get(0) ?: "Parent"

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "Welcome back, $name 👋", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                    Text(text = "Here's a summary of your child's wellbeing today.", fontSize = 14.sp, color = Color.Gray)
                }
                TextButton(onClick = onLogout) {
                    Text("Sign Out", color = Color(0xFFE53E3E))
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(Modifier.weight(1f), growthHistory.size.toString(), "Growth Records", Color(0xFF6B6BD6))
                StatCard(Modifier.weight(1f), communityPosts.size.toString(), "Community Posts", Color(0xFF3AA67C))
                StatCard(Modifier.weight(1f), "2", "Vaccines Due", Color(0xFFF59E0B))
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Quick Actions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ActionButton(Modifier.weight(1f), "📈 Growth", onClick = { onNavigateToTab("growth") })
                        ActionButton(Modifier.weight(1f), "💉 Vaccines", onClick = { onNavigateToTab("vaccines") })
                        ActionButton(Modifier.weight(1f), "👥 Community", onClick = { onNavigateToTab("community") })
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Recent Activity", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                    
                    if (growthHistory.isEmpty()) {
                        Text("No activity yet. Run a growth check to get started!", color = Color.Gray, fontSize = 14.sp)
                    } else {
                        growthHistory.take(3).forEach { record ->
                            RecentActivityRow(record)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, value: String, label: String, barColor: Color) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(16.dp))
            .shadow(2.dp, RoundedCornerShape(16.dp))
    ) {
        Row(modifier = Modifier.matchParentSize()) {
            Box(modifier = Modifier.fillMaxHeight().width(4.dp).background(barColor, RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)))
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1A1A2E))
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ActionButton(modifier: Modifier = Modifier, label: String, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1A2E))
    }
}

@Composable
fun RecentActivityRow(record: GrowthRecord) {
    val formatter = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
    val dateString = record.timestamp?.let { formatter.format(it) } ?: "Just now"

    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("📈", fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
        Column {
            Text("Growth check — ${record.status} (BMI ${record.bmi}, Age ${record.age}y)", fontSize = 14.sp, color = Color(0xFF1A1A2E))
            Text(dateString, fontSize = 12.sp, color = Color.Gray)
        }
    }
}
