package com.example.kidroots.ui.parent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NutritionTab() {
    val nutritionPlans = listOf(
        NutritionPlan(
            ageGroup = "0–6 Months \uD83C\uDF7C",
            meals = listOf(
                Meal("\uD83E\uDD31", "Breastfeeding", "Exclusive breastfeeding every 2–3 hours. No water or solids."),
                Meal("\uD83C\uDF76", "Formula", "If formula-fed, 60–90ml per feed for newborns."),
                Meal("\uD83D\uDCA4", "Night Feeds", "Normal to wake for feeds every 3–4 hrs.")
            ),
            tip = "Never introduce solid foods before 6 months. Milk is the complete nutrition source."
        ),
        NutritionPlan(
            ageGroup = "6–12 Months \uD83E\uDD63",
            meals = listOf(
                Meal("\uD83E\uDD55", "Pureed Veggies", "Start with single-ingredient purées — carrot, sweet potato."),
                Meal("\uD83C\uDF4C", "Soft Fruits", "Banana, cooked apple, pear. Mash well."),
                Meal("\uD83C\uDF3E", "Iron-Rich Cereals", "Iron-fortified rice cereal mixed with milk.")
            ),
            tip = "Introduce one new food every 3 days to check for allergies."
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Column {
                Text("Nutrition Guide \uD83E\uDD57", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                Text("Age-appropriate meal plans and healthy routine suggestions.", fontSize = 14.sp, color = Color.Gray)
            }
        }

        items(nutritionPlans) { plan ->
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(plan.ageGroup, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E), modifier = Modifier.padding(bottom = 16.dp))
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        plan.meals.forEach { meal ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(Color(0xFFF4F6FB), RoundedCornerShape(12.dp)).padding(16.dp)
                            ) {
                                Text(meal.emoji, fontSize = 26.sp, modifier = Modifier.padding(end = 12.dp))
                                Column {
                                    Text(meal.label, fontWeight = FontWeight.Bold, color = Color(0xFF1A1A2E))
                                    Text(meal.desc, fontSize = 13.sp, color = Color.DarkGray)
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF0FAF5), RoundedCornerShape(10.dp)).padding(14.dp)) {
                        Column {
                            Text("💡 Expert Tip", fontWeight = FontWeight.Bold, color = Color(0xFF3AA67C), fontSize = 13.sp)
                            Text(plan.tip, fontSize = 14.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

data class NutritionPlan(val ageGroup: String, val meals: List<Meal>, val tip: String)
data class Meal(val emoji: String, val label: String, val desc: String)
