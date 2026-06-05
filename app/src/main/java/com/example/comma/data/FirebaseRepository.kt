package com.example.comma.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // AUTH
    suspend fun login(email: String, password: String) =
        auth.signInWithEmailAndPassword(email, password).await()

    suspend fun register(email: String, password: String, name: String) {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: return
        val user = User(id = uid, name = name, email = email, joinedAt = System.currentTimeMillis())
        db.collection("users").document(uid).set(user).await()
    }

    fun logout() = auth.signOut()

    fun currentUser() = auth.currentUser

    // ARTICLES
    suspend fun publishArticle(title: String, body: String, category: String) {
        val user = auth.currentUser ?: return
        val wordCount = body.split(" ").size
        val readTime = maxOf(1, wordCount / 200)
        val article = Article(
            id = db.collection("articles").document().id,
            title = title,
            body = body,
            category = category,
            authorId = user.uid,
            authorName = user.displayName ?: "Anonymous",
            publishedAt = System.currentTimeMillis(),
            readTimeMinutes = readTime
        )
        db.collection("articles").document(article.id).set(article).await()
    }

    suspend fun getArticles(): List<Article> {
        val snapshot = db.collection("articles")
            .orderBy("publishedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .get().await()
        return snapshot.toObjects(Article::class.java)
    }

    suspend fun getUserArticles(userId: String): List<Article> {
        val snapshot = db.collection("articles")
            .whereEqualTo("authorId", userId)
            .get().await()
        return snapshot.toObjects(Article::class.java)
    }

    suspend fun getUserProfile(userId: String): User? {
        val doc = db.collection("users").document(userId).get().await()
        return doc.toObject(User::class.java)
    }
}