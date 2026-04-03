package com.example.kidroots.ui.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kidroots.viewmodel.ChildViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildProfileTab(viewModel: ChildViewModel, navToHome: () -> Unit) {
    val userProfile by viewModel.userProfile.collectAsState()

    var editingName by remember(userProfile) { mutableStateOf(userProfile?.displayName ?: "") }
    var editingAgeGroup by remember(userProfile) { mutableStateOf(userProfile?.ageGroup ?: "") }
    var saving by remember { mutableStateOf(false) }

    var expandedMenu by remember { mutableStateOf(false) }

    val ageOptions = mapOf(
        "" to "Select your age group",
        "toddlers" to "Toddlers (2-4 years)",
        "lkg" to "LKG (5-6 years)",
        "primary" to "Primary (7-10 years)",
        "school-going" to "School-going (11-13 years)"
    )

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
                    Text("👤 Your Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 24.dp))

                    Text("Full Name", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                    OutlinedTextField(
                        value = editingName,
                        onValueChange = { editingName = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp).background(Color(0xFFFAFAFA)),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text("Email", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                    OutlinedTextField(
                        value = userProfile?.email ?: "",
                        onValueChange = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp).background(Color(0xFFF5F5F5)),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row {
                        Text("Age Group", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)
                        if (userProfile?.ageGroup.isNullOrBlank()) {
                            Text(" * Required", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = expandedMenu,
                        onExpandedChange = { expandedMenu = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp)
                    ) {
                        OutlinedTextField(
                            value = ageOptions[editingAgeGroup] ?: "Select your age group",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMenu) },
                            modifier = Modifier.menuAnchor().fillMaxWidth().background(Color(0xFFFAFAFA)),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedMenu,
                            onDismissRequest = { expandedMenu = false }
                        ) {
                            ageOptions.forEach { (key, label) ->
                                if (key.isNotEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            editingAgeGroup = key
                                            expandedMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            saving = true
                            viewModel.updateProfile(editingName, editingAgeGroup) {
                                saving = false
                                navToHome()
                            }
                        },
                        enabled = !saving && editingName.isNotBlank() && editingAgeGroup.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6B6BD6)),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (saving) "Saving..." else "Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
