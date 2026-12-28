package org.vulcao.app

/**
 * Where a tapped link should go.
 *
 * The app is a shell around vulcao.org. Links that belong to the observatory
 * stay inside the WebView so the app feels native; everything else opens in the
 * device browser so the site is never used as a browser frame for the wider web.
 */
object VulcanUrls {

    const val HOME = "https://vulcao.org/"

    private val internalHosts = setOf("vulcao.org", "www.vulcao.org")

    /** True when [url] belongs to the observatory and may load in the app. */
    fun isInternal(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val host = hostOf(url) ?: return false
        return internalHosts.contains(host.lowercase())
    }

    /** True when the link is something the system should handle (mail, phone, maps). */
    fun isExternalScheme(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val scheme = url.substringBefore(':', "").lowercase()
        return scheme.isNotEmpty() && scheme != "http" && scheme != "https"
    }

    /** Host of an http(s) URL, or null when it cannot be read. */
    fun hostOf(url: String): String? {
        val withoutScheme = url.substringAfter("://", "")
        if (withoutScheme.isEmpty()) return null
        val authority = withoutScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        val host = authority.substringAfter('@').substringBefore(':')
        return host.ifEmpty { null }
    }
}
