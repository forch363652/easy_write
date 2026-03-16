package com.joker.kit.feature.${FEATURE_NAME}.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.joker.kit.feature.${FEATURE_NAME}.view.${PAGE_NAME}Route
import com.joker.kit.navigation.routes.${FEATURE_NAME}Routes

/**
 * ${CN_NAME} 页面导航
 *
 * @author Joker.X
 */
fun NavGraphBuilder.${PAGE_NAME}Screen() {
    composable(route = ${FEATURE_NAME}Routes.${PAGE_NAME}) {
        ${PAGE_NAME}Route()
    }
}
