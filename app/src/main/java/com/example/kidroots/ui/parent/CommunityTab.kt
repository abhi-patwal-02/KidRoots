package com.example.kidroots.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.viewmodel.ParentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommunityTab(viewModel: ParentViewModel) {
    var newPostContent by remember { mutableStateOf("") }
    val communityPosts by viewModel.communityPosts.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column {
                Text("Community \uD83D\uDC65", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                Text("Share experiences, ask questions, and learn from other parents.", fontSize = 14.sp, color = Color.Gray)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Share with the Community", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 12.dp))
                    OutlinedTextField(
                        value = newPostContent,
                        onValueChange = { newPostContent = it },
                        placeholder = { Text("Share a parenting tip or question...", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color(0xFFFAFAFE), unfocusedContainerColor = Color(0xFFFAFAFE))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (newPostContent.isNotBlank()) {
                                viewModel.submitPost(newPostContent)
                                newPostContent = ""
                            }
                        },
                        enabled = newPostContent.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B6BD6)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Share with Community")
                    }
                }
            }
        }

        if (communityPosts.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    Text("No posts yet. Be the first to share! 🌱", color = Color.Gray, fontSize = 15.sp)
                }
            }
        } else {
            items(communityPosts) { post ->
                val dateStr = post.timestamp?.let { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(it) } ?: "just now"
                val isLiked = userProfile?.uid?.let { post.likes.contains(it) } == true

                Card(
                    modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(Color(0xFF6B6BD6), Color(0xFF8B5CF6)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(post.displayName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(post.displayName, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                                Text(dateStr, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        
                        Text(post.content, fontSize = 15.sp, color = Color.DarkGray, modifier = Modifier.padding(bottom = 16.dp))
                        
                        Divider(color = Color(0xFFE8EAF0))
                        
                        Row(modifier = Modifier.padding(top = 12.dp).clickable { viewModel.toggleLike(post) }, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isLiked) "❤️" else "🤍", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${post.likesCount} ${if (post.likesCount == 1) "like" else "likes"}", fontSize = 14.sp, color = if (isLiked) Color(0xFFEF4444) else Color.Gray, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
