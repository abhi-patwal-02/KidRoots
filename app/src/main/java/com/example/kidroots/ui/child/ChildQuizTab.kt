package com.example.kidroots.ui.child

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.viewmodel.ChildViewModel

@Composable
fun ChildQuizTab(viewModel: ChildViewModel) {
    var qIdx by remember { mutableStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var answered by remember { mutableStateOf(false) }

    val quizList = viewModel.quizzes
    val currentQuiz = quizList[qIdx]

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        "QUESTION ${qIdx + 1} OF ${quizList.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B6BD6),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Text(
                        currentQuiz.q,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1A2E),
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    currentQuiz.opts.forEachIndexed { i, opt ->
                        val isCorrectAns = i == currentQuiz.ans
                        val isSelected = i == selected

                        val bgColor = if (answered && isCorrectAns) Color(0xFFDCFCE7)
                                      else if (answered && isSelected && !isCorrectAns) Color(0xFFFEE2E2)
                                      else if (isSelected) Color(0xFFF0EFFF)
                                      else Color.White
                        val textColor = if (answered && isCorrectAns) Color(0xFF16A34A)
                                        else if (answered && isSelected && !isCorrectAns) Color(0xFFDC2626)
                                        else Color(0xFF333333)
                        val borderColor = if (answered && isCorrectAns) Color(0xFF16A34A)
                                          else if (answered && isSelected && !isCorrectAns) Color(0xFFDC2626)
                                          else if (isSelected) Color(0xFF6B6BD6)
                                          else Color(0xFFE0E0E0)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bgColor)
                                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable(enabled = !answered) {
                                    selected = i
                                    answered = true
                                    viewModel.submitAnswer(qIdx, i)
                                }
                                .padding(16.dp)
                        ) {
                            Text(opt, color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }

                    if (answered) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val isCorrect = selected == currentQuiz.ans
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isCorrect) Color(0xFFDCFCE7) else Color(0xFFFEE2E2), RoundedCornerShape(12.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                if (isCorrect) "🎉 Correct! +${currentQuiz.xp} XP" else "❌ Not quite! The answer was \"${currentQuiz.opts[currentQuiz.ans]}\"",
                                color = if (isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Button(
                            onClick = {
                                qIdx = (qIdx + 1) % quizList.size
                                selected = null
                                answered = false
                            },
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B6BD6))
                        ) {
                            Text("Next Question →", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}
