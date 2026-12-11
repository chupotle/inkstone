package com.chupotle.inkstone.updater

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitHubSelfUpdaterTest {

    @Test
    fun `detects newer patch minor and major versions`() {
        assertTrue(GitHubSelfUpdater.isNewerVersion("v0.1.9", "0.1.8"))
        assertTrue(GitHubSelfUpdater.isNewerVersion("v0.1.10", "0.1.9"))
        assertTrue(GitHubSelfUpdater.isNewerVersion("v0.2.0", "0.1.99"))
        assertTrue(GitHubSelfUpdater.isNewerVersion("v1.0.0", "0.9.9"))
    }

    @Test
    fun `returns false for equal or older versions`() {
        assertFalse(GitHubSelfUpdater.isNewerVersion("v0.1.8", "0.1.8"))
        assertFalse(GitHubSelfUpdater.isNewerVersion("0.1.8", "v0.1.8"))
        assertFalse(GitHubSelfUpdater.isNewerVersion("v0.1.7", "0.1.8"))
        assertFalse(GitHubSelfUpdater.isNewerVersion("v0.1.8-debug", "0.1.8"))
    }
}
