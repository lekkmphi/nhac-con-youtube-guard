package com.ytguard.tv

import org.junit.Assert.*
import org.junit.Test

class ChannelLookupTest {
    private val id = "UCVHFbqXqoYvEWM1Ddxl0QDg"
    private val page = """<meta property="og:title" content="Bé &amp; Mẹ &#39;TV&#39;">
        <meta property="og:url" content="https://www.youtube.com/channel/$id">
        <meta property="og:type" content="profile"></head>"""

    @Test fun acceptsChannelsAndDropsShareParameters() {
        for (input in listOf("  @TenKenh  ", "TenKenh", "youtube.com/@TenKenh/?si=abc",
            "https://m.youtube.com/@TenKenh/videos#x", "https://www.youtube.com/@TenKenh/shorts"))
            assertEquals("/@TenKenh", ChannelLookup.path(input))
        assertEquals("/@BéHọc", ChannelLookup.path("youtube.com/@B%C3%A9H%E1%BB%8Dc"))
        assertEquals("/user/Original", ChannelLookup.path("youtube.com/user/Original"))
        assertEquals("/c/Original", ChannelLookup.path("youtube.com/c/Original/about"))
        assertEquals("/channel/$id", ChannelLookup.path("https://youtube.com/channel/$id?x=1"))
        assertEquals("/channel/$id", ChannelLookup.path(id))
    }

    @Test fun refusesVideosForeignHostsAndInvalidNames() {
        for (input in listOf("", "@", "Kênh hiển thị", "https://youtube.com/watch?v=xyz", "youtu.be/xyz",
            "youtube.com/shorts/abc", "youtube.com/channel/UCabc", "youtube.com/redirect?q=abc",
            "www.youtube.com.evil.example/@abc", "https://example.org@youtube.com/@test",
            "http://localhost/@abc", "ftp://youtube.com/@abc", "https://youtube.com:8000/@abc",
            "youtube.com/@abc%2Fdef", "youtube.com/@abc/../../about", "youtube.com/@abc%0a",
            "https://youtube.com/@a\\b", "youtube.com/user/..", "youtube.com/@abc/video/x")) {
            assertNull(input, ChannelLookup.path(input))
        }
    }

    @Test fun parsesOnlyProfileMetadataAcrossReadBoundaries() {
        val html = " ".repeat(16376) + page
        assertEquals("Bé & Mẹ 'TV'", ChannelLookup.readName(html.reader(), "/@example"))
        assertNull(ChannelLookup.readName(html.reader(), "/@example") { true })
        assertNull(ChannelLookup.readName(page.replace("profile", "video.other").reader(), "/@example"))
        assertNull(ChannelLookup.readName(page.replace(id, "UC123").reader(), "/@example"))
        assertNull(ChannelLookup.readName(page.reader(), "/channel/UCaaaaaaaaaaaaaaaaaaaaaa"))
        assertEquals("Bé & Mẹ 'TV'", ChannelLookup.readName(("</head><body>" + page).reader(), "/@example"))
        assertNull(ChannelLookup.readName("<title>YouTube</title>".reader(), "/@example"))
    }
}
