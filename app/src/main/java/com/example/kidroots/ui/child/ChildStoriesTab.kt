package com.example.kidroots.ui.child

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.domain.Story
import com.example.kidroots.viewmodel.ChildViewModel

@Composable
fun ChildStoriesTab(viewModel: ChildViewModel) {
    var storyIdx by remember { mutableStateOf<Int?>(null) }
    var storyPage by remember { mutableStateOf(0) }

    if (storyIdx != null) {
        val story = viewModel.stories[storyIdx!!]
        val page = story.pages[storyPage]
        val isLast = storyPage == story.pages.size - 1

        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Button(
                onClick = { storyIdx = null; storyPage = 0 },
                modifier = Modifier.align(Alignment.Start).padding(bottom = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.5f), contentColor = Color.Black)
            ) {
                Text("← Back to Stories")
            }

            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "${story.value} · Page ${storyPage + 1} of ${story.pages.size}",
                        color = Color(0xFF6B6BD6),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Text(story.title, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1A1A2E), textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 24.dp))
                    Text(page.emoji, fontSize = 80.sp, modifier = Modifier.padding(bottom = 32.dp))
                    Text(page.text, fontSize = 18.sp, color = Color(0xFF333333), lineHeight = 28.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 32.dp))

                    if (isLast) {
                        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF0FAF5), RoundedCornerShape(14.dp)).padding(20.dp)) {
                            Column {
                                Text("🌟 Lesson Learned", color = Color(0xFF3AA67C), fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                                Text(story.lesson, fontSize = 15.sp, color = Color(0xFF444444), lineHeight = 24.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        if (storyPage > 0) {
                            OutlinedButton(
                                onClick = { storyPage -= 1 },
                                modifier = Modifier.height(50.dp).padding(end = 12.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("← Previous", fontWeight = FontWeight.Bold) }
                        }
                        
                        if (!isLast) {
                            Button(
                                onClick = { storyPage += 1 },
                                modifier = Modifier.height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B6BD6), contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Next →", fontWeight = FontWeight.Bold, color = Color.White) }
                        } else {
                            Button(
                                onClick = { storyIdx = null; storyPage = 0 },
                                modifier = Modifier.height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3AA67C), contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Finish Story 🎉", fontWeight = FontWeight.Bold, color = Color.White) }
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text("📖 Moral Stories", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1A1A2E))
            Text("Short stories that teach kindness, honesty, respect, and safety.", fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.padding(bottom = 24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(viewModel.stories) { i, story ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(story.colorStart))
                            .clickable { storyIdx = i; storyPage = 0 }
                            .padding(24.dp)
                    ) {
                        Column {
                            Text(story.emoji, fontSize = 40.sp, modifier = Modifier.padding(bottom = 12.dp))
                            Text(story.value.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B6BD6), letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 6.dp))
                            Text(story.title, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color(story.textColor), modifier = Modifier.padding(bottom = 8.dp), lineHeight = 22.sp)
                            Text("${story.pages.size} pages · Tap to read", fontSize = 13.sp, color = Color.DarkGray.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }
    }
}
