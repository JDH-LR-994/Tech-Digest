package com.likhodievskii.techdigest.data.mapper

import com.likhodievskii.techdigest.data.local.dbmodel.ArticlesDbModel
import com.likhodievskii.techdigest.data.remote.DevToArticlesResponseDto
import com.likhodievskii.techdigest.domain.entity.Article
import java.text.SimpleDateFormat
import java.util.Locale

fun List<DevToArticlesResponseDto>.toDbModels(topic: String): List<ArticlesDbModel> {
    return map {
        it.toDbModel(topic)
    }
}

fun DevToArticlesResponseDto.toDbModel(topic: String): ArticlesDbModel {
    return ArticlesDbModel(
        title = title,
        topic = topic,
        description = description,
        url = url,
        publishedAt = publishedTimestamp.toTimestamp(),
        imageUrl = socialImage
    )
}

private fun String.toTimestamp(): Long {
    val dateFormatter = SimpleDateFormat("yyyy-MM-dd'T'hh:mm:ss'Z'", Locale.getDefault())
    return dateFormatter.parse(this)?.time ?: System.currentTimeMillis()
}

fun List<ArticlesDbModel>.toEntities(): List<Article> {
    return map {
        it.toEntity()
    }
}

fun ArticlesDbModel.toEntity(): Article {
    return Article(
        title = title,
        description = description,
        url = url,
        publishedAt = publishedAt,
        imageUrl = imageUrl
    )
}