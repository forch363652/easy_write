package com.joker.kit.feature.imagerecognize.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.joker.kit.feature.imagerecognize.view.ImageRecognizePickerRoute
import com.joker.kit.feature.imagerecognize.view.ImageRecognizePreviewRoute
import com.joker.kit.navigation.routes.ImageRecognizeRoutes

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.imageRecognizeGraph(sharedTransitionScope: SharedTransitionScope) {
    composable<ImageRecognizeRoutes.Picker> {
        ImageRecognizePickerRoute()
    }
    composable<ImageRecognizeRoutes.Preview> {
        ImageRecognizePreviewRoute()
    }
}
