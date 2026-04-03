package com.example.kidroots.data

import com.example.kidroots.domain.Assessment
import com.example.kidroots.domain.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ChildRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun getCurrentUserProfile(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val doc = db.collection("users").document(uid).get().await()
            doc.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateProfile(displayName: String, ageGroup: String) {
        val uid = auth.currentUser?.uid ?: return
        val updates = mutableMapOf<String, Any>()
        if (displayName.isNotBlank()) updates["displayName"] = displayName
        if (ageGroup.isNotBlank()) updates["ageGroup"] = ageGroup
        
        if (updates.isNotEmpty()) {
            db.collection("users").document(uid).update(updates).await()
        }
    }

    suspend fun addXp(amount: Int): Int {
        val uid = auth.currentUser?.uid ?: return 0
        val docRef = db.collection("users").document(uid)
        return try {
            val doc = docRef.get().await()
            val currentXp = doc.getLong("xp")?.toInt() ?: 0
            val newXp = currentXp + amount
            docRef.update("xp", newXp).await()
            newXp
        } catch (e: Exception) {
            0
        }
    }

    suspend fun saveAssessment(childName: String, question: String, correct: Boolean, xpEarned: Int) {
        val uid = auth.currentUser?.uid ?: return
        val assessment = Assessment(
            childUid = uid,
            childName = childName,
            question = question,
            correct = correct,
            xpEarned = xpEarned,
            timestamp = null
        )
        try {
            db.collection("assessments").add(assessment).await()
        } catch (e: Exception) {
            e.printStackTrace() // Prevents app crash if Firestore rules deny write
        }
    }

    fun logout() {
        auth.signOut()
    }
}
