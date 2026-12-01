package com.realtalk.app

import com.realtalk.design.components.RTArticleImage
import com.realtalk.design.components.RTArticleLayout
import com.realtalk.design.components.RTArticlePart
import com.realtalk.design.components.RTArticleSection
import org.json.JSONArray
import org.json.JSONObject

data class Article(
    val id: String,
    val slug: String,
    val topicLabel: String,
    val headline: String,
    val dek: String,
    val author: String,
    val outlet: String,
    val time: String,
    val date: String,
    val sourcesHref: String,
    val readMinutes: Int,
    val cover: RTArticleImage?,
    val sections: List<RTArticleSection>
) {
    val page: String get() = Site.page("/news/$slug")
    val readTime: String get() = "$readMinutes min read"
}

fun parseFeed(json: String): List<Article> =
    JSONObject(json).getJSONArray("articles").objects().map(::parseArticle)

private fun parseArticle(json: JSONObject): Article {
    val body = json.optJSONArray("body")?.objects().orEmpty()
    val cover = body.asSequence()
        .flatMap { it.optJSONArray("parts")?.objects().orEmpty() }
        .mapNotNull(::parsePicture)
        .firstOrNull()
    return Article(
        id = json.getString("id"),
        slug = json.optString("slug").ifEmpty { json.getString("id") },
        topicLabel = json.optString("topic_label"),
        headline = json.getString("headline"),
        dek = json.optString("dek"),
        author = json.optString("author"),
        outlet = json.optString("outlet"),
        time = json.optString("time"),
        date = json.optString("date"),
        sourcesHref = json.optString("sources_href"),
        readMinutes = json.optInt("read_minutes", 1),
        cover = cover,
        sections = body.mapNotNull { parseSection(it, cover) }
    )
}

private fun parseSection(json: JSONObject, cover: RTArticleImage?): RTArticleSection? {
    val parts = json.optJSONArray("parts")?.objects().orEmpty().flatMap { parseParts(it, cover) }
    return if (parts.isEmpty()) null else RTArticleSection(layoutNamed(json.optString("layout")), parts)
}

private fun parseParts(json: JSONObject, cover: RTArticleImage?): List<RTArticlePart> = listOfNotNull(
    json.optString("heading").takeIf { it.isNotEmpty() }?.let(RTArticlePart::Heading),
    json.optString("text").takeIf { it.isNotEmpty() }?.let(RTArticlePart::Paragraph),
    parsePicture(json)?.takeIf { it != cover }?.let(RTArticlePart::Image)
)

private fun parsePicture(part: JSONObject): RTArticleImage? {
    val picture = part.optJSONObject("image") ?: return null
    val link = picture.optString("url").ifEmpty { return null }
    return RTArticleImage(Site.picture(link), picture.optString("alt"), picture.optString("caption"))
}

private fun layoutNamed(name: String): RTArticleLayout = when (name) {
    "image-left" -> RTArticleLayout.ImageLeft
    "image-right" -> RTArticleLayout.ImageRight
    "text-left" -> RTArticleLayout.TextLeft
    "text-right" -> RTArticleLayout.TextRight
    else -> RTArticleLayout.Stack
}

private fun JSONArray.objects(): List<JSONObject> = (0 until length()).mapNotNull(::optJSONObject)
