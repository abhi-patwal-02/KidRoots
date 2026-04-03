package com.example.kidroots.data

import com.example.kidroots.domain.CommunityPost
import com.example.kidroots.domain.GrowthRecord
import com.example.kidroots.domain.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ParentRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun getGrowthHistory(): Flow<List<GrowthRecord>> = callbackFlow {
        val uid = auth.currentUser?.uid ?: return@callbackFlow
        val listener = db.collection("users").document(uid).collection("growthHistory")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val records = snapshot.documents.mapNotNull { doc ->
                    val record = doc.toObject(GrowthRecord::class.java)
                    record?.copy(id = doc.id)
                }
                trySend(records)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveGrowthRecord(record: GrowthRecord) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("growthHistory")
            .add(record).await()
    }

    fun getCommunityPosts(): Flow<List<CommunityPost>> = callbackFlow {
        val listener = db.collection("community")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val posts = snapshot.documents.mapNotNull { doc ->
                    val post = doc.toObject(CommunityPost::class.java)
                    post?.copy(id = doc.id)
                }
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPost(content: String, displayName: String) {
        val uid = auth.currentUser?.uid ?: return
        val post = CommunityPost(
            uid = uid,
            displayName = displayName,
            content = content,
            likes = emptyList(),
            likesCount = 0,
            timestamp = null
        )
        db.collection("community").add(post).await()
    }

    suspend fun toggleLike(post: CommunityPost) {
        val uid = auth.currentUser?.uid ?: return
        val ref = db.collection("community").document(post.id)
        
        val isLiked = post.likes.contains(uid)
        val newLikes = if (isLiked) post.likes - uid else post.likes + uid
        val newCount = if (isLiked) Math.max(0, post.likesCount - 1) else post.likesCount + 1

        ref.update(
            mapOf(
                "likes" to newLikes,
                "likesCount" to newCount
            )
        ).await()
    }

    suspend fun getCurrentUserProfile(): User? {
        val uid = auth.currentUser?.uid ?: return null
        return try {
            val doc = db.collection("users").document(uid).get().await()
            doc.toObject(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun logout() {
        auth.signOut()
    }
}
