package com.joker.kit.feature.smartadd.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.joker.kit.feature.smartadd.view.SmartAddRoute
import com.joker.kit.navigation.routes.SmartAddRoutes

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.smartAddGraph(sharedTransitionScope: SharedTransitionScope) {
    composable<SmartAddRoutes.SmartAdd> {
        SmartAddRoute()
    }
}
