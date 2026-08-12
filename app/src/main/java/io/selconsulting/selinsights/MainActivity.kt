package io.selconsulting.selinsights

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WebView.setWebContentsDebuggingEnabled(applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0)
        setContent { MaterialTheme(colorScheme = selColorScheme()) { SELInsightsApp() } }
    }
}

private fun selColorScheme() = androidx.compose.material3.lightColorScheme(
    primary = Color(0xFF1769AA),
    secondary = Color(0xFF10233F),
    surface = Color.White,
    background = Color(0xFFF4F7FA)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SELInsightsApp() {
    val context = LocalContext.current
    var webView by remember { mutableStateOf<WebView?>(null) }
    var selected by remember { mutableStateOf(AppDestination.Dashboard) }
    var loading by remember { mutableStateOf(true) }
    var canGoBack by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("SEL Insights") }
    var error by remember { mutableStateOf<String?>(null) }

    fun openExternal(url: String) {
        if (!NavigationPolicy.mayOpenExternally(url)) return
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        catch (_: ActivityNotFoundException) { error = "No app is available to open this link." }
    }

    BackHandler(enabled = canGoBack) { webView?.goBack() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { webView?.goBack() }, enabled = canGoBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (loading) CircularProgressIndicator(modifier = Modifier.padding(14.dp))
                    else IconButton(onClick = { webView?.reload() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = selected == destination,
                        onClick = {
                            selected = destination
                            error = null
                            webView?.loadUrl(destination.url)
                        },
                        icon = { Icon(destination.icon(), contentDescription = null) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            SELWebView(
                modifier = Modifier.fillMaxSize(),
                onReady = { webView = it },
                onState = { isLoading, back, pageTitle ->
                    loading = isLoading
                    canGoBack = back
                    if (!pageTitle.isNullOrBlank()) title = pageTitle
                },
                onError = { error = it },
                onExternal = ::openExternal
            )
            error?.let { message ->
                androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = Color.White) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.padding(32.dp),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Text("Unable to load", style = MaterialTheme.typography.headlineMedium)
                        Text(message, modifier = Modifier.padding(top = 12.dp, bottom = 20.dp))
                        androidx.compose.material3.Button(onClick = {
                            error = null
                            webView?.loadUrl(selected.url)
                        }) { Text("Try again") }
                    }
                }
            }
        }
    }
}

private fun AppDestination.icon() = when (this) {
    AppDestination.Dashboard -> Icons.Default.Analytics
    AppDestination.NewAnalysis -> Icons.Default.Search
    AppDestination.Account -> Icons.Default.AccountCircle
    AppDestination.Support -> Icons.Default.Help
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SELWebView(
    modifier: Modifier,
    onReady: (WebView) -> Unit,
    onState: (Boolean, Boolean, String?) -> Unit,
    onError: (String) -> Unit,
    onExternal: (String) -> Unit
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.userAgentString = "${settings.userAgentString} SELInsights-Android/1.0"
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                webChromeClient = object : WebChromeClient() {
                    override fun onReceivedTitle(view: WebView?, pageTitle: String?) {
                        onState((view?.progress ?: 100) < 100, view?.canGoBack() == true, pageTitle)
                    }
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        val url = request.url.toString()
                        return if (NavigationPolicy.isInternal(url)) false else {
                            onExternal(url)
                            true
                        }
                    }
                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        onState(true, view.canGoBack(), view.title)
                    }
                    override fun onPageFinished(view: WebView, url: String?) {
                        onState(false, view.canGoBack(), view.title)
                    }
                    override fun onReceivedError(view: WebView, request: WebResourceRequest, resourceError: WebResourceError) {
                        if (request.isForMainFrame) onError("SEL Insights could not load. Check your connection and try again.")
                    }
                }
                onReady(this)
                loadUrl(AppDestination.Dashboard.url)
            }
        }
    )
}
