package com.joker.kit.feature.homepage.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.joker.kit.feature.homepage.view.HomePageRoute
import com.joker.kit.navigation.routes.HomePageRoutes

/**
 * 首页 页面导航
 *
 * @author Joker.X
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.HomePageScreen() {
    composable<HomePageRoutes.HomePage> {
        HomePageRoute()
    }
}