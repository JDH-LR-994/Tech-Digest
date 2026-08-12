package com.likhodievskii.techdigest.data.mapper

import com.likhodievskii.techdigest.data.local.dbmodel.FavoriteArticlesDbModel
import com.likhodievskii.techdigest.domain.entity.Article

fun Article.toFavoriteArticlesDbModel() : FavoriteArticlesDbModel {
    return FavoriteArticlesDbModel(
        title = title,
        description = description,
        url = url,
        publishedAt = publishedAt,
        imageUrl = imageUrl
    )
}


fun List<FavoriteArticlesDbModel>.toEntities() : List<Article> {
    return map { articlesDbModel ->
        articlesDbModel.toEntity()
    }
}

fun FavoriteArticlesDbModel.toEntity() : Article {
    return Article(
        title = title,
        description = description,
        url = url,
        publishedAt = publishedAt,
        imageUrl = imageUrl
    )
}