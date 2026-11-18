package com.mazecrypto.app

import com.mazecrypto.app.data.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** CM2: with no proxy set, a running Tor (Orbot) is used on its own. */
class ProxyAutoTest {
    private val none: (String, Int) -> Boolean = { _, _ -> false }
    private val orbot: (String, Int) -> Boolean = { h, p -> h == "127.0.0.1" && p == 9050 }

    @Test
    fun configuredProxyWins() {
        val s = Settings(proxyEnabled = true, proxyUrl = "socks5h://10.0.0.2:1080")
        assertEquals("socks5h://10.0.0.2:1080", s.effectiveProxy(orbot))
    }

    @Test
    fun orbotIsUsedWhenRunning() {
        assertEquals("socks5h://127.0.0.1:9050", Settings().effectiveProxy(orbot))
    }

    @Test
    fun directWhenNoTorRuns() {
        assertNull(Settings().effectiveProxy(none))
    }

    @Test
    fun theUserCanTurnItOff() {
        assertNull(Settings(proxyAutoTor = false).effectiveProxy(orbot))
    }

    @Test
    fun customTorPortIsTriedFirst() {
        val probe: (String, Int) -> Boolean = { _, p -> p == 9150 || p == 9050 }
        assertEquals("socks5h://127.0.0.1:9150", Settings(torPort = 9150).effectiveProxy(probe))
    }

    @Test
    fun settingSurvivesSaveAndLoad() {
        val off = Settings(proxyAutoTor = false)
        assertEquals(false, Settings.fromJson(off.toJson()).proxyAutoTor)
        assertEquals(true, Settings.fromJson(Settings().toJson()).proxyAutoTor)
    }
}
