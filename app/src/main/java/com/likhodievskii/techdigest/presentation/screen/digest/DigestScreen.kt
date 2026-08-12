@file:OptIn(ExperimentalMaterial3Api::class)

package com.likhodievskii.techdigest.presentation.screen.digest

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReadMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.likhodievskii.techdigest.domain.entity.Article
import com.likhodievskii.techdigest.presentation.util.toReadableDate

@Composable
fun DigestScreen(
    modifier: Modifier = Modifier,
    viewModel: DigestViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopDigestBar(
                query = state.query,
                onQueryChange = {
                    viewModel.processCommand(DigestCommand.InputTopic(it))
                },
                onSearch = {
                    viewModel.processCommand(DigestCommand.ClickSubscribe)
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding
        ) {
            items(state.articles) { article ->
                ArticleCard(
                    modifier = Modifier.padding(8.dp),
                    article = article,
                    onFavoriteClick = {
                        viewModel.processCommand(DigestCommand.AddFavoriteArticle(article = it))
                    }
                )
            }
        }
    }
}

@Composable
fun ArticleCard(
    modifier: Modifier = Modifier,
    onFavoriteClick: (Article) -> Unit,
    article: Article
) {
    val context = LocalContext.current
    Card(
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW, article.url.toUri())
            context.startActivity(intent)
        },
        modifier = modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        article.imageUrl?.let { imageUrl ->
            AsyncImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn( max = 200.dp),
                contentScale = ContentScale.FillWidth,
                model = imageUrl,
                contentDescription = null,

                )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Text(
            modifier = Modifier.padding(horizontal = 8.dp),
            text = article.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            modifier = Modifier.padding(horizontal = 8.dp),
            text = article.publishedAt.toReadableDate()
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            modifier = Modifier.padding(horizontal = 8.dp),
            text = article.description,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .weight(1f),
                onClick = {
                    onFavoriteClick(article)
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Add to favorite"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Add favorite")
            }
            Button(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .weight(1f),
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "${article.title}\n${article.description}\n\n${article.url}"
                        )
                    }
                    val shareIntent = Intent.createChooser(intent, "Поделиться ссылкой")
                    context.startActivity(shareIntent)
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = "Share article"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Share")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun TopDigestBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    TopAppBar(
        modifier = modifier,
        title = {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 24.dp),
                shape = CircleShape,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                },
                placeholder = { Text("What interests you?") },
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardActions = KeyboardActions(
                    onSearch = { onSearch() }
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Transparent
        ),
        scrollBehavior = scrollBehavior
    )
}



