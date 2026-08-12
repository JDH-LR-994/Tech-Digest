package com.likhodievskii.techdigest.domain.usecase.digest

import com.likhodievskii.techdigest.domain.repository.DigestRepository
import javax.inject.Inject

class GetAllArticlesByTopicsUseCase @Inject constructor(
    private val repository: DigestRepository
) {
    operator fun invoke(topics: List<String>) =
        repository.getArticlesByTopics(topics)

}