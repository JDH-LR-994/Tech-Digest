package com.likhodievskii.techdigest.domain.usecase.favorite

import com.likhodievskii.techdigest.domain.repository.FavoriteRepository
import javax.inject.Inject

class GetAllFavoriteArticlesUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    operator fun invoke() =
        repository.getAllFavoriteArticles()
}