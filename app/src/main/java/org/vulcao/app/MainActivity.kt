package org.vulcao.app

import android.os.Bundle
import androidx.activity.ComponentActivity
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
        enableEdgeToEdge()
        setContent {
            VulcanTheme {
                VulcanScreen(
                    startUrl = intent?.data?.toString()?.takeIf { VulcanUrls.isInternal(it) }
                )
            }
        }
    }
}
