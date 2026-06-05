package com.example.comma.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comma.data.Article
import com.example.comma.data.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    private val repository = FirebaseRepository()

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _articles.value = repository.getArticles()
            } catch (e: Exception) {
                _articles.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val all = repository.getArticles()
                _articles.value = if (query.isBlank()) all
                else all.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.body.contains(query, ignoreCase = true) ||
                            it.category.contains(query, ignoreCase = true)
                }
            } catch (e: Exception) {
                _articles.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}