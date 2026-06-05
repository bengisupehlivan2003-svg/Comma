package com.example.comma.data

data class Article(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val publishedAt: Long = 0L,
    val readTimeMinutes: Int = 0
)