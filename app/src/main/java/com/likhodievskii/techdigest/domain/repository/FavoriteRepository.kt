package com.likhodievskii.techdigest.domain.repository

import com.likhodievskii.techdigest.domain.entity.Article
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    suspend fun clearAllFavorite()
    suspend fun addFavoriteArticle(article: Article)
    suspend fun removeFavoriteArticle(article: Article)
    fun getAllFavoriteArticles() : Flow<List<Article>>
}