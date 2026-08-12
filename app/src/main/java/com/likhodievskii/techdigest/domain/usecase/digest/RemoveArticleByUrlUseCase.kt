package com.likhodievskii.techdigest.domain.usecase.digest

import com.likhodievskii.techdigest.domain.repository.DigestRepository
import javax.inject.Inject

class RemoveArticleByUrlUseCase @Inject constructor(
    private val repository: DigestRepository
) {
    suspend operator fun invoke(url: String) {
        repository.removeArticleByUrl(url)
    }
}