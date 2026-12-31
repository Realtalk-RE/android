package com.realtalk.app

import com.realtalk.design.components.RTTabBarItem

enum class AppTab(val title: String, val icon: String, val webPath: String) {
    Today("Today", "home", "/"),
    Podcasts("Podcasts", "podcasts", "/podcasts"),
    Analyze("Analyze", "analyze", "/analyze"),
    Map("Map", "pin", "/map"),
    You("You", "account", "/me"),
    Menu("Menu", "grid", "/site-map");

    val item: RTTabBarItem get() = RTTabBarItem(name, icon, title)
}
