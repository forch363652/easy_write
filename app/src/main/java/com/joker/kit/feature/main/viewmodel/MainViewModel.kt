package com.joker.kit.feature.main.viewmodel

import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.state.UserState
import com.joker.kit.navigation.AppNavigator
import com.joker.kit.navigation.routes.AboutMeRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * 主界面 ViewModel
 *
 * @param navigator 导航控制器
 * @param userState 全局用户状态
 * @author Joker.X
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    /**
     * 切换底部导航 tab
     *
     * @param tab 目标 Tab
     * @author Joker.X
     */
    fun selectTab(tab: MainTab) {
        if (tab == _uiState.value.currentTab) return
        _uiState.value = _uiState.value.copy(currentTab = tab)
    }

    /**
     * 点击“我的”时跳转到关于我页面
     */
    fun onMineClick() {
        navigate(AboutMeRoutes.AboutMe)
    }
}

/**
 * Main 页面 UI 状态
 *
 * @param currentTab 当前底部栏 tab
 * @author Joker.X
 */
data class MainUiState(
    val currentTab: MainTab = MainTab.Core
)




/**
 * Main 页面底部栏 Tab
 *
 * @param title Tab 标题
 * @author Joker.X
 */
enum class MainTab(val title: String) {
    Core("core"),
    Navigation("Navigation"),
    HomePage("首页"),
    Statistics("统计"),
    Find("发现"),
    Mine("我的");
    val index: Int get() = ordinal

    companion object {
        val allTabs: List<MainTab> = entries

        /**
         * 根据索引获取 Tab
         *
         * @param index 底部栏索引
         * @return 对应的 Tab，超出范围返回 Core
         * @author Joker.X
         */
        fun fromIndex(index: Int): MainTab {
            return allTabs.getOrElse(index) { Core }
        }
    }
}
