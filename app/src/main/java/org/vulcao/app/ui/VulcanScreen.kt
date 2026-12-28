package org.vulcao.app.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.view.KeyEvent
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebResourceResponse
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import org.vulcao.app.OfflineSite
import org.vulcao.app.VulcanUrls

/** True when the device has a usable connection right now. */
private fun isOnline(context: Context): Boolean {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return true
    val network = manager.activeNetwork ?: return false
    val caps = manager.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

/** Plain holder so the Compose tree never writes state during composition. */
private class WebViewHolder {
    var web: WebView? = null
}

/**
 * The site fills the screen; the only chrome is a reload button and the system
 * back gesture walking the web history before leaving the app.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VulcanScreen(startUrl: String?) {
    val holder = remember { WebViewHolder() }
    var canGoBack by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val hasOfflineCopy = remember { OfflineSite.isAvailable(context) }

    BackHandler(enabled = canGoBack) {
        holder.web?.goBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08080A))
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val assetLoader = OfflineSite.assetLoader(ctx)
                WebView(ctx).apply {
                    setBackgroundColor(AndroidColor.parseColor("#08080A"))
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mediaPlaybackRequiresUserGesture = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        userAgentString = "$userAgentString VulcanApp/1.0"
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView,
                            request: WebResourceRequest
                        ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)

                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            val url = request.url.toString()
                            if (VulcanUrls.isInternal(url)) return false
                            runCatching {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                            return true
                        }

                        override fun doUpdateVisitedHistory(
                            view: WebView,
                            url: String?,
                            isReload: Boolean
                        ) {
                            canGoBack = view.canGoBack()
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: WebResourceRequest,
                            error: WebResourceError
                        ) {
                            if (request.isForMainFrame) {
                                // Live site unreachable: fall back to the copy
                                // that ships inside the APK.
                                if (hasOfflineCopy) {
                                    view.loadUrl(OfflineSite.START_URL)
                                } else {
                                    view.loadUrl("file:///android_asset/offline.html")
                                }
                            }
                        }
                    }
                    setOnKeyListener { _, keyCode, event ->
                        if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_DOWN) {
                            if (canGoBack()) {
                                goBack()
                                true
                            } else {
                                false
                            }
                        } else {
                            false
                        }
                    }
                    val start = startUrl ?: if (isOnline(ctx) || !hasOfflineCopy) {
                        VulcanUrls.HOME
                    } else {
                        OfflineSite.START_URL
                    }
                    loadUrl(start)
                    holder.web = this
                }
            }
        )

        IconButton(
            onClick = { holder.web?.reload() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 88.dp, end = 12.dp)
                .size(40.dp),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color(0x33FFFFFF),
                contentColor = Color(0xFFFF6A00)
            )
        ) {
            Text(
                text = "↻",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFFFF6A00)
            )
        }
    }
}
