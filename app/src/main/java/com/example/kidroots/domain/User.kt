package com.example.kidroots.domain

import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class User(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "parent",
    val ageGroup: String = "",
    val xp: Int = 0,
    @ServerTimestamp val createdAt: Date? = null
)
