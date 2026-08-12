package com.likhodievskii.techdigest.domain.usecase.digest

import com.likhodievskii.techdigest.domain.repository.DigestRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch
import javax.inject.Inject

class AddSubscriptionUseCase @Inject constructor(
    private val repository: DigestRepository
) {
    suspend operator fun invoke(topic: String) {
        repository.addSubscription(topic)
        CoroutineScope(currentCoroutineContext()).launch {
            repository.updateArticlesForTopic(topic)
        }
    }
}