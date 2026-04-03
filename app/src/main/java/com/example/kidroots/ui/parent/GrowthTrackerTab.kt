package com.example.kidroots.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.domain.GrowthRecord
import com.example.kidroots.viewmodel.ParentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GrowthTrackerTab(viewModel: ParentViewModel) {
    var age by remember { mutableStateOf("1") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var currentResult by remember { mutableStateOf<GrowthRecord?>(null) }

    val growthHistory by viewModel.growthHistory.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column {
                Text(text = "Growth Tracker \uD83D\uDCC8", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                Text(text = "WHO-standard analysis of your child's height and weight.", fontSize = 14.sp, color = Color.Gray)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Enter Child's Measurements", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MeasurementField(Modifier.weight(1f), "Age (years)", age) { age = it }
                        MeasurementField(Modifier.weight(1f), "Height (cm)", height) { height = it }
                        MeasurementField(Modifier.weight(1f), "Weight (kg)", weight) { weight = it }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            val a = age.toIntOrNull() ?: 1
                            val h = height.toDoubleOrNull() ?: 0.0
                            val w = weight.toDoubleOrNull() ?: 0.0
                            viewModel.runGrowthTracker(a, h, w) {
                                currentResult = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B6BD6)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Analyze & Save Growth", fontWeight = FontWeight.Bold)
                    }

                    // Result Box
                    currentResult?.let { record ->
                        val isNormal = record.status == "Normal"
                        val isOverweight = record.status == "Overweight"
                        val bgColor = if (isNormal) Color(0xFFF0FAF5) else if (isOverweight) Color(0xFFFFF8EC) else Color(0xFFFFF5F5)
                        val borderColor = if (isNormal) Color(0xFF3AA67C) else if (isOverweight) Color(0xFFF59E0B) else Color(0xFFEF4444)
                        
                        Box(modifier = Modifier.padding(top = 16.dp).fillMaxWidth().background(bgColor, RoundedCornerShape(12.dp)).padding(16.dp)) {
                            Column {
                                Text(record.status, color = borderColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("BMI: ${record.bmi}", fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(if(isNormal) "All is well" else "Action required based on standards", fontSize = 14.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        if (growthHistory.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Growth History", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                        growthHistory.forEach { h ->
                            val formatter = SimpleDateFormat("dd MMM, yyyy", Locale.getDefault())
                            val dateString = h.timestamp?.let { formatter.format(it) } ?: "Just now"
                            
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("${h.age}y - ${h.height}cm, ${h.weight}kg", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(dateString, fontSize = 12.sp, color = Color.Gray)
                                }
                                Text("BMI: ${h.bmi}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(color = Color(0xFFE8EAF0))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MeasurementField(modifier: Modifier = Modifier, label: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = modifier) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color(0xFFFAFAFE), unfocusedContainerColor = Color(0xFFFAFAFE))
        )
    }
}
