package com.example.comma.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comma.data.Article
import com.example.comma.data.FirebaseRepository
import com.example.comma.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val repository = FirebaseRepository()

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles

    fun loadProfile() {
        val uid = repository.currentUser()?.uid ?: return
        viewModelScope.launch {
            try {
                _user.value = repository.getUserProfile(uid)
                _articles.value = repository.getUserArticles(uid)
            } catch (e: Exception) {
                // handle error
            }
        }
    }

    fun logout() = repository.logout()

    fun currentUserId() = repository.currentUser()?.uid
}