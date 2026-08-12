package com.likhodievskii.techdigest.domain.usecase.digest

import com.likhodievskii.techdigest.domain.repository.DigestRepository
import javax.inject.Inject

class ClearAllArticleUseCase @Inject constructor(
    private val repository: DigestRepository
){
    suspend operator fun  invoke(topics: List<String>) {
        repository.clearAllArticlesByTopics(topics)
    }
}