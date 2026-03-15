package com.joker.kit.feature.aboutme.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController

/**
 * 关于我模块导航图
 *
 * @param navController 导航控制器
 * @param sharedTransitionScope 共享转场作用域
 * @author Joker.X
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Suppress("UNUSED_PARAMETER")
fun NavGraphBuilder.aboutMeGraph(
    navController: NavHostController,
    sharedTransitionScope: SharedTransitionScope
) {
    AboutMeScreen()
}
