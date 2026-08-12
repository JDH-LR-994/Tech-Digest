package com.likhodievskii.techdigest.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy.Companion.IGNORE
import androidx.room3.Query
import com.likhodievskii.techdigest.data.local.dbmodel.ArticlesDbModel
import com.likhodievskii.techdigest.domain.entity.Article
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticlesDao {

    @Query("DELETE FROM articles WHERE url = :url")
    suspend fun removeArticleByUrl(url: String)

    @Query("SELECT * FROM articles WHERE topic IN (:topics)")
    fun getArticlesByTopics(topics: List<String>) : Flow<List<ArticlesDbModel>>

    @Insert(onConflict = IGNORE)
    suspend fun addArticles(articles: List<ArticlesDbModel>) : List<Long>

    @Query("DELETE FROM articles WHERE topic IN (:topics)")
    suspend fun clearAllArticlesByTopics(topics: List<String>)
}