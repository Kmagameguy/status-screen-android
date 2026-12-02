package com.kgameguy.statusscreen.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerAddressTest {

    @Test
    fun `a bare LAN address gets http`() {
        assertEquals("http://172.16.0.1:11232", ServerAddress.normalize("172.16.0.1:11232"))
    }

    @Test
    fun `a bare hostname gets http`() {
        assertEquals("http://tracker.local:3000", ServerAddress.normalize("tracker.local:3000"))
    }

    @Test
    fun `an explicit scheme is kept as typed`() {
        assertEquals("https://tracker.example.com", ServerAddress.normalize("https://tracker.example.com"))
        assertEquals("http://192.168.1.50:11232", ServerAddress.normalize("http://192.168.1.50:11232"))
    }

    @Test
    fun `whitespace and a trailing slash are removed`() {
        assertEquals("https://tracker.example.com", ServerAddress.normalize("  https://tracker.example.com/  "))
    }

    @Test
    fun `a path prefix survives, for servers behind a reverse proxy`() {
        assertEquals("https://example.com/tracker", ServerAddress.normalize("https://example.com/tracker/"))
    }

    @Test
    fun `blank or unusable input is refused`() {
        for (bad in listOf("", "   ", "http://", "ftp://host", "not a url")) {
            assertNull("'$bad' should be refused", ServerAddress.normalize(bad))
        }
    }
}
