package com.joker.kit.feature.profile.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.joker.kit.feature.profile.view.FaqRoute
import com.joker.kit.feature.profile.view.FeedbackRoute
import com.joker.kit.feature.profile.view.ProfileRoute
import com.joker.kit.navigation.routes.ProfileRoutes

/**
 * 注册“我的”页面路由
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.profileScreen(sharedTransitionScope: SharedTransitionScope) {
    composable<ProfileRoutes.Profile> {
        ProfileRoute()
    }
    composable<ProfileRoutes.Feedback> {
        FeedbackRoute()
    }
    composable<ProfileRoutes.Faq> {
        FaqRoute()
    }
}
