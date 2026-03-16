package com.joker.kit.core.auth

object AuthStrictPolicy {
    private val successCodes = setOf(1000, 200)

    fun isSuccess(code: Int): Boolean = successCodes.contains(code)

    /**
     * 旧后端登录成功返回 code=200 且 data=null，通过 Cookie 维持会话
     */
    fun isCookieSessionSuccess(code: Int, authDataPresent: Boolean): Boolean {
        return code == 200 && !authDataPresent
    }

    fun hasValidToken(token: String?): Boolean {
        if (token.isNullOrBlank()) return false
        // JWT 常见格式：xxx.yyy.zzz
        return token.count { it == '.' } >= 2 && token.length >= 20
    }
}
