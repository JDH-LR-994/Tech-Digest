package com.likhodievskii.techdigest.domain.repository

import com.likhodievskii.techdigest.domain.entity.Article
import kotlinx.coroutines.flow.Flow

interface DigestRepository {

    fun getAllSubscriptions() : Flow<List<String>>

    suspend fun addSubscription(topic: String)

    suspend fun removeSubscription(topic: String)

    suspend fun removeArticleByUrl(url: String)

    fun getArticlesByTopics(topics: List<String>) : Flow<List<Article>>

    suspend fun updateArticlesForTopic(topic: String) : Boolean

    suspend fun updateArticlesForAllSubscriptions() : List<String>

    suspend fun clearAllArticlesByTopics(topics: List<String>)
}