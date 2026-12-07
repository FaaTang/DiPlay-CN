package com.shilapi.xcertplay.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateChannelsTest {
    @Test fun githubIsTheDefaultSource() {
        assertEquals(listOf(UpdateClient.GITHUB_RELEASES_URL), UpdateChannels.sources(1).map { it.releasesUrl })
        assertEquals(listOf(UpdateClient.GITHUB_RELEASES_URL), UpdateChannels.sources(0).map { it.releasesUrl })
    }

    @Test fun mirrorChoiceAppliesToBothMetadataAndAssets() {
        val mirror = UpdateChannels.sources(2).first()
        assertTrue(mirror.releasesUrl.startsWith("https://gh-proxy.com/https://api.github.com/"))
        assertEquals("https://gh-proxy.com/https://example.com/DiPlay-cn.apk",
            mirror.assetUrl("https://example.com/DiPlay-cn.apk"))
    }
}
