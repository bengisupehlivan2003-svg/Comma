package com.example.comma.data

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val joinedAt: Long = 0L,
    val articleCount: Int = 0
)