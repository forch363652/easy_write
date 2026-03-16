package com.joker.kit.core.data.repository

import com.joker.kit.core.model.entity.Auth
import com.joker.kit.core.model.network.NetworkResponse
import com.joker.kit.core.network.datasource.auth.AuthNetworkDataSource
import com.joker.kit.core.util.security.messageSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

/**
 * 认证相关仓库
 *
 * @param authNetworkDataSource 认证网络数据源
 * @author Joker.X
 */
class AuthRepository @Inject constructor(
    private val authNetworkDataSource: AuthNetworkDataSource
) {

    /**
     * 密码登录
     *
     * @param params 登录参数
     * @return 认证信息Flow
     * @author Joker.X
     */
    fun loginByPassword(params: Map<String, String>): Flow<NetworkResponse<Auth>> = flow {
        emit(authNetworkDataSource.loginByPassword(params))
    }.flowOn(Dispatchers.IO)

    /**
     * 按旧项目逻辑适配：密码先做 SHA-256 摘要再请求登录接口
     */
    fun loginWithDigest(username: String, password: String): Flow<NetworkResponse<Auth>> = flow {
        val params = mapOf(
            "username" to username,
            "password" to messageSummary(password, "SHA-256")
        )
        emit(authNetworkDataSource.loginByPassword(params))
    }.flowOn(Dispatchers.IO)

    fun signUp(
        username: String,
        code: String,
        password: String
    ): Flow<NetworkResponse<Unit>> = flow {
        val params = mapOf(
            "username" to username,
            "code" to code,
            "password" to password
        )
        emit(authNetworkDataSource.signUp(params))
    }.flowOn(Dispatchers.IO)

    fun logout(): Flow<NetworkResponse<Unit>> = flow {
        emit(authNetworkDataSource.logout())
    }.flowOn(Dispatchers.IO)

    fun sendVerifyCode(accountOrEmail: String): Flow<NetworkResponse<Unit>> = flow {
        val params = mapOf(
            "codeType" to "1002",
            "graphicCode" to "ignore",
            "phoneOrEmail" to accountOrEmail
        )
        emit(authNetworkDataSource.sendVerifyCode(params))
    }.flowOn(Dispatchers.IO)

    fun sendVerifyCodeForSignUp(accountOrEmail: String): Flow<NetworkResponse<Unit>> = flow {
        val params = mapOf(
            "codeType" to "1001",
            "graphicCode" to "ignore",
            "phoneOrEmail" to accountOrEmail
        )
        emit(authNetworkDataSource.sendVerifyCode(params))
    }.flowOn(Dispatchers.IO)

    fun resetPassword(
        account: String,
        code: String,
        newPassword: String
    ): Flow<NetworkResponse<Unit>> = flow {
        val params = mapOf(
            "username" to account,
            "code" to code,
            "newPassword" to messageSummary(newPassword, "SHA-256")
        )
        emit(authNetworkDataSource.resetPassword(params))
    }.flowOn(Dispatchers.IO)
}
