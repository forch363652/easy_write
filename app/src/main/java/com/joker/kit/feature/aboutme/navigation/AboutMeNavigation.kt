package com.joker.kit.feature.aboutme.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.joker.kit.feature.aboutme.view.AboutMeRoute
import com.joker.kit.navigation.routes.AboutMeRoutes

/**
 * 关于我 页面导航
 *
 * @author Joker.X
 */
fun NavGraphBuilder.AboutMeScreen() {
    composable<AboutMeRoutes.AboutMe> {
        AboutMeRoute()
    }
}
