package com.example.kidroots.domain

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Quiz(
    val q: String,
    val opts: List<String>,
    val ans: Int,
    val xp: Int
)

data class StoryPage(
    val text: String,
    val emoji: String
)

data class Story(
    val title: String,
    val emoji: String,
    val colorStart: Long,
    val colorEnd: Long,
    val textColor: Long,
    val value: String,
    val pages: List<StoryPage>,
    val lesson: String
)

data class Assessment(
    val id: String = "",
    val childUid: String = "",
    val childName: String = "",
    val question: String = "",
    val correct: Boolean = false,
    val xpEarned: Int = 0,
    @ServerTimestamp val timestamp: Date? = null
)
