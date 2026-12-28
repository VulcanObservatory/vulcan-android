package org.vulcao.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VulcanUrlsTest {

    @Test
    fun siteLinksStayInsideTheApp() {
        assertTrue(VulcanUrls.isInternal("https://vulcao.org/"))
        assertTrue(VulcanUrls.isInternal("https://vulcao.org/rede/"))
        assertTrue(VulcanUrls.isInternal("https://www.vulcao.org/videos/10.12/"))
    }

    @Test
    fun otherSitesOpenOutside() {
        assertFalse(VulcanUrls.isInternal("https://example.com/"))
        assertFalse(VulcanUrls.isInternal("https://vulcao.org.example.com/"))
        assertFalse(VulcanUrls.isInternal(null))
        assertFalse(VulcanUrls.isInternal(""))
    }

    @Test
    fun schemeHandling() {
        assertTrue(VulcanUrls.isExternalScheme("mailto:contato@vulcao.org"))
        assertTrue(VulcanUrls.isExternalScheme("tel:+5519999148596"))
        assertFalse(VulcanUrls.isExternalScheme("https://vulcao.org/"))
    }

    @Test
    fun hostParsing() {
        assertEquals("vulcao.org", VulcanUrls.hostOf("https://vulcao.org/a?b=1#c"))
        assertEquals("vulcao.org", VulcanUrls.hostOf("https://user@vulcao.org:8443/x"))
        assertNull(VulcanUrls.hostOf("vulcao.org"))
    }
}
