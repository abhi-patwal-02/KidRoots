package com.example.kidroots.data

import com.example.kidroots.domain.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val currentUser get() = auth.currentUser

    suspend fun signup(email: String, password: String, displayName: String, role: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("User creation failed")
            
            val user = User(
                uid = firebaseUser.uid,
                displayName = displayName,
                email = email,
                role = role,
                createdAt = null
            )
            
            // Save to Firestore
            db.collection("users").document(firebaseUser.uid).set(user).await()
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception("Login failed")
            
            // Fetch User profile from Firestore to get role
            val document = db.collection("users").document(firebaseUser.uid).get().await()
            if (document.exists()) {
                val user = document.toObject(User::class.java) ?: throw Exception("User data missing")
                Result.success(user)
            } else {
                throw Exception("User profile not found in database")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun fetchUserProfile(uid: String): Result<User> {
         return try {
             val document = db.collection("users").document(uid).get().await()
             if (document.exists()) {
                 val user = document.toObject(User::class.java) ?: throw Exception("Parsable error")
                 Result.success(user)
             } else {
                 Result.failure(Exception("Not found"))
             }
         } catch(e: Exception) {
             Result.failure(e)
         }
    }

    fun logout() {
        auth.signOut()
    }
}
