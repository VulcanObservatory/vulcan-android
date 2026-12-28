package org.vulcao.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.vulcao.app.ui.VulcanScreen
import org.vulcao.app.ui.VulcanTheme

/**
 * Single activity, single screen: the observatory site in a web view with the
 * app's own dark frame. Compose only wraps the web view; the site itself keeps
 * looking exactly as it does on the web.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Dark app, so the status and navigation icons must be light; the
        // default would draw them dark on the near-black background.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            VulcanTheme {
                VulcanScreen(
                    startUrl = intent?.data?.toString()?.takeIf { VulcanUrls.isInternal(it) }
                )
            }
        }
    }
}
