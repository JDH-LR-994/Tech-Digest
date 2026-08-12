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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
    private val addFavoriteArticleUseCase: AddFavoriteArticleUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(DigestState())
    val state = _state

    init {
        observeSubscriptions()
        observeArticles()
    }

    fun processCommand(command: DigestCommand) {
        when (command) {
            is DigestCommand.AddFavoriteArticle -> {
                viewModelScope.launch {
                    addFavoriteArticleUseCase(command.article)
                }
            }

            DigestCommand.ClearArticles -> {
                val topics = state.value.selectedSubscriptions
                viewModelScope.launch {
                    clearAllArticleUseCase(topics)
                }
            }

            DigestCommand.ClickSubscribe -> {
                viewModelScope.launch {
                    _state.update { previousState ->
                        val topic = state.value.query.trim()
                        if (topic.isNotBlank()) {
                            addSubscriptionUseCase(topic)
                        }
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
                    updateArticlesForAllSubscriptionsUseCase()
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

}

sealed interface DigestCommand {
    data object ClickSubscribe : DigestCommand
    data object RefreshData : DigestCommand
    data class InputTopic(val query: String) : DigestCommand
    data object ClearArticles : DigestCommand
    data class ToggleTopicSelection(val topic: String) : DigestCommand
    data class RemoveSubscription(val topic: String) : DigestCommand
    data class AddFavoriteArticle(val article: Article) : DigestCommand

}


data class DigestState(
    val query: String = "",
    val subscriptions: Map<String, Boolean> = mapOf(),
    val articles: List<Article> = listOf()
) {
    val selectedSubscriptions
        get() = subscriptions
            .filter { it.value }
            .map { it.key }
}