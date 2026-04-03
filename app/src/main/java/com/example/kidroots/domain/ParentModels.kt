package com.example.kidroots.domain

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class GrowthRecord(
    val id: String = "",
    val age: Int = 0,
    val height: Double = 0.0,
    val weight: Double = 0.0,
    val bmi: Double = 0.0,
    val status: String = "Normal",
    @ServerTimestamp val timestamp: Date? = null
)

data class CommunityPost(
    val id: String = "",
    val uid: String = "",
    val displayName: String = "",
    val content: String = "",
    val likes: List<String> = emptyList(),
    val likesCount: Int = 0,
    @ServerTimestamp val timestamp: Date? = null
)

data class Vaccine(
    val name: String,
    val desc: String,
    val dueDate: Long,
    val done: Boolean
)
