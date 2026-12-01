package com.realtalk.app

import com.realtalk.design.components.RTArticlePart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val PICTURE_PATH = "/api/v1/article-images/a1/cover.webp"

private fun feed(body: String) =
    """{"articles":[{"id":"a1","headline":"Rents rise","body":$body}]}"""

class ArticleTest {
    @Test
    fun picturesOnTheUnreachableApiHostMoveToTheSite() {
        assertEquals(Site.ORIGIN + PICTURE_PATH, Site.picture("https://api.realtalkrealestate.com$PICTURE_PATH"))
    }

    @Test
    fun picturesFromOtherHostsAreLeftAlone() {
        assertEquals("https://example.com/photo.jpg", Site.picture("https://example.com/photo.jpg"))
    }

    @Test
    fun theCoverPictureIsNotRepeatedInTheBody() {
        val article = parseFeed(
            feed("""[{"parts":[{"image":{"url":"https://example.com/c.jpg"}}]},{"parts":[{"text":"Hello"}]}]""")
        ).single()
        assertEquals("https://example.com/c.jpg", article.cover?.url)
        assertEquals(listOf(RTArticlePart.Paragraph("Hello")), article.sections.single().parts)
    }

    @Test
    fun aStoryWithNoBodyHasNoCoverAndNoSections() {
        val article = parseFeed(feed("[]")).single()
        assertNull(article.cover)
        assertEquals(emptyList<Any>(), article.sections)
        assertEquals("a1", article.slug)
    }
}
