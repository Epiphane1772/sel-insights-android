package io.selconsulting.selinsights

enum class AppDestination(val label: String, val path: String) {
    Dashboard("Dashboard", "/dashboard"),
    NewAnalysis("New analysis", "/sites/new"),
    Account("My account", "/account"),
    Support("Support", "/support");

    val url: String get() = "$BASE_URL$path"

    companion object {
        const val BASE_URL = "https://selinsights.selconsulting.io"
    }
}
