package com.joker.kit.core.network.interceptor

import com.joker.kit.core.datastore.datasource.auth.AuthStoreDataSource
import com.joker.kit.core.datastore.datasource.userinfo.UserInfoStoreDataSource
import com.joker.kit.core.network.cookie.MMKVCookieJar
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 会话过期拦截器
 *
 * 对齐旧项目 401 自动本地登出逻辑：
 * 当服务端返回 401 时，清理本地认证和用户信息。
 */
@Singleton
class SessionExpiredInterceptor @Inject constructor(
    private val authStoreDataSource: AuthStoreDataSource,
    private val userInfoStoreDataSource: UserInfoStoreDataSource,
    private val cookieJar: MMKVCookieJar
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())
        if (response.code == 401) {
            runBlocking {
                kotlin.runCatching {
                    authStoreDataSource.clearAuth()
                    userInfoStoreDataSource.clearUserInfo()
                    cookieJar.clearAll()
                }.onFailure {
                    Timber.w(it, "Clear local session failed when 401")
                }
            }
        }
        return response
    }
}
