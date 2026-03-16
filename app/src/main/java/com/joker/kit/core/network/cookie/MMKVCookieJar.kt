package com.joker.kit.core.network.cookie

import com.joker.kit.core.util.storage.MMKVUtils
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MMKVCookieJar @Inject constructor() : CookieJar {
    companion object {
        private const val KEY_COOKIES = "network_cookie_jar_items"
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (cookies.isEmpty()) return
        val existing = readCookies(url)
        val deduplicated = existing.filterNot { old ->
            cookies.any { new ->
                old.name == new.name && old.domain == new.domain && old.path == new.path
            }
        }
        val merged = (deduplicated + cookies).filterNotExpired()
        MMKVUtils.putStringSet(KEY_COOKIES, merged.map { it.toString() }.toSet())
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val all = readCookies(url)
        val valid = all.filterNotExpired()
        if (valid.size != all.size) {
            MMKVUtils.putStringSet(KEY_COOKIES, valid.map { it.toString() }.toSet())
        }
        return valid.filter { it.matches(url) }
    }

    fun clearAll() {
        MMKVUtils.remove(KEY_COOKIES)
    }

    private fun readCookies(url: HttpUrl): List<Cookie> {
        return MMKVUtils.getStringSet(KEY_COOKIES)
            .mapNotNull { Cookie.parse(url, it) }
    }

    private fun List<Cookie>.filterNotExpired(now: Long = System.currentTimeMillis()): List<Cookie> {
        return filter { it.expiresAt >= now }
    }
}
