package com.likhodievskii.techdigest.domain.usecase.digest

import com.likhodievskii.techdigest.domain.repository.DigestRepository
import javax.inject.Inject

class GetAllSubscriptionsUseCase @Inject constructor(
    private val repository: DigestRepository
) {
    operator fun invoke() =
        repository.getAllSubscriptions()
}