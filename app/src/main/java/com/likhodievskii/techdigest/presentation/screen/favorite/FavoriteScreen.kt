package com.likhodievskii.techdigest.presentation.screen.favorite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.likhodievskii.techdigest.presentation.component.ArticleCard
import com.likhodievskii.techdigest.presentation.component.EmptyStateMessage
import com.likhodievskii.techdigest.presentation.component.TechDigestTopAppBar
import com.likhodievskii.techdigest.presentation.component.Title


@Composable
fun FavoriteScreen(
    modifier: Modifier = Modifier,
    viewModel: FavoriteViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        topBar = {
            TechDigestTopAppBar(
                text = "Tech Digest Favorite",
                onClearButtonClick = {
                    viewModel.processCommand(FavoriteCommand.ClearAllFavorite)
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 96.dp
            )
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (state.articles.isNotEmpty()) {
                item {
                    Title(
                        text = "Favorite Articles (${state.articles.size})"
                    )
                }

                item {
                    HorizontalDivider()
                }
                items(state.articles, key = { it.url }) { article ->
                    ArticleCard(
                        article = article,
                        onFavoriteClick = {
                            viewModel.processCommand(FavoriteCommand.RemoveFavoriteArticle(article))
                        },
                        isFavorite = true,
                    )

                }
            } else {
                item {
                    EmptyStateMessage(
                        message = "You don't have favorite articles"
                    )
                }
            }
        }
    }
}