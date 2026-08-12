package com.likhodievskii.techdigest.data.repository

import com.likhodievskii.techdigest.data.local.dao.FavoriteArticlesDao
import com.likhodievskii.techdigest.data.mapper.toEntities
import com.likhodievskii.techdigest.data.mapper.toFavoriteArticlesDbModel
import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteArticlesDao: FavoriteArticlesDao
) : FavoriteRepository {

    override suspend fun clearAllFavorite() {
        favoriteArticlesDao.clearAllFavoriteArticles()
    }

    override suspend fun addFavoriteArticle(article: Article) {
        val favoriteArticlesDbModel = article.toFavoriteArticlesDbModel()
        favoriteArticlesDao.addFavoriteArticle(favoriteArticlesDbModel)
    }

    override suspend fun removeFavoriteArticle(article: Article) {
        val favoriteArticlesDbModel = article.toFavoriteArticlesDbModel()
        favoriteArticlesDao.removeFavoriteArticles(favoriteArticlesDbModel)
    }

    override fun getAllFavoriteArticles(): Flow<List<Article>> =
        favoriteArticlesDao.getAllFavoriteArticles().map {
            it.toEntities()
        }
}