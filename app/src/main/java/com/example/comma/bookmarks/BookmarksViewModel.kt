package com.example.comma.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class BookmarksViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntity>> = _bookmarks

    init {
        loadBookmarks()
    }

    fun loadBookmarks() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val snapshot = db.collection("users").document(uid)
                    .collection("bookmarks").get().await()
                _bookmarks.value = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(BookmarkEntity::class.java)
                }
            } catch (e: Exception) {
                _bookmarks.value = emptyList()
            }
        }
    }

    fun addBookmark(article: com.example.comma.data.Article) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val bookmark = BookmarkEntity(
                    id = article.id,
                    title = article.title,
                    body = article.body,
                    category = article.category,
                    authorName = article.authorName,
                    publishedAt = article.publishedAt,
                    readTimeMinutes = article.readTimeMinutes
                )
                db.collection("users").document(uid)
                    .collection("bookmarks").document(article.id).set(bookmark).await()
                loadBookmarks()
            } catch (e: Exception) {}
        }
    }

    fun removeBookmark(bookmark: BookmarkEntity) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(uid)
                    .collection("bookmarks").document(bookmark.id).delete().await()
                loadBookmarks()
            } catch (e: Exception) {}
        }
    }
}