package com.shilapi.xcertplay.update

/**
 * Release sources for this fork. Only the GitHub repository publishes packages for the
 * `com.faatang.diplay` application id; the former Gitee mirror is gone. The acceleration
 * mirrors proxy the same GitHub metadata and assets.
 */
internal object UpdateChannels {
    data class Source(val releasesUrl: String, val assetPrefix: String = "") {
        fun assetUrl(url: String): String = assetPrefix + url
    }

    private val github = Source(UpdateClient.GITHUB_RELEASES_URL)
    private val mirrorOne = Source("https://gh-proxy.com/${UpdateClient.GITHUB_RELEASES_URL}", "https://gh-proxy.com/")
    private val mirrorTwo = Source("https://ghproxy.net/${UpdateClient.GITHUB_RELEASES_URL}", "https://ghproxy.net/")

    fun sources(choice: Int): List<Source> = when (choice) {
        2 -> listOf(mirrorOne, github)
        3 -> listOf(mirrorTwo, github)
        else -> listOf(github)
    }
}
