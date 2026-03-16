package com.joker.kit.navigation.routes

import kotlinx.serialization.Serializable

/**
 * 用户认证相关路由
 * 这里只提供一个示例登录路由
 */
object AuthRoutes {

    /**
     * 登录页
     */
    @Serializable
    data object Login

    /**
     * 注册页
     */
    @Serializable
    data object SignUp

    /**
     * 忘记密码页
     */
    @Serializable
    data object ForgetPassword
}
