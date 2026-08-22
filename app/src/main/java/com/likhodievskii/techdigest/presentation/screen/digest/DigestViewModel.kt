@file:OptIn(ExperimentalCoroutinesApi::class)

package com.likhodievskii.techdigest.presentation.screen.digest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.domain.usecase.digest.AddSubscriptionUseCase
import com.likhodievskii.techdigest.domain.usecase.digest.ClearAllArticleUseCase
import com.likhodievskii.techdigest.domain.usecase.digest.GetAllArticlesByTopicsUseCase
import com.likhodievskii.techdigest.domain.usecase.digest.GetAllSubscriptionsUseCase
import com.likhodievskii.techdigest.domain.usecase.digest.RemoveSubscriptionUseCase
import com.likhodievskii.techdigest.domain.usecase.digest.UpdateArticlesForAllSubscriptionsUseCase
import com.likhodievskii.techdigest.domain.usecase.favorite.AddFavoriteArticleUseCase
import com.likhodievskii.techdigest.domain.usecase.favorite.GetAllFavoriteArticlesUseCase
import com.likhodievskii.techdigest.domain.usecase.favorite.RemoveFavoriteArticleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DigestViewModel @Inject constructor(
    private val addSubscriptionUseCase: AddSubscriptionUseCase,
    private val removeSubscriptionUseCase: RemoveSubscriptionUseCase,
    private val getAllSubscriptionsUseCase: GetAllSubscriptionsUseCase,
    private val clearAllArticleUseCase: ClearAllArticleUseCase,
    private val updateArticlesForAllSubscriptionsUseCase: UpdateArticlesForAllSubscriptionsUseCase,
    private val getAllArticleUseCase: GetAllArticlesByTopicsUseCase,

    private val addFavoriteArticleUseCase: AddFavoriteArticleUseCase,
    private val removeFavoriteArticleUseCase: RemoveFavoriteArticleUseCase,
    private val getAllFavoriteArticlesUseCase: GetAllFavoriteArticlesUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(DigestState())
    val state = _state.asStateFlow()

    init {
        observeSubscriptions()
        observeArticles()
        observeFavoriteArticles()
    }

    fun processCommand(command: DigestCommand) {
        when (command) {
            DigestCommand.ClearArticles -> {
                val topics = state.value.selectedSubscriptions
                viewModelScope.launch {
                    clearAllArticleUseCase(topics)
                }
            }

            DigestCommand.ClickSubscribe -> {
                viewModelScope.launch {
                    val topic = state.value.query.trim()
                    if (topic.isNotBlank()) {
                        addSubscriptionUseCase(topic)
                    }
                    _state.update { previousState ->
                        previousState.copy(query = "")
                    }
                }
            }

            is DigestCommand.InputTopic -> {
                _state.update { previousState ->
                    previousState.copy(query = command.query)
                }
            }

            DigestCommand.RefreshData -> {
                viewModelScope.launch {
                    _state.update { it.copy(isRefreshing = true) }
                    try {
                        updateArticlesForAllSubscriptionsUseCase()
                    } finally {
                        _state.update { it.copy(isRefreshing = false) }
                    }
                }
            }

            is DigestCommand.RemoveSubscription -> {
                viewModelScope.launch {
                    removeSubscriptionUseCase(command.topic)
                }
            }

            is DigestCommand.ToggleTopicSelection -> {
                _state.update { previousState ->
                    val subscriptions = previousState.subscriptions.toMutableMap()
                    val isSelected = subscriptions[command.topic] ?: false
                    subscriptions[command.topic] = !isSelected
                    previousState.copy(subscriptions = subscriptions)
                }
            }

            is DigestCommand.ToggleFavoriteArticle -> {
                viewModelScope.launch {
                    if (command.article.url in state.value.favoriteArticleUrls) {
                        removeFavoriteArticleUseCase(command.article)
                    } else {
                        addFavoriteArticleUseCase(command.article)
                    }
                }
            }

            DigestCommand.ToggleShowAllChips -> {
                _state.update { previousState ->
                    previousState.copy(showAllChips = !previousState.showAllChips)
                }
            }
        }
    }

    private fun observeArticles() {
        state.map { it.selectedSubscriptions }
            .distinctUntilChanged()
            .flatMapLatest {
                getAllArticleUseCase(it)
            }.onEach { articles ->
                _state.update { previousState ->
                    previousState.copy(articles = articles)
                }
            }.launchIn(viewModelScope)
    }

    private fun observeSubscriptions() {
        getAllSubscriptionsUseCase().onEach { subscriptions ->
            _state.update { previousState ->
                val updatedTopic = subscriptions.associateWith { topic ->
                    previousState.subscriptions[topic] ?: true
                }
                previousState.copy(subscriptions = updatedTopic)
            }
        }.launchIn(viewModelScope)
    }

    private fun observeFavoriteArticles() {
        getAllFavoriteArticlesUseCase().onEach { favorites ->
            _state.update { previousState ->
                previousState.copy(favoriteArticleUrls = favorites.map { it.url }.toSet())
            }
        }.launchIn(viewModelScope)
    }
}

sealed interface DigestCommand {
    data object ClickSubscribe : DigestCommand
    data object RefreshData : DigestCommand
    data object ToggleShowAllChips : DigestCommand
    data class InputTopic(val query: String) : DigestCommand
    data object ClearArticles : DigestCommand
    data class ToggleTopicSelection(val topic: String) : DigestCommand
    data class RemoveSubscription(val topic: String) : DigestCommand
    data class ToggleFavoriteArticle(val article: Article) : DigestCommand

}


data class DigestState(
    val query: String = "",
    val subscriptions: Map<String, Boolean> = emptyMap(),
    val showAllChips: Boolean = false,
    val articles: List<Article> = emptyList(),
    val isRefreshing: Boolean = false,
    val favoriteArticleUrls: Set<String> = emptySet()
) {
    val selectedSubscriptions
        get() = subscriptions
            .filter { it.value }
            .map { it.key }

    val subscribeButtonEnabled
        get() = query.isNotBlank()
}