package com.realtalk.app

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.realtalk.design.tokens.RTColorDark
import com.realtalk.design.tokens.RTColorLight
import com.realtalk.design.tokens.RTRadius
import com.realtalk.design.tokens.RTType

data class MenuItem(
    val label: String,
    @DrawableRes val art: Int,
    val path: String,
    val tab: AppTab? = null
)

val MenuItems = listOf(
    MenuItem("Feed", R.drawable.menu_feed, "/", AppTab.Today),
    MenuItem("Forums", R.drawable.menu_forums, "/forums"),
    MenuItem("Calculators", R.drawable.menu_calculators, "/analyze", AppTab.Analyze),
    MenuItem("Deals", R.drawable.menu_deals, "/deals"),
    MenuItem("Map", R.drawable.menu_map, "/map", AppTab.Map),
    MenuItem("Learn", R.drawable.menu_learn, "/learn"),
    MenuItem("Podcasts", R.drawable.menu_podcasts, "/podcasts", AppTab.Podcasts),
    MenuItem("Free guides", R.drawable.menu_guides, "/guides"),
    MenuItem("Ask David", R.drawable.menu_ask, "/ask"),
    MenuItem("Mentorship", R.drawable.menu_mentorship, "/mentorship"),
    MenuItem("People", R.drawable.menu_people, "/people"),
    MenuItem("What did you pay?", R.drawable.menu_prices, "/prices"),
    MenuItem("Manager reviews", R.drawable.menu_managers, "/managers"),
    MenuItem("How we check", R.drawable.menu_trust, "/trust"),
    MenuItem("RealTalk Plus", R.drawable.menu_plus, "/membership"),
    MenuItem("Site map", R.drawable.menu_sitemap, "/site-map")
)

@Composable
fun MenuScreen(onOpenTab: (AppTab) -> Unit) {
    val links = LocalUriHandler.current
    val open: (MenuItem) -> Unit = { item ->
        val tab = item.tab
        if (tab != null) onOpenTab(tab) else links.openUri(Site.page(item.path))
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = TabBarClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { ScreenTitle("Menu") }
        items(MenuItems.chunked(2)) { row ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { item -> MenuTile(item, { open(item) }, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MenuTile(item: MenuItem, onClick: () -> Unit, modifier: Modifier) {
    val dark = isSystemInDarkTheme()
    val ink = if (dark) RTColorDark.Ink else RTColorLight.Ink
    val paper = if (dark) RTColorDark.Paper else RTColorLight.Paper
    val line = if (dark) RTColorDark.Line else RTColorLight.Line
    val presses = remember { MutableInteractionSource() }
    val pressed by presses.collectIsPressedAsState()
    Column(
        verticalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .scale(if (pressed) 0.97f else 1f)
            .heightIn(min = 112.dp)
            .clip(RTRadius.squircle24)
            .background(paper)
            .border(1.dp, line, RTRadius.squircle24)
            .clickable(interactionSource = presses, indication = null, role = Role.Button, onClick = onClick)
            .padding(16.dp)
    ) {
        Text(item.label, style = RTType.body, fontWeight = FontWeight.SemiBold, color = ink)
        Spacer(Modifier.height(16.dp))
        Image(painter = painterResource(item.art), contentDescription = null, modifier = Modifier.size(40.dp))
    }
}
