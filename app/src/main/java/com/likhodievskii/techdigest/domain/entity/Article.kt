package com.likhodievskii.techdigest.domain.entity

data class Article(
    val title: String,
    val description: String,
    val url: String,
    val publishedAt: Long,
    val imageUrl: String?
)
