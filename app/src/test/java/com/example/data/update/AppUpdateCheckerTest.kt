package com.example.data.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun compareVersions_handlesStandardAndPaddedVersions() {
        assertTrue(AppUpdateChecker.compareVersions("1.1", "1.0") > 0)
        assertTrue(AppUpdateChecker.compareVersions("v1.0.1", "1.0") > 0)
        assertEquals(0, AppUpdateChecker.compareVersions("v2.0", "2.0.0"))
        assertTrue(AppUpdateChecker.compareVersions("1.2", "1.10") < 0)
    }

    @Test
    fun compareVersions_handlesPreReleasesLowerThanFinalRelease() {
        assertTrue(AppUpdateChecker.compareVersions("1.1.0-alpha", "1.1.0") < 0)
        assertTrue(AppUpdateChecker.compareVersions("1.1.0-alpha", "1.1.0-beta") < 0)
        assertTrue(AppUpdateChecker.compareVersions("1.1.0-beta.2", "1.1.0-beta.10") < 0)
        assertTrue(AppUpdateChecker.compareVersions("1.1.0-rc.1", "1.0.0") > 0)
        assertEquals(0, AppUpdateChecker.compareVersions("1.2.0+build42", "1.2.0"))
    }

    @Test
    fun isPreReleaseVersion_detectsSuffixesCorrectly() {
        assertTrue(AppUpdateChecker.isPreReleaseVersion("v1.2.0-beta.1"))
        assertFalse(AppUpdateChecker.isPreReleaseVersion("v1.2.0"))
        assertFalse(AppUpdateChecker.isPreReleaseVersion("1.2.0+20261225"))
    }

    @Test
    fun extractSha256Hex_rejectsNullPlaceholderAndNonSha256() {
        assertNull(AppUpdateChecker.extractSha256Hex(""))
        assertNull(AppUpdateChecker.extractSha256Hex("null"))
        assertNull(AppUpdateChecker.extractSha256Hex("NULL"))
        assertNull(AppUpdateChecker.extractSha256Hex("sha512:" + "a".repeat(128)))
        assertNull(AppUpdateChecker.extractSha256Hex("sha256:nothex"))

        val valid = "a1b2c3d4".repeat(8)
        assertEquals(valid, AppUpdateChecker.extractSha256Hex("sha256:${valid.uppercase()}"))
        assertEquals(valid, AppUpdateChecker.extractSha256Hex(valid))
    }
}
