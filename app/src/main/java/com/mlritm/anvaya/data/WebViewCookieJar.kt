package com.mlritm.anvaya.data

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

/**
 * Shares cookies seamlessly between OkHttp API/HTML fetches and Android's WebView CookieManager
 * so students only sign in once and downloads/WebView pages inherit the live PHP session.
 */
class WebViewCookieJar : CookieJar {

    private fun cookieManagerOrNull(): CookieManager? = try {
        CookieManager.getInstance()
    } catch (_: Throwable) {
        null
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val manager = cookieManagerOrNull() ?: return
        val urlString = url.toString()
        for (cookie in cookies) {
            manager.setCookie(urlString, cookie.toString())
        }
        manager.flush()
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val manager = cookieManagerOrNull() ?: return emptyList()
        val raw = manager.getCookie(url.toString()) ?: return emptyList()
        return raw.split(";")
            .mapNotNull { segment ->
                val trimmed = segment.trim()
                if (trimmed.isEmpty()) null else Cookie.parse(url, trimmed)
            }
    }

    fun clearAll() {
        val manager = cookieManagerOrNull() ?: return
        manager.removeAllCookies(null)
        manager.flush()
    }

    fun hasSessionCookie(url: String = AnvayaConstants.BASE_URL): Boolean {
        val manager = cookieManagerOrNull() ?: return false
        val raw = manager.getCookie(url)
        return !raw.isNullOrBlank()
    }

    fun getCookieHeader(url: String): String? {
        val manager = cookieManagerOrNull() ?: return null
        return manager.getCookie(url)?.takeIf { it.isNotBlank() }
    }
}
