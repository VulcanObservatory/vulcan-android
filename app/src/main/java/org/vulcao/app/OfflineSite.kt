package org.vulcao.app

import android.content.Context
import android.webkit.MimeTypeMap
import android.webkit.WebResourceResponse
import androidx.webkit.WebViewAssetLoader
import java.io.IOException

/**
 * The site's static build, shipped inside the APK.
 *
 * The app always opens the live site when there is a connection; this copy is
 * the fallback, served through a virtual https origin so the site's absolute
 * paths (`/assets/...`) keep working exactly as they do online.
 */
object OfflineSite {

    /** Virtual origin the bundled copy is served from. */
    const val ORIGIN = "https://appassets.androidplatform.net"

    /** Where the bundled build lives inside the APK. */
    private const val ROOT = "site"

    const val START_URL = "$ORIGIN/index.html"

    fun isAvailable(context: Context): Boolean =
        runCatching { context.assets.list(ROOT)?.isNotEmpty() == true }.getOrDefault(false)

    fun assetLoader(context: Context): WebViewAssetLoader =
        WebViewAssetLoader.Builder()
            .setDomain("appassets.androidplatform.net")
            .addPathHandler("/", StaticSiteHandler(context))
            .build()

    /**
     * Serves files from `assets/site`, falling back to `index.html` for
     * directory-style routes such as `/rede/` or `/videos/10.12/`.
     */
    private class StaticSiteHandler(private val context: Context) : WebViewAssetLoader.PathHandler {
        override fun handle(path: String): WebResourceResponse? {
            val clean = path.trimStart('/').ifEmpty { "index.html" }
            val candidates = listOf(clean, "$clean/index.html", "$clean.html")
            for (candidate in candidates) {
                try {
                    val stream = context.assets.open("$ROOT/$candidate")
                    return WebResourceResponse(mimeOf(candidate), null, stream)
                } catch (_: IOException) {
                    // try the next candidate
                }
            }
            return null
        }

        private fun mimeOf(name: String): String {
            val ext = name.substringAfterLast('.', "").lowercase()
            return when (ext) {
                "html" -> "text/html"
                "js", "mjs" -> "application/javascript"
                "css" -> "text/css"
                "json" -> "application/json"
                "svg" -> "image/svg+xml"
                "png" -> "image/png"
                "jpg", "jpeg" -> "image/jpeg"
                "webp" -> "image/webp"
                "avif" -> "image/avif"
                "ico" -> "image/x-icon"
                "woff" -> "font/woff"
                "woff2" -> "font/woff2"
                "ttf" -> "font/ttf"
                "mp4" -> "video/mp4"
                "webm" -> "video/webm"
                "mp3" -> "audio/mpeg"
                "pdf" -> "application/pdf"
                "xml" -> "application/xml"
                "txt" -> "text/plain"
                else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
            }
        }
    }
}
