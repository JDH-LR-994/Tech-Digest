package com.likhodievskii.techdigest.domain.usecase.favorite

import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.domain.repository.FavoriteRepository
import javax.inject.Inject

class RemoveFavoriteArticleUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(article: Article) {
        repository.removeFavoriteArticle(article)
    }
}