package com.realtalk.app

import android.content.Intent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.realtalk.design.components.RTArticleReader
import com.realtalk.design.components.RTArticleReaderVariant
import com.realtalk.design.components.RTButton
import com.realtalk.design.components.RTEmptyState
import com.realtalk.design.components.RTSkeleton
import com.realtalk.design.components.RTSkeletonKind
import com.realtalk.design.components.RTStoryCard
import com.realtalk.design.tokens.RTType

internal val TabBarClearance = 104.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(news: NewsViewModel, scroll: LazyListState, onOpen: (Article) -> Unit) {
    PullToRefreshBox(isRefreshing = news.refreshing, onRefresh = news::refresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = scroll,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = TabBarClearance)
        ) {
            item { ScreenTitle("News") }
            when (val state = news.state) {
                NewsState.Loading -> item {
                    RTSkeleton(kind = RTSkeletonKind.Post, count = 3, modifier = Modifier.padding(20.dp))
                }
                NewsState.Failed -> item {
                    RTEmptyState(
                        icon = "info",
                        title = "News didn’t load",
                        note = "Check your connection and try again.",
                        action = { RTButton(text = "Try again", onClick = news::retry) }
                    )
                }
                is NewsState.Loaded -> if (state.articles.isEmpty()) {
                    item { RTEmptyState(icon = "today", title = "No stories yet") }
                } else {
                    items(state.articles, key = { it.id }) { article ->
                        RTStoryCard(
                            author = article.author,
                            staff = true,
                            meta = "${article.time} · ${article.readTime}",
                            headline = article.headline,
                            dek = article.dek,
                            imageUrl = article.cover?.url,
                            kicker = article.topicLabel,
                            onSave = null,
                            onListen = null,
                            onClick = { onOpen(article) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleScreen(article: Article, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val links = LocalUriHandler.current
    RTArticleReader(
        variant = RTArticleReaderVariant.Phone,
        headline = article.headline,
        dek = article.dek,
        author = article.author,
        meta = "${article.date} · ${article.readTime}",
        imageUrl = article.cover?.url,
        imageAlt = article.cover?.alt.orEmpty(),
        sections = article.sections,
        sourcesLabel = if (article.outlet.isEmpty()) "" else "Source: ${article.outlet}",
        onBack = onBack,
        onSave = null,
        onShare = {
            val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, article.page)
            context.startActivity(Intent.createChooser(send, null))
        },
        onSources = { if (article.sourcesHref.startsWith("https://")) links.openUri(article.sourcesHref) },
        onDownload = null,
        modifier = modifier
    )
}

@Composable
fun WebOnlyScreen(tab: AppTab) {
    val links = LocalUriHandler.current
    Column(Modifier.fillMaxSize()) {
        ScreenTitle(tab.title)
        RTEmptyState(
            icon = tab.icon,
            title = "Not in the app yet",
            note = "Use it on the RealTalk website for now.",
            action = { RTButton(text = "Open the website", onClick = { links.openUri(Site.page(tab.webPath)) }) }
        )
    }
}

@Composable
internal fun ScreenTitle(title: String) {
    Text(
        title,
        style = RTType.display,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp).semantics { heading() }
    )
}
