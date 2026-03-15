package com.joker.kit.feature.homepage.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.Fragment
import com.joker.kit.core.designsystem.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 兼容旧版 Fragment 首页入口，内部直接渲染当前 Compose 首页路由。
 */
@AndroidEntryPoint
class HomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return ComposeView(requireContext()).apply {
            setContent {
                AppTheme {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        HomePageRoute()
                    }
                }
            }
        }
    }
}
