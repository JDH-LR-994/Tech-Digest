package com.likhodievskii.techdigest.presentation.screen.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.domain.usecase.favorite.ClearAllFavoriteUseCase
import com.likhodievskii.techdigest.domain.usecase.favorite.GetAllFavoriteArticlesUseCase
import com.likhodievskii.techdigest.domain.usecase.favorite.RemoveFavoriteArticleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val removeFavoriteArticleUseCase: RemoveFavoriteArticleUseCase,
    private val getAllFavoriteArticlesUseCase: GetAllFavoriteArticlesUseCase,
    private val clearAllFavoriteUseCase: ClearAllFavoriteUseCase
) : ViewModel() {

    init {
        observeFavorite()
    }

    fun processCommand(command: FavoriteCommand) {
        when (command) {
            FavoriteCommand.ClearAllFavorite -> {
                viewModelScope.launch {
                    clearAllFavoriteUseCase()
                }
            }

            is FavoriteCommand.RemoveFavoriteArticle -> {
                viewModelScope.launch {
                    removeFavoriteArticleUseCase(command.article)
                }
            }
        }
    }

    private val _state = MutableStateFlow(FavoriteState())
    val state = _state.asStateFlow()

    private fun observeFavorite() {
        getAllFavoriteArticlesUseCase()
            .onEach { articles ->
                _state.update { previousState ->
                    previousState.copy(articles = articles)
                }
            }.launchIn(viewModelScope)
    }
}

sealed interface FavoriteCommand {
    data class RemoveFavoriteArticle(val article: Article) : FavoriteCommand
    data object ClearAllFavorite : FavoriteCommand
}

data class FavoriteState(
    val articles: List<Article> = emptyList()
)