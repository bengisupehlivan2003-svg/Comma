package com.example.comma.bookmarks

data class BookmarkEntity(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "",
    val authorName: String = "",
    val publishedAt: Long = 0L,
    val readTimeMinutes: Int = 0
)