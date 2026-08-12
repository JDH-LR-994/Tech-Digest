package com.likhodievskii.techdigest.data.repository

import android.util.Log
import com.likhodievskii.techdigest.data.local.dao.ArticlesDao
import com.likhodievskii.techdigest.data.local.dao.SubscriptionsDao
import com.likhodievskii.techdigest.data.local.dbmodel.ArticlesDbModel
import com.likhodievskii.techdigest.data.local.dbmodel.SubscriptionsDbModel
import com.likhodievskii.techdigest.data.mapper.toDbModels
import com.likhodievskii.techdigest.data.mapper.toEntities
import com.likhodievskii.techdigest.data.remote.DevToApiService
import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.domain.repository.DigestRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

class DigestRepositoryImpl @Inject constructor(
    private val articlesDao: ArticlesDao,
    private val subscriptionsDao: SubscriptionsDao,
    private val devToApiService: DevToApiService
) : DigestRepository {

    private val semaphore = Semaphore(permits = 5)

    override fun getAllSubscriptions(): Flow<List<String>> =
        subscriptionsDao.getAllSubscriptions()


    override suspend fun addSubscription(topic: String) {
        subscriptionsDao.addSubscriptions(SubscriptionsDbModel(topic))
    }

    override suspend fun removeSubscription(topic: String) {
        subscriptionsDao.removeSubscription(SubscriptionsDbModel(topic))
    }

    override suspend fun removeArticleByUrl(url: String) {
        articlesDao.removeArticleByUrl(url)
    }

    override fun getArticlesByTopics(topics: List<String>): Flow<List<Article>> =
        articlesDao.getArticlesByTopics(topics).map {
            it.toEntities()
        }

    override suspend fun updateArticlesForTopic(topic: String): Boolean {
        val articles = loadArticleForTopic(topic)
        val ids = articlesDao.addArticles(articles)
        return ids.any { it != -1L }
    }


    override suspend fun updateArticlesForAllSubscriptions(): List<String> {
        val subscriptions = subscriptionsDao.getAllSubscriptions().first()
        return coroutineScope {
            subscriptions.map { topic ->
                async {
                    semaphore.withPermit {
                        if (updateArticlesForTopic(topic)) topic else null
                    }
                }
            }
        }.awaitAll().filterNotNull()
    }

    override suspend fun clearAllArticlesByTopics(topics: List<String>) {
        articlesDao.clearAllArticlesByTopics(topics)
    }

    private suspend fun loadArticleForTopic(topic: String): List<ArticlesDbModel> {
        return try {
            Log.d("DigestRepositoryImpl", "Load Articles By Query Started")
            devToApiService.loadArticlesByQuery(topic).toDbModels(topic).also {
                Log.d("DigestRepositoryImpl", "Load Articles By Query Finished Successful")
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            Log.e("DigestRepositoryImpl", "loadArticleForTopic : ${e.stackTraceToString()}")
            listOf()
        }
    }
}