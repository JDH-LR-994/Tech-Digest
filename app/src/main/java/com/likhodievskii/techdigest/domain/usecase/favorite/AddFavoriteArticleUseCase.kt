package com.likhodievskii.techdigest.domain.usecase.favorite

import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.domain.repository.FavoriteRepository
import javax.inject.Inject

class AddFavoriteArticleUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke(article: Article) {
        repository.addFavoriteArticle(article)
    }
}