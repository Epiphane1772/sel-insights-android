package io.selconsulting.selinsights

import java.net.URI

object NavigationPolicy {
    fun isInternal(url: String): Boolean = runCatching {
        val uri = URI(url)
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals("selinsights.selconsulting.io", ignoreCase = true)
    }.getOrDefault(false)

    fun mayOpenExternally(url: String): Boolean = runCatching {
        URI(url).scheme?.lowercase() in setOf("http", "https", "mailto", "tel")
    }.getOrDefault(false)
}
