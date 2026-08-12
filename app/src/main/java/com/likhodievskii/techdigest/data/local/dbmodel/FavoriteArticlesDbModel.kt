package com.likhodievskii.techdigest.data.local.dbmodel

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "favorite")
data class FavoriteArticlesDbModel(
    val title: String,
    val description: String,
    @PrimaryKey
    val url: String,
    val publishedAt: Long,
    val imageUrl : String?
)