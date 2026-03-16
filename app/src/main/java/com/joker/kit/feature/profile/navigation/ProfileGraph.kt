package com.joker.kit.feature.profile.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController

/**
 * “我的”模块导航图
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.profileGraph(
    navController: NavHostController,
    sharedTransitionScope: SharedTransitionScope
) {
    profileScreen(sharedTransitionScope)
}
