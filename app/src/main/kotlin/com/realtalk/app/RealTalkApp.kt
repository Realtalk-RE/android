package com.realtalk.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.realtalk.design.components.RTTabBar
import com.realtalk.design.components.RTTabBarSize
import androidx.compose.foundation.lazy.rememberLazyListState

@Composable
fun RealTalkApp(news: NewsViewModel = viewModel()) {
    var tab by rememberSaveable { mutableStateOf(AppTab.Today) }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val newsScroll = rememberLazyListState()
    val open = (news.state as? NewsState.Loaded)?.articles?.firstOrNull { it.id == openId }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        if (open != null) {
            BackHandler { openId = null }
            ArticleScreen(open, onBack = { openId = null }, modifier = Modifier.navigationBarsPadding())
        } else {
            if (tab == AppTab.Today) {
                NewsScreen(news, newsScroll, onOpen = { openId = it.id })
            } else if (tab == AppTab.Menu) {
                MenuScreen(onOpenTab = { tab = it })
            } else {
                WebOnlyScreen(tab)
            }
            RTTabBar(
                tabs = AppTab.entries.map { it.item },
                active = tab.name,
                onChange = { tab = AppTab.valueOf(it) },
                size = RTTabBarSize.Full,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
