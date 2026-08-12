package com.likhodievskii.techdigest.domain.usecase.digest

import com.likhodievskii.techdigest.domain.repository.DigestRepository
import javax.inject.Inject

class UpdateArticlesForAllSubscriptionsUseCase @Inject constructor(
    private val repository: DigestRepository
) {
    suspend operator fun invoke() {
        repository.updateArticlesForAllSubscriptions()
    }
}