package com.joker.kit.feature.manualadd.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.joker.kit.feature.manualadd.view.ManualAddRoute
import com.joker.kit.navigation.routes.ManualAddRoutes

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.manualAddGraph(sharedTransitionScope: SharedTransitionScope) {
    composable<ManualAddRoutes.ManualAdd> {
        ManualAddRoute()
    }
}
