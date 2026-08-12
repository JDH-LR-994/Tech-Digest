package com.likhodievskii.techdigest.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy.Companion.IGNORE
import androidx.room3.Query
import com.likhodievskii.techdigest.data.local.dbmodel.FavoriteArticlesDbModel
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteArticlesDao {
    @Query("SELECT * FROM favorite")
    fun getAllFavoriteArticles(): Flow<List<FavoriteArticlesDbModel>>

    @Insert(onConflict = IGNORE)
    suspend fun addFavoriteArticle(favoriteArticlesDbModel: FavoriteArticlesDbModel)

    @Delete
    suspend fun removeFavoriteArticles(favoriteArticlesDbModel: FavoriteArticlesDbModel)

    @Query("DELETE FROM favorite")
    suspend fun clearAllFavoriteArticles()
}