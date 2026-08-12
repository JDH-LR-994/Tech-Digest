package com.likhodievskii.techdigest.domain.usecase.favorite

import com.likhodievskii.techdigest.domain.repository.FavoriteRepository
import javax.inject.Inject

class ClearAllFavoriteUseCase @Inject constructor(
    private val repository: FavoriteRepository
) {
    suspend operator fun invoke() {
        repository.clearAllFavorite()
    }
}