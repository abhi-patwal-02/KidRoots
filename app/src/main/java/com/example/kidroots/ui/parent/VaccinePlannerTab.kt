package com.example.kidroots.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.viewmodel.ParentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaccinePlannerTab(viewModel: ParentViewModel) {
    var dobTimestamp by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val vaccines by viewModel.vaccines.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column {
                Text("Vaccine Planner \uD83D\uDC89", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                Text("Track upcoming and completed vaccinations based on your child's date of birth.", fontSize = 14.sp, color = Color.Gray)
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Enter Baby's Date of Birth", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                        Column(modifier = Modifier.weight(1f)) {
                            val dateStr = dobTimestamp?.let { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it)) } ?: "Select Date"
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(dateStr)
                            }
                        }
                        Button(
                            onClick = {
                                dobTimestamp?.let { viewModel.runVaccinePlan(it) }
                            },
                            modifier = Modifier.height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B6BD6)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("View Plan")
                        }
                    }
                }
            }
        }

        if (vaccines.isNotEmpty()) {
            val pending = vaccines.filter { !it.done }
            val completed = vaccines.filter { it.done }

            if (pending.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("Upcoming Vaccines", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                            pending.forEach { v ->
                                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(v.dueDate))
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(36.dp).background(Color(0xFFFEF9C3), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Text("\uD83D\uDC89") }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(v.name, fontWeight = FontWeight.Bold)
                                        Text(v.desc, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Text(dateStr, color = Color(0xFFF59E0B), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Divider(color = Color(0xFFE8EAF0))
                            }
                        }
                    }
                }
            }

            if (completed.isNotEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text("Completed Vaccines", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                            completed.forEach { v ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(36.dp).background(Color(0xFFDCFCE7), RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Text("✅") }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(v.name, fontWeight = FontWeight.Bold)
                                        Text(v.desc, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Text("Completed", color = Color(0xFF3AA67C), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Divider(color = Color(0xFFE8EAF0))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dobTimestamp = datePickerState.selectedDateMillis
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
