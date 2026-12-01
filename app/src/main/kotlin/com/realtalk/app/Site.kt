package com.realtalk.app

import java.net.URI

object Site {
    const val ORIGIN = "https://www.realtalkrealestate.com"
    private const val ARTICLE_PICTURE_PATH = "/api/v1/article-images/"

    fun page(path: String): String = ORIGIN + path

    fun picture(link: String): String {
        val path = runCatching { URI(link).rawPath }.getOrNull() ?: return link
        return if (path.startsWith(ARTICLE_PICTURE_PATH)) page(path) else link
    }
}
