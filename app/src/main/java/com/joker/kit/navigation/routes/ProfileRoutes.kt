package com.joker.kit.navigation.routes

import kotlinx.serialization.Serializable

/**
 * “我的”模块路由
 */
object ProfileRoutes {
    /**
     * 我的首页
     */
    @Serializable
    data object Profile

    /**
     * 问题反馈页
     */
    @Serializable
    data object Feedback

    /**
     * 常见问题页
     */
    @Serializable
    data object Faq
}
