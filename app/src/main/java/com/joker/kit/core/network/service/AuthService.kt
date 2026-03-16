package com.joker.kit.core.network.service

import com.joker.kit.core.model.entity.Auth
import com.joker.kit.core.model.network.NetworkResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PUT

/**
 * 认证相关接口
 *
 * @author Joker.X
 */
interface AuthService {

    /**
     * 密码登录
     *
     * @param params 密码登录请求参数
     * @return 认证信息响应
     * @author Joker.X
     */
    @POST("account/login")
    suspend fun loginByPassword(@Body params: Map<String, String>): NetworkResponse<Auth>

    /**
     * 注册账号
     */
    @POST("account/register")
    suspend fun signUp(@Body params: Map<String, String>): NetworkResponse<Unit>

    /**
     * 退出登录
     */
    @DELETE("account/logout")
    suspend fun logout(): NetworkResponse<Unit>

    /**
     * 发送找回密码验证码
     */
    @POST("account/verify")
    suspend fun sendVerifyCode(@Body params: Map<String, String>): NetworkResponse<Unit>

    /**
     * 重置密码
     */
    @PUT("account/password/reset")
    suspend fun resetPassword(@Body params: Map<String, String>): NetworkResponse<Unit>
} 