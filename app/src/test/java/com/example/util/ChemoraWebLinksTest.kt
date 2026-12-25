package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URI

class ChemoraWebLinksTest {

    @Test
    fun allUrls_areHttpsUnderChemoraDomain() {
        assertEquals(6, ChemoraWebLinks.allUrls.size)
        ChemoraWebLinks.allUrls.forEach { raw ->
            val uri = URI(raw)
            assertEquals("Expected https scheme for $raw", "https", uri.scheme)
            assertEquals("Expected chemora.runs-on.dev host for $raw", "chemora.runs-on.dev", uri.host)
        }
        assertTrue(ChemoraWebLinks.BASE_URL.endsWith("/"))
        assertTrue(ChemoraWebLinks.EXPERIMENTS_URL.endsWith("/experiments"))
        assertTrue(ChemoraWebLinks.LEARN_URL.endsWith("/learn"))
        assertTrue(ChemoraWebLinks.PRIVACY_URL.endsWith("/privacy"))
        assertTrue(ChemoraWebLinks.TERMS_URL.endsWith("/terms"))
        assertTrue(ChemoraWebLinks.COOKIE_POLICY_URL.endsWith("/cookie-policy"))
    }
}
