@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package com.likhodievskii.techdigest.presentation.screen.digest

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.likhodievskii.techdigest.presentation.component.ArticleCard
import com.likhodievskii.techdigest.presentation.component.Title


@Composable
fun DigestScreen(
    modifier: Modifier = Modifier,
    viewModel: DigestViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val pullToRefreshState = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        state = pullToRefreshState,
        onRefresh = {
            viewModel.processCommand(DigestCommand.RefreshData)
        },
        modifier = modifier.fillMaxSize(),
        indicator = {
            PullToRefreshDefaults.LoadingIndicator(
                state = pullToRefreshState,
                isRefreshing = state.isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.surface,
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = "Tech Digest")
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                viewModel.processCommand(DigestCommand.ClearArticles)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear all articles"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                contentPadding = innerPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    DigestSearchBar(
                        query = state.query,
                        onQueryChange = {
                            viewModel.processCommand(DigestCommand.InputTopic(it))
                        },
                        isSubscribeButtonEnabled = state.subscribeButtonEnabled,
                        onSearch = {
                            viewModel.processCommand(DigestCommand.ClickSubscribe)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (state.subscriptions.isNotEmpty()) {
                    item {
                        Title(text = "Subscriptions (${state.subscriptions.size})")
                    }

                    item {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            AssistChip(
                                label = {
                                    Text(text = if (state.showAllChips) "Hide" else "Show all")
                                },
                                onClick = {
                                    viewModel.processCommand(DigestCommand.ToggleShowAllChips)
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (state.showAllChips) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            )

                            val visibleSubscriptions = if (state.showAllChips) {
                                state.subscriptions.keys
                            } else {
                                emptyList()
                            }

                            visibleSubscriptions.forEach { topic ->
                                FilterChip(
                                    selected = state.subscriptions[topic] == true,
                                    label = { Text(text = topic) },
                                    onClick = {
                                        viewModel.processCommand(
                                            DigestCommand.ToggleTopicSelection(
                                                topic
                                            )
                                        )
                                    },
                                    trailingIcon = {
                                        IconButton(
                                            onClick = {
                                                viewModel.processCommand(
                                                    DigestCommand.RemoveSubscription(
                                                        topic
                                                    )
                                                )
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Delete subscription to $topic",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(12.dp),
                                text = "You don't have subscriptions",
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (state.articles.isNotEmpty()) {
                    item {
                        HorizontalDivider()
                    }

                    item {
                        Title(text = "Articles (${state.articles.size})")
                    }

                    items(state.articles) { article ->
                        ArticleCard(
                            article = article,
                            isFavorite = article.url in state.favoriteArticleUrls,
                            onFavoriteClick = {
                                viewModel.processCommand(DigestCommand.ToggleFavoriteArticle(article = it))
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun DigestSearchBar(
    modifier: Modifier = Modifier,
    query: String,
    isSubscribeButtonEnabled: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
) {
    OutlinedTextField(
        modifier = modifier
            .fillMaxWidth(),
        shape = CircleShape,
        trailingIcon = {
            FilledIconButton(
                modifier = Modifier.padding(8.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                enabled = isSubscribeButtonEnabled,
                onClick = onSearch
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = ""
                )
            }
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null
            )
        },
        placeholder = { Text("What interests you?") },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surface,
        ),
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
    )
}
