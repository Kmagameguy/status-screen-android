package com.kgameguy.statusscreen.data.remote

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object ServerAddress {
    fun normalize(input: String): String? {
        var text = input.trim()
        if (text.isEmpty()) {
            return null
        }
        if (!text.contains("://")) {
            text = "http://$text"
        }

        val url = text.toHttpUrlOrNull() ?: return null
        return url.toString().trimEnd('/')
    }
}
