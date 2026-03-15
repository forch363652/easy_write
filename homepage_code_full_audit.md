# 首页代码总览

该文件按“首页入口 → 导航 → UI → ViewModel/State → 数据来源 → 公共依赖”整理当前项目真实代码，方便逐行对照。

## 1. 首页入口

### `app/src/main/java/com/joker/kit/MainActivity.kt`

```
package com.joker.kit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.joker.kit.core.designsystem.theme.AppTheme
import com.joker.kit.navigation.AppNavHost
import com.joker.kit.navigation.AppNavigator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 应用的主Activity
 * 使用@AndroidEntryPoint注解标记为Hilt依赖注入的入口点
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: AppNavigator

    override fun onCreate(savedInstanceState: Bundle?) {
        // 启动页
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // 启用边缘到边缘的显示效果
        enableEdgeToEdge()
        // 设置Compose内容
        setContent {
            // 应用主题包装
            AppTheme {
                // 设置应用的导航宿主，并传入导航管理器和路由注册器
                // 这样所有页面都可以通过导航管理器进行导航操作
                AppNavHost(navigator = navigator)
            }
        }

        // 不让启动界面一直显示
        splashScreen.setKeepOnScreenCondition {
            false
        }
    }
}
```

### `app/src/main/java/com/joker/kit/navigation/AppNavHost.kt`

```
package com.joker.kit.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.joker.kit.feature.aboutme.navigation.aboutMeGraph
import com.joker.kit.feature.auth.navigation.authGraph
import com.joker.kit.feature.demo.navigation.demoGraph
import com.joker.kit.feature.main.navigation.mainGraph
import com.joker.kit.feature.user.navigation.userGraph
import com.joker.kit.navigation.routes.MainRoutes
import kotlinx.coroutines.flow.collectLatest

/**
 * 应用导航宿主
 * 配置整个应用的导航图和动画
 *
 * @param navigator 导航管理器
 * @param modifier 修饰符
 * @author Joker.X
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavHost(
    navigator: AppNavigator,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    // 监听导航事件
    LaunchedEffect(navController) {
        navigator.navigationEvents.collectLatest { event ->
            //根据导航事件执行相应的页面跳转或导航操作
            navController.handleNavigationEvent(event)
        }
    }

    SharedTransitionLayout {
        NavHost(
            navController = navController,
            startDestination = MainRoutes.Main,
            modifier = modifier,
            // 页面进入动画
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            // 页面退出动画
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            // 返回时页面进入动画
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            },
            // 返回时页面退出动画
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            }
        ) {
            //主页面、演示功能、认证模块和用户模块。
            mainGraph(navController, this@SharedTransitionLayout)
            demoGraph(navController, this@SharedTransitionLayout)
            authGraph(navController, this@SharedTransitionLayout)
            userGraph(navController, this@SharedTransitionLayout)
            aboutMeGraph(navController, this@SharedTransitionLayout)
        }
    }
}
```

### `app/src/main/java/com/joker/kit/feature/main/navigation/MainGraph.kt`

```
package com.joker.kit.feature.main.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController

/**
 * 主模块导航图
 *
 * @param navController 导航控制器
 * @param sharedTransitionScope 共享转场作用域
 * @author Joker.X
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.mainGraph(
    navController: NavHostController,
    sharedTransitionScope: SharedTransitionScope
) {
    // 只调用页面级导航函数，不包含其他逻辑
     mainScreen(navController, sharedTransitionScope)
}
```

### `app/src/main/java/com/joker/kit/feature/main/navigation/MainNavigation.kt`

```
package com.joker.kit.feature.main.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.joker.kit.feature.main.view.MainRoute
import com.joker.kit.navigation.routes.MainRoutes

/**
 * 注册主页面路由
 *
 * @param navController NavHostController
 * @param sharedTransitionScope 共享转场作用域
 * @author Joker.X
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.mainScreen(
    navController: NavHostController,
    sharedTransitionScope: SharedTransitionScope
) {
    composable<MainRoutes.Main> {
        MainRoute(navController = navController)
    }
}
```

### `app/src/main/java/com/joker/kit/feature/main/view/MainScreen.kt`

```
package com.joker.kit.feature.main.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.joker.kit.core.designsystem.theme.AppTheme
import com.joker.kit.core.ui.component.text.AppText
import com.joker.kit.core.ui.component.text.TextSize
import com.joker.kit.feature.homepage.view.HomePageRoute
import com.joker.kit.feature.main.viewmodel.MainTab
import com.joker.kit.feature.main.viewmodel.MainUiState
import com.joker.kit.feature.main.viewmodel.MainViewModel

/**
 * 主页面路由
 *
 * @param viewModel 主页面 ViewModel
 * @author Joker.X
 */
@Composable
internal fun MainRoute(
    viewModel: MainViewModel = hiltViewModel(),
    navController: NavController
) {
    val uiState by viewModel.uiState.collectAsState()
    MainScreen(
        uiState = uiState,
        onTabSelected = viewModel::selectTab,
        onMineClick = viewModel::onMineClick,
        navController = navController
    )
}

/**
 * 主页面
 *
 * @param uiState UI 状态
 * @param onTabSelected Tab 切换回调
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen(
    uiState: MainUiState = MainUiState(),
    onTabSelected: (MainTab) -> Unit,
    onMineClick: () -> Unit = {},
    navController: NavController = NavController(LocalContext.current)
) {
    MainScreenContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onMineClick = onMineClick,
        navController = navController
    )
}

/**
 * 主页面内容视图，包含底部导航和横向 Pager
 *
 * @param uiState UI 状态
 * @param onTabSelected Tab 切换回调
 * @param navController 导航控制器
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun MainScreenContent(
    uiState: MainUiState,
    onTabSelected: (MainTab) -> Unit,
    onMineClick: () -> Unit,
    navController: NavController
) {
    val pagerState = rememberPagerState(pageCount = { MainTab.allTabs.size })
    val currentPage = pagerState.currentPage

    LaunchedEffect(uiState.currentTab) {
        val targetPage = uiState.currentTab.index
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    LaunchedEffect(currentPage) {
        val tab = MainTab.fromIndex(currentPage)
        if (tab != uiState.currentTab) {
            onTabSelected(tab)
        }
    }

    Scaffold(
        bottomBar = {
            MainBottomBar(
                tabs = MainTab.allTabs,
                currentTab = uiState.currentTab,
                onTabSelected = onTabSelected,
                onMineClick = onMineClick
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (MainTab.fromIndex(page)) {
                MainTab.Core -> CoreDemoRoute()
                MainTab.Navigation -> NavigationDemoRoute(
                    navController = navController
                )
                MainTab.HomePage -> HomePageRoute()
                MainTab.Statistics -> Unit
                MainTab.Find -> Unit
                MainTab.Mine -> Unit
            }
        }
    }
}

/**
 * 自定义纯文字底部导航栏
 *
 * @param tabs 底部栏 Tab 列表
 * @param currentTab 当前选中 Tab
 * @param onTabSelected Tab 选择回调
 * @author Joker.X
 */
@Composable
private fun MainBottomBar(
    tabs: List<MainTab>,
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onMineClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tabs.forEach { tab ->
            val selected = tab == currentTab
            AppText(
                text = tab.title,
                size = TextSize.BODY_MEDIUM,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        if (tab == MainTab.Mine) {
                            onMineClick()
                        } else {
                            onTabSelected(tab)
                        }
                    }
                    .padding(vertical = 10.dp)
            )
        }
    }
}

/**
 * 主页面界面浅色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
internal fun MainScreenPreview() {
    AppTheme {
        MainScreen(
            uiState = MainUiState(),
            onTabSelected = {},
            onMineClick = {},
        )
    }
}

/**
 * 主页面界面深色主题预览
 *
 * @author Joker.X
 */
@Preview(showBackground = true)
@Composable
internal fun MainScreenPreviewDark() {
    AppTheme(darkTheme = true) {
        MainScreen(
            uiState = MainUiState(),
            onTabSelected = {},
            onMineClick = {}
        )
    }
}
```

### `app/src/main/java/com/joker/kit/feature/main/viewmodel/MainViewModel.kt`

```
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
```

## 2. 导航相关

### `app/src/main/java/com/joker/kit/navigation/routes/HomePageRoutes.kt`

```
package com.joker.kit.navigation.routes

import kotlinx.serialization.Serializable


object HomePageRoutes {
    @Serializable
    data object HomePage
}
```

### `app/src/main/java/com/joker/kit/feature/homepage/navigation/HomePageNavigation.kt`

```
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
```

## 3. 首页 UI

### `app/src/main/java/com/joker/kit/feature/homepage/view/HomePageScreen.kt`

```
package com.joker.kit.feature.homepage.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.joker.kit.core.designsystem.theme.AppTheme
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.ui.component.scaffold.AppScaffold
import com.joker.kit.feature.bill.BillEditAction
import com.joker.kit.feature.bill.BillEditDialog
import com.joker.kit.feature.bill.Categories
import com.joker.kit.feature.bill.CategoryPickerDialog
import com.joker.kit.feature.bill.getEditableState
import com.joker.kit.feature.homepage.viewmodel.HomePageUiState
import com.joker.kit.feature.homepage.viewmodel.HomePageViewModel
import java.math.BigDecimal
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.launch

@Composable
internal fun HomePageRoute(
    viewModel: HomePageViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val totalOut by viewModel.totalOutAmount.collectAsState()
    val totalIn by viewModel.totalInAmount.collectAsState()
    val bills = viewModel.pagingBills.collectAsLazyPagingItems()

    HomePageScreen(
        uiState = uiState,
        totalOut = totalOut,
        totalIn = totalIn,
        bills = bills,
        isLoading = bills.loadState.refresh is LoadState.Loading,
        onTypeChanged = viewModel::onTypeChanged,
        onCategoryChanged = viewModel::onCategoryChanged,
        onSetRecentSevenDays = viewModel::setRecentSevenDays,
        onClearDateRange = viewModel::clearDateRange,
        onAddSampleBill = viewModel::addSampleBill,
        onDeleteBill = viewModel::deleteBill,
        onUpdateBill = viewModel::updateBillWithFeedback,
        loadCategoryGroups = viewModel::getAllCategoryGroups
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HomePageScreen(
    uiState: HomePageUiState = HomePageUiState(),
    totalOut: BigDecimal = BigDecimal.ZERO,
    totalIn: BigDecimal = BigDecimal.ZERO,
    bills: LazyPagingItems<Bill>? = null,
    isLoading: Boolean = false,
    onTypeChanged: (String?) -> Unit = {},
    onCategoryChanged: (String?) -> Unit = {},
    onSetRecentSevenDays: () -> Unit = {},
    onClearDateRange: () -> Unit = {},
    onAddSampleBill: () -> Unit = {},
    onDeleteBill: (Bill) -> Unit = {},
    onUpdateBill: (Bill) -> Unit = {},
    loadCategoryGroups: suspend () -> Categories = { Categories() }
) {
    AppScaffold(
        titleText = "首页",
        showBackIcon = false,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddSampleBill
            ) {
                Text("新增示例")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                totalOut = totalOut,
                totalIn = totalIn,
                activeUserName = uiState.activeUser?.username ?: "未登录"
            )
            FilterSection(
                selectedType = uiState.filters.type,
                selectedCategory = uiState.filters.category,
                categories = uiState.categories,
                onTypeChanged = onTypeChanged,
                onCategoryChanged = onCategoryChanged,
                onSetRecentSevenDays = onSetRecentSevenDays,
                onClearDateRange = onClearDateRange,
                loadCategoryGroups = loadCategoryGroups
            )
            BillList(
                bills = bills,
                isLoading = isLoading,
                onDeleteBill = onDeleteBill,
                onUpdateBill = onUpdateBill
            )
        }
    }
}

@Composable
private fun SummaryCard(
    totalOut: BigDecimal,
    totalIn: BigDecimal,
    activeUserName: String
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "当前账户：$activeUserName", style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "总支出", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "￥${"%.2f".format(totalOut)}",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "总收入", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = "￥${"%.2f".format(totalIn)}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSection(
    selectedType: String?,
    selectedCategory: String?,
    categories: List<String>,
    onTypeChanged: (String?) -> Unit,
    onCategoryChanged: (String?) -> Unit,
    onSetRecentSevenDays: () -> Unit,
    onClearDateRange: () -> Unit,
    loadCategoryGroups: suspend () -> Categories
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { onTypeChanged(null) },
                    label = { Text("全部") }
                )
                AssistChip(
                    onClick = { onTypeChanged(Bill.TYPE_OUT) },
                    label = { Text("支出") }
                )
                AssistChip(
                    onClick = { onTypeChanged(Bill.TYPE_IN) },
                    label = { Text("收入") }
                )
            }

            var expanded by rememberSaveable { mutableStateOf(false) }
            TextButton(onClick = { expanded = true }) {
                Text("类别筛选：${selectedCategory ?: "全部类别"}")
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("全部类别") },
                    onClick = {
                        onCategoryChanged(null)
                        expanded = false
                    }
                )
                categories.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(category) },
                        onClick = {
                            onCategoryChanged(category)
                            expanded = false
                        }
                    )
                }
            }

            var showCategoryDialog by rememberSaveable { mutableStateOf(false) }
            var categoryGroups by remember { mutableStateOf(Categories()) }
            val scope = rememberCoroutineScope()
            TextButton(onClick = {
                scope.launch {
                    categoryGroups = loadCategoryGroups()
                    showCategoryDialog = true
                }
            }) {
                Text("打开完整类别选择")
            }
            if (showCategoryDialog) {
                CategoryPickerDialog(
                    currentType = selectedType,
                    currentCategory = selectedCategory,
                    categories = categoryGroups,
                    onDismissRequest = { showCategoryDialog = false },
                    onSelected = { type, category ->
                        showCategoryDialog = false
                        onTypeChanged(type)
                        onCategoryChanged(category)
                    }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = onSetRecentSevenDays, label = { Text("最近7天") })
                AssistChip(onClick = onClearDateRange, label = { Text("清空日期") })
                Text(
                    text = "类型：${selectedType ?: "全部"}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }
        }
    }
}

@Composable
private fun BillList(
    bills: LazyPagingItems<Bill>?,
    isLoading: Boolean,
    onDeleteBill: (Bill) -> Unit,
    onUpdateBill: (Bill) -> Unit
) {
    val billCount = bills?.itemCount ?: 0
    when {
        isLoading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator()
            }
        }

        billCount == 0 -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("暂无账单，点击右下角“新增示例”创建一条记录")
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(billCount) { index ->
                    val bill = bills?.get(index) ?: return@items
                    BillItem(
                        bill = bill,
                        onDeleteBill = onDeleteBill,
                        onUpdateBill = onUpdateBill
                    )
                }
                if (bills?.loadState?.append is LoadState.Loading) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillItem(
    bill: Bill,
    onDeleteBill: (Bill) -> Unit,
    onUpdateBill: (Bill) -> Unit
) {
    var showEditDialog by rememberSaveable { mutableStateOf(false) }
    var editableState by remember(bill) { mutableStateOf(bill.getEditableState()) }

    if (showEditDialog) {
        BillEditDialog(
            billEditableState = editableState,
            billEditAction = BillEditAction.EDIT,
            onDismissRequest = { showEditDialog = false },
            onConfirm = {
                onUpdateBill(editableState.toBill())
                showEditDialog = false
            }
        )
    }

    val datetimeText = remember(bill.datetime) {
        bill.datetime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    }
    val amountPrefix = if (bill.type == Bill.TYPE_OUT) "-" else "+"
    val amountColor = if (bill.type == Bill.TYPE_OUT) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = bill.name.ifBlank { "未命名账单" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    editableState = bill.getEditableState()
                    showEditDialog = true
                }) {
                    Text("编辑")
                }
                Text(
                    text = "$amountPrefix${"%.2f".format(bill.amount)}",
                    color = amountColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "类别：${bill.category}${if (bill.transactionPartner.isBlank()) "" else " | ${bill.transactionPartner}"}",
                style = MaterialTheme.typography.bodySmall
            )
            if (bill.comment.isNotBlank()) {
                Text(text = "备注：${bill.comment}", style = MaterialTheme.typography.bodySmall)
            }
            Text(text = datetimeText, style = MaterialTheme.typography.labelSmall)
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            androidx.compose.material3.TextButton(
                onClick = { onDeleteBill(bill) },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("删除")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomePageScreenPreview() {
    AppTheme {
        HomePageScreen()
    }
}
```

### `app/src/main/java/com/joker/kit/feature/homepage/view/HomeFragment.kt`

```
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
```

### `app/src/main/java/com/joker/kit/feature/bill/Category.kt`

```
@file:OptIn(ExperimentalMaterial3Api::class)

package com.joker.kit.feature.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.joker.kit.core.model.entity.Bill

data class Categories(
    val outList: List<String> = emptyList(),
    val inList: List<String> = emptyList()
)

@Composable
fun CategoryPickerDialog(
    currentType: String? = null,
    currentCategory: String? = null,
    categories: Categories,
    nullCategoriesButtonText: String = "全部类别",
    onDismissRequest: () -> Unit,
    onSelected: (type: String?, category: String?) -> Unit,
    properties: DialogProperties = DialogProperties()
) {
    var selectedCategory by remember { mutableStateOf(currentCategory) }
    var type by remember { mutableStateOf(currentType) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
        confirmButton = {
            TextButton(
                onClick = { onSelected(type, selectedCategory) },
                enabled = selectedCategory != null && type != null
            ) { Text(text = "确定") }
        },
        dismissButton = {
            TextButton(onClick = { onSelected(null, null) }) {
                Text(text = nullCategoriesButtonText)
            }
        },
        title = { Text(text = "选择类别") },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .wrapContentSize()
                    .height(300.dp)
            ) {
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (categories.outList.isEmpty()) "支出（暂无数据）" else "支出",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                items(categories.outList) { item ->
                    CategoryItem(
                        category = item,
                        selected = type == Bill.TYPE_OUT && selectedCategory == item,
                        onSelected = {
                            type = Bill.TYPE_OUT
                            selectedCategory = it
                        }
                    )
                }
                item(span = { GridItemSpan(2) }) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (categories.inList.isEmpty()) "收入（暂无数据）" else "收入",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
                items(categories.inList) { item ->
                    CategoryItem(
                        category = item,
                        selected = type == Bill.TYPE_IN && selectedCategory == item,
                        onSelected = {
                            type = Bill.TYPE_IN
                            selectedCategory = it
                        }
                    )
                }
            }
        }
    )
}

@Composable
private fun CategoryItem(
    selected: Boolean,
    category: String,
    onSelected: (String) -> Unit
) {
    TextButton(
        onClick = {
            if (!selected) onSelected(category)
        },
        colors = if (selected) {
            ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onPrimary,
                containerColor = MaterialTheme.colorScheme.primary
            )
        } else {
            ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
        }
    ) {
        Text(
            text = category,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
private fun CategoryPickerDialogPreview() {
    CategoryPickerDialog(
        categories = Categories(
            outList = listOf("餐饮", "交通"),
            inList = listOf("工资", "奖金")
        ),
        onDismissRequest = {},
        onSelected = { _, _ -> }
    )
}
```

### `app/src/main/java/com/joker/kit/feature/bill/BillEditPage.kt`

```
@file:OptIn(ExperimentalMaterial3Api::class)

package com.joker.kit.feature.bill

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.joker.kit.core.model.entity.Bill
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

enum class BillEditAction {
    ADD, EDIT
}

class BillEditableState(
    val bill: Bill? = null,
    amount: String,
    comment: String,
    datetime: String,
    category: String,
    name: String,
    transactionPartner: String,
    type: String
) {
    var amount by mutableStateOf(amount)
    var comment by mutableStateOf(comment)
    var datetime by mutableStateOf(datetime)
    var category by mutableStateOf(category)
    var name by mutableStateOf(name)
    var transactionPartner by mutableStateOf(transactionPartner)
    var type by mutableStateOf(type)

    fun toBill(): Bill {
        val parsedDateTime = runCatching {
            LocalDateTime.parse(datetime, dateTimeFormatter)
        }.getOrElse { LocalDateTime.now() }
        val parsedAmount = amount.toBigDecimalOrNull() ?: 0.toBigDecimal()
        return (bill ?: Bill()).copy(
            amount = parsedAmount,
            comment = comment,
            datetime = parsedDateTime,
            date = parsedDateTime.toLocalDate(),
            category = category,
            transactionPartner = transactionPartner,
            name = name,
            type = type
        )
    }
}

fun Bill.getEditableState(): BillEditableState {
    return BillEditableState(
        bill = this,
        amount = amount.toString(),
        comment = comment,
        datetime = datetime.format(dateTimeFormatter),
        category = category,
        name = name,
        transactionPartner = transactionPartner,
        type = type
    )
}

@Composable
fun BillEditDialog(
    billEditableState: BillEditableState,
    billEditAction: BillEditAction,
    onDismissRequest: () -> Unit,
    properties: DialogProperties = DialogProperties(dismissOnClickOutside = false),
    onConfirm: () -> Unit,
    onConfirmText: String = if (billEditAction == BillEditAction.ADD) "添加" else "修改",
    moreButton: @Composable (RowScope.() -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest, properties = properties) {
        Surface(
            color = AlertDialogDefaults.containerColor,
            shape = AlertDialogDefaults.shape,
            modifier = Modifier.wrapContentSize()
        ) {
            Column {
                Text(
                    text = "账单",
                    modifier = Modifier.padding(24.dp)
                )
                BillEditPage(billEditableState)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    moreButton?.invoke(this)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismissRequest) { Text("取消") }
                    TextButton(onClick = onConfirm) { Text(onConfirmText) }
                }
            }
        }
    }
}

@Composable
fun BillEditPage(
    bill: BillEditableState,
    modifier: Modifier = Modifier
        .padding(horizontal = 24.dp)
        .verticalScroll(rememberScrollState())
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = bill.name,
            onValueChange = { bill.name = it },
            label = { Text("名称") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.transactionPartner,
            onValueChange = { bill.transactionPartner = it },
            label = { Text(if (bill.type == Bill.TYPE_OUT) "商户" else "来源") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.category,
            onValueChange = { bill.category = it },
            label = { Text("类别") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.amount,
            onValueChange = { bill.amount = it },
            label = { Text("金额") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.datetime,
            onValueChange = { bill.datetime = it },
            label = { Text("日期(yyyy-MM-dd HH:mm:ss)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.comment,
            onValueChange = { bill.comment = it },
            label = { Text("备注") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bill.type,
            onValueChange = { bill.type = it },
            label = { Text("类型(in/out)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
    }
}
```

## 4. 首页 ViewModel 与状态

### `app/src/main/java/com/joker/kit/feature/homepage/viewmodel/HomePageViewModel.kt`

```
package com.joker.kit.feature.homepage.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.joker.kit.core.base.viewmodel.BaseViewModel
import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.data.repository.BillUserRepository
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.entity.BillUser
import com.joker.kit.core.state.UserState
import com.joker.kit.core.util.toast.ToastUtils
import com.joker.kit.feature.bill.Categories
import com.joker.kit.navigation.AppNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomePageViewModel @Inject constructor(
    navigator: AppNavigator,
    userState: UserState,
    private val billRepository: BillRepository,
    private val billUserRepository: BillUserRepository
) : BaseViewModel(
    navigator = navigator,
    userState = userState
) {
    private val _uiState = MutableStateFlow(HomePageUiState())
    val uiState: StateFlow<HomePageUiState> = _uiState.asStateFlow()

    private val filters = uiState
        .map { it.filters }
        .distinctUntilChanged()

    val pagingBills: Flow<PagingData<Bill>> = filters
        .flatMapLatest { filter ->
            billRepository.getPagingData(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = filter.category,
                type = filter.type
            )
        }
        .cachedIn(viewModelScope)

    val totalOutAmount: StateFlow<BigDecimal> = filters
        .flatMapLatest { filter ->
            billRepository.getTotalAmountFlow(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = if (filter.type == Bill.TYPE_OUT || filter.type == null) filter.category else "__none__",
                type = Bill.TYPE_OUT
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BigDecimal.ZERO)

    val totalInAmount: StateFlow<BigDecimal> = filters
        .flatMapLatest { filter ->
            billRepository.getTotalAmountFlow(
                startDate = filter.startDate,
                endDate = filter.endDate,
                category = if (filter.type == Bill.TYPE_IN || filter.type == null) filter.category else "__none__",
                type = Bill.TYPE_IN
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BigDecimal.ZERO)

    init {
        refreshActiveUser()
        syncMaxDate()
        refreshCategories()
    }

    fun onTypeChanged(type: String?) {
        _uiState.value = _uiState.value.copy(
            filters = _uiState.value.filters.copy(type = type, category = null)
        )
        refreshCategories()
    }

    fun onCategoryChanged(category: String?) {
        _uiState.value = _uiState.value.copy(
            filters = _uiState.value.filters.copy(category = category)
        )
    }

    fun setRecentSevenDays() {
        val end = LocalDate.now()
        _uiState.value = _uiState.value.copy(
            filters = _uiState.value.filters.copy(
                startDate = end.minusDays(6),
                endDate = end
            )
        )
    }

    fun clearDateRange() {
        _uiState.value = _uiState.value.copy(
            filters = _uiState.value.filters.copy(
                startDate = null,
                endDate = LocalDate.now()
            )
        )
    }

    fun deleteBill(bill: Bill) {
        viewModelScope.launch {
            runCatching {
                billRepository.deleteBill(bill)
            }.onSuccess {
                ToastUtils.showSuccess("删除成功")
            }.onFailure {
                ToastUtils.showError("删除失败: ${it.message}")
            }
        }
    }

    suspend fun updateBill(bill: Bill): Int {
        return billRepository.updateBill(bill)
    }

    fun updateBillWithFeedback(bill: Bill) {
        viewModelScope.launch {
            runCatching {
                billRepository.updateBill(bill)
            }.onSuccess {
                ToastUtils.showSuccess("更新成功")
            }.onFailure {
                ToastUtils.showError("更新失败: ${it.message}")
            }
        }
    }

    suspend fun getAllCategoryGroups(): Categories {
        val outList = billRepository.getAllCategories(Bill.TYPE_OUT)
        val inList = billRepository.getAllCategories(Bill.TYPE_IN)
        return Categories(outList = outList, inList = inList)
    }

    fun addSampleBill() {
        viewModelScope.launch {
            val activeUser = billUserRepository.getOrCreateActiveUser()
            val now = LocalDate.now()
            val bill = Bill(
                username = activeUser.username,
                amount = BigDecimal("23.50"),
                comment = "示例账单",
                datetime = now.atStartOfDay(),
                date = now,
                category = "餐饮",
                transactionPartner = "演示商户",
                name = "午餐",
                type = Bill.TYPE_OUT,
                isSynced = null
            )
            runCatching {
                billRepository.insertBill(bill)
            }.onSuccess {
                ToastUtils.showSuccess("已新增示例账单")
            }.onFailure {
                ToastUtils.showError("新增失败: ${it.message}")
            }
            refreshActiveUser()
        }
    }

    private fun syncMaxDate() {
        viewModelScope.launch {
            val maxDate = billRepository.getMaxDate() ?: return@launch
            val current = _uiState.value.filters.endDate
            if (maxDate.isAfter(current)) {
                _uiState.value = _uiState.value.copy(
                    filters = _uiState.value.filters.copy(endDate = maxDate)
                )
            }
        }
    }

    private fun refreshCategories() {
        viewModelScope.launch {
            val currentType = _uiState.value.filters.type
            val categories = billRepository.getAllCategories(currentType)
            _uiState.value = _uiState.value.copy(categories = categories)
        }
    }

    private fun refreshActiveUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(activeUser = billUserRepository.getActiveUser())
        }
    }
}

data class HomeFilters(
    val startDate: LocalDate? = null,
    val endDate: LocalDate = LocalDate.now(),
    val category: String? = null,
    val type: String? = null
)

data class HomePageUiState(
    val filters: HomeFilters = HomeFilters(),
    val categories: List<String> = emptyList(),
    val activeUser: BillUser? = null
)
```

### `app/src/main/java/com/joker/kit/feature/homepage/viewmodel/HomeViewModel.kt`

```
package com.joker.kit.feature.homepage.viewmodel

/**
 * 兼容旧命名：HomeViewModel -> HomePageViewModel
 */
typealias HomeViewModel = HomePageViewModel
```

## 5. 首页数据来源

### `app/src/main/java/com/joker/kit/core/data/repository/BillRepository.kt`

```
package com.joker.kit.core.data.repository

import androidx.paging.PagingData
import com.joker.kit.core.model.entity.Bill
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

interface BillRepository {
    fun getPagingData(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null
    ): Flow<PagingData<Bill>>

    fun getAllId(): Flow<List<Int>>
    fun getAllFlow(): Flow<List<Bill>>
    fun getAllByDate(date: LocalDate): Flow<List<Bill>>
    fun getAllDateFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        limit: Int = 20
    ): Flow<List<LocalDate>>

    fun getTotalAmountFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): Flow<BigDecimal>

    suspend fun getAllCategories(type: String? = null): List<String>
    suspend fun insertBill(bill: Bill)
    suspend fun updateBill(bill: Bill): Int
    suspend fun replaceByUsername(username: String, bills: List<Bill>)
    suspend fun deleteBill(bill: Bill)
    suspend fun getMaxDate(): LocalDate?
}
```

### `app/src/main/java/com/joker/kit/core/data/repository/OfflineFirstBillRepository.kt`

```
package com.joker.kit.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.joker.kit.core.database.datasource.bill.BillLocalDataSource
import com.joker.kit.core.database.mapper.toEntity
import com.joker.kit.core.database.mapper.toModel
import com.joker.kit.core.model.entity.Bill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstBillRepository @Inject constructor(
    private val billLocalDataSource: BillLocalDataSource
) : BillRepository {

    override fun getPagingData(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String?
    ): Flow<PagingData<Bill>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 40,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                billLocalDataSource.getAllPaging(startDate, endDate, category, type)
            }
        ).flow
            .map { pagingData -> pagingData.map { it.toModel() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllId(): Flow<List<Int>> = billLocalDataSource.getAllId()

    override fun getAllFlow(): Flow<List<Bill>> {
        return billLocalDataSource.getAllFlow()
            .map { list -> list.map { it.toModel() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllByDate(date: LocalDate): Flow<List<Bill>> {
        return billLocalDataSource.getAllByDate(date)
            .map { list -> list.map { it.toModel() } }
            .flowOn(Dispatchers.IO)
    }

    override fun getAllDateFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        limit: Int
    ): Flow<List<LocalDate>> = billLocalDataSource.getAllDateFlow(startDate, endDate, category, limit)

    override fun getTotalAmountFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String
    ): Flow<BigDecimal> {
        return billLocalDataSource.getTotalAmountFlow(startDate, endDate, category, type)
            .map { it ?: BigDecimal.ZERO }
            .flowOn(Dispatchers.IO)
    }

    override suspend fun getAllCategories(type: String?): List<String> {
        return billLocalDataSource.getAllCategories(type)
    }

    override suspend fun insertBill(bill: Bill) {
        billLocalDataSource.insertBill(bill.toEntity())
    }

    override suspend fun updateBill(bill: Bill): Int = billLocalDataSource.update(bill.toEntity())

    override suspend fun replaceByUsername(username: String, bills: List<Bill>) {
        billLocalDataSource.replaceByUsername(
            username = username,
            bills = bills.map { it.toEntity() }
        )
    }

    override suspend fun deleteBill(bill: Bill) {
        billLocalDataSource.delete(bill.toEntity())
    }

    override suspend fun getMaxDate(): LocalDate? = billLocalDataSource.getMaxDate()
}
```

### `app/src/main/java/com/joker/kit/core/data/repository/BillUserRepository.kt`

```
package com.joker.kit.core.data.repository

import com.joker.kit.core.model.entity.BillUser
import kotlinx.coroutines.flow.Flow

interface BillUserRepository {
    suspend fun getActiveUser(): BillUser?
    fun observeActiveUser(): Flow<BillUser?>
    suspend fun getOrCreateActiveUser(defaultUsername: String = "local_guest"): BillUser
}
```

### `app/src/main/java/com/joker/kit/core/data/repository/OfflineFirstBillUserRepository.kt`

```
package com.joker.kit.core.data.repository

import com.joker.kit.core.database.datasource.bill.BillUserLocalDataSource
import com.joker.kit.core.database.mapper.toEntity
import com.joker.kit.core.database.mapper.toModel
import com.joker.kit.core.model.entity.BillUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstBillUserRepository @Inject constructor(
    private val billUserLocalDataSource: BillUserLocalDataSource
) : BillUserRepository {
    override suspend fun getActiveUser(): BillUser? {
        return billUserLocalDataSource.getActiveUser()?.toModel()
    }

    override fun observeActiveUser(): Flow<BillUser?> {
        return billUserLocalDataSource.getActiveUserFlow().map { it?.toModel() }
    }

    override suspend fun getOrCreateActiveUser(defaultUsername: String): BillUser {
        val active = getActiveUser()
        if (active != null) return active

        // 当前项目尚未接入完整登录账号体系，先提供本地兜底用户以保障账单查询链路可用。
        val created = BillUser(
            username = defaultUsername,
            nickname = "本地用户",
            avatar = "",
            isActive = true
        )
        billUserLocalDataSource.upsertUser(created.toEntity())
        return created
    }
}
```

### `app/src/main/java/com/joker/kit/core/data/di/BillRepositoryModule.kt`

```
package com.joker.kit.core.data.di

import com.joker.kit.core.data.repository.BillRepository
import com.joker.kit.core.data.repository.BillUserRepository
import com.joker.kit.core.data.repository.OfflineFirstBillRepository
import com.joker.kit.core.data.repository.OfflineFirstBillUserRepository
import com.joker.kit.core.database.datasource.bill.BillLocalDataSource
import com.joker.kit.core.database.datasource.bill.BillUserLocalDataSource
import com.joker.kit.core.database.datasource.bill.RoomBillLocalDataSource
import com.joker.kit.core.database.datasource.bill.RoomBillUserLocalDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBillLocalDataSource(
        impl: RoomBillLocalDataSource
    ): BillLocalDataSource

    @Binds
    @Singleton
    abstract fun bindBillUserLocalDataSource(
        impl: RoomBillUserLocalDataSource
    ): BillUserLocalDataSource

    @Binds
    @Singleton
    abstract fun bindBillRepository(
        impl: OfflineFirstBillRepository
    ): BillRepository

    @Binds
    @Singleton
    abstract fun bindBillUserRepository(
        impl: OfflineFirstBillUserRepository
    ): BillUserRepository
}
```

### `app/src/main/java/com/joker/kit/core/database/datasource/bill/BillLocalDataSource.kt`

```
package com.joker.kit.core.database.datasource.bill

import androidx.paging.PagingSource
import com.joker.kit.core.database.entity.BillEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

interface BillLocalDataSource {
    fun getAllPaging(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null
    ): PagingSource<Int, BillEntity>

    fun getAllId(): Flow<List<Int>>
    fun getAllFlow(): Flow<List<BillEntity>>
    fun getAllByDate(date: LocalDate): Flow<List<BillEntity>>
    fun getAllDateFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        limit: Int = 20
    ): Flow<List<LocalDate>>

    fun getTotalAmountFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): Flow<BigDecimal?>

    suspend fun getAllCategories(type: String? = null): List<String>

    suspend fun getMaxDate(): LocalDate?
    suspend fun replaceByUsername(username: String, bills: List<BillEntity>)
    suspend fun insertBill(bill: BillEntity)
    suspend fun update(bill: BillEntity): Int
    suspend fun delete(bill: BillEntity): Int
}
```

### `app/src/main/java/com/joker/kit/core/database/datasource/bill/RoomBillLocalDataSource.kt`

```
package com.joker.kit.core.database.datasource.bill

import androidx.paging.PagingSource
import com.joker.kit.core.database.dao.BillDao
import com.joker.kit.core.database.entity.BillEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBillLocalDataSource @Inject constructor(
    private val billDao: BillDao
) : BillLocalDataSource {
    override fun getAllPaging(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String?
    ): PagingSource<Int, BillEntity> = billDao.getAllPaging(startDate, endDate, category, type)

    override fun getAllId(): Flow<List<Int>> = billDao.getAllId()

    override fun getAllFlow(): Flow<List<BillEntity>> = billDao.getAllFlow()

    override fun getAllByDate(date: LocalDate): Flow<List<BillEntity>> = billDao.getAllByDate(date)

    override fun getAllDateFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        limit: Int
    ): Flow<List<LocalDate>> = billDao.getAllDateFlow(startDate, endDate, category, limit)

    override fun getTotalAmountFlow(
        startDate: LocalDate?,
        endDate: LocalDate?,
        category: String?,
        type: String
    ): Flow<BigDecimal?> = billDao.getTotalAmountFlow(startDate, endDate, category, type)

    override suspend fun getAllCategories(type: String?): List<String> = billDao.getAllCategories(type)

    override suspend fun getMaxDate(): LocalDate? = billDao.getMaxDate()

    override suspend fun replaceByUsername(username: String, bills: List<BillEntity>) {
        billDao.deleteOld(username)
        billDao.insertAll(bills)
    }

    override suspend fun insertBill(bill: BillEntity) {
        billDao.insert(bill)
    }

    override suspend fun update(bill: BillEntity): Int = billDao.update(bill)

    override suspend fun delete(bill: BillEntity): Int = billDao.delete(bill)
}
```

### `app/src/main/java/com/joker/kit/core/database/datasource/bill/BillUserLocalDataSource.kt`

```
package com.joker.kit.core.database.datasource.bill

import com.joker.kit.core.database.entity.BillUserEntity
import kotlinx.coroutines.flow.Flow

interface BillUserLocalDataSource {
    suspend fun getActiveUser(): BillUserEntity?
    fun getActiveUserFlow(): Flow<BillUserEntity?>
    suspend fun upsertUser(user: BillUserEntity)
    suspend fun logoutAll(): Int
}
```

### `app/src/main/java/com/joker/kit/core/database/datasource/bill/RoomBillUserLocalDataSource.kt`

```
package com.joker.kit.core.database.datasource.bill

import com.joker.kit.core.database.dao.BillUserDao
import com.joker.kit.core.database.entity.BillUserEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomBillUserLocalDataSource @Inject constructor(
    private val billUserDao: BillUserDao
) : BillUserLocalDataSource {
    override suspend fun getActiveUser(): BillUserEntity? = billUserDao.getActive()

    override fun getActiveUserFlow(): Flow<BillUserEntity?> = billUserDao.getActiveFlow()

    override suspend fun upsertUser(user: BillUserEntity) {
        billUserDao.insert(user)
    }

    override suspend fun logoutAll(): Int = billUserDao.logoutAll()
}
```

### `app/src/main/java/com/joker/kit/core/database/dao/BillDao.kt`

```
package com.joker.kit.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.joker.kit.core.database.entity.BillEntity
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

@Dao
interface BillDao {

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL"
    )
    suspend fun getAll(): List<BillEntity>

    @Query(
        "SELECT bills.local_id FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL"
    )
    fun getAllId(): Flow<List<Int>>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL"
    )
    fun getAllFlow(): Flow<List<BillEntity>>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND (:type IS NULL OR bills.type = :type) " +
            "AND bills.deleted_at IS NULL " +
            "ORDER BY bills.datetime DESC"
    )
    fun getAllPaging(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null
    ): PagingSource<Int, BillEntity>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL " +
            "ORDER BY bills.datetime DESC LIMIT :limit"
    )
    suspend fun getRecent(limit: Int): List<BillEntity>

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL " +
            "ORDER BY bills.datetime DESC LIMIT :limit"
    )
    fun getRecentFlow(limit: Int): Flow<List<BillEntity>>

    @Query("DELETE FROM bills WHERE username = :username AND (is_synced = 1 OR is_synced IS NULL)")
    suspend fun deleteOld(username: String): Int

    @Query(
        "SELECT DISTINCT bills.date FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC"
    )
    fun getAllDate(): PagingSource<Int, LocalDate>

    @Query(
        "SELECT DISTINCT bills.category FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:type IS NULL OR bills.type = :type) " +
            "AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC"
    )
    suspend fun getAllCategories(type: String? = null): List<String>

    @Query(
        "SELECT DISTINCT bills.date FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC LIMIT :limit"
    )
    fun getAllDateFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        limit: Int = 20
    ): Flow<List<LocalDate>>

    @Query(
        "SELECT DISTINCT bills.category FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND type = :type AND bills.deleted_at IS NULL ORDER BY bills.datetime DESC"
    )
    suspend fun getAllCategory(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        type: String
    ): List<String>

    @Query(
        "SELECT SUM(bills.amount) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND type = :type AND bills.deleted_at IS NULL"
    )
    fun getTotalAmountFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): Flow<BigDecimal?>

    @Query(
        "SELECT Count(bills.local_id) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date <= :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND (:type IS NULL OR bills.type = :type) " +
            "AND bills.deleted_at IS NULL"
    )
    fun countBillFlow(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String? = null
    ): Flow<Int>

    @Query(
        "SELECT SUM(bills.amount) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 " +
            "AND (:startDate IS NULL OR bills.date >= :startDate) " +
            "AND (:endDate IS NULL OR bills.date < :endDate) " +
            "AND (:category IS NULL OR bills.category = :category) " +
            "AND type = :type AND bills.deleted_at IS NULL"
    )
    suspend fun getTotalAmount(
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        category: String? = null,
        type: String
    ): BigDecimal?

    @Query(
        "SELECT MAX(bills.date) FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE users.is_active = 1 AND bills.deleted_at IS NULL ORDER BY bills.date DESC LIMIT 1"
    )
    suspend fun getMaxDate(): LocalDate?

    @Query(
        "SELECT bills.* FROM bills INNER JOIN users ON bills.username = users.username " +
            "WHERE bills.date = :date AND users.is_active = 1 " +
            "AND bills.deleted_at IS NULL ORDER BY bills.date DESC"
    )
    fun getAllByDate(date: LocalDate): Flow<List<BillEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(bills: List<BillEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bill: BillEntity)

    @Delete
    suspend fun delete(bill: BillEntity): Int

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(bill: BillEntity): Int
}
```

### `app/src/main/java/com/joker/kit/core/database/dao/BillUserDao.kt`

```
package com.joker.kit.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.joker.kit.core.database.entity.BillUserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BillUserDao {

    @Query("SELECT * FROM users")
    suspend fun getAll(): List<BillUserEntity>

    @Query("SELECT * FROM users WHERE is_active = 1 LIMIT 1")
    suspend fun getActive(): BillUserEntity?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getByName(username: String): BillUserEntity?

    @Query("UPDATE users SET is_active = 0 WHERE is_active = 1")
    suspend fun logoutAll(): Int

    @Query("SELECT * FROM users WHERE is_active = 1 LIMIT 1")
    fun getActiveFlow(): Flow<BillUserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg users: BillUserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: BillUserEntity)

    @Delete
    suspend fun delete(user: BillUserEntity)
}
```

### `app/src/main/java/com/joker/kit/core/database/entity/BillEntity.kt`

```
package com.joker.kit.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(
    tableName = "bills",
    indices = [
        Index(value = ["username", "cloud_id"]),
        Index(value = ["third_party_id"], unique = true)
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "local_id")
    val localId: Int = 0,
    @ColumnInfo(name = "cloud_id")
    val cloudId: Long = 0,
    @ColumnInfo(name = "third_party_id")
    val thirdPartyId: String? = "",
    val username: String = "",
    val amount: BigDecimal,
    val comment: String,
    val datetime: LocalDateTime,
    val date: LocalDate,
    val category: String,
    @ColumnInfo(name = "transaction_partner")
    val transactionPartner: String = "",
    val name: String = "",
    val type: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: LocalDateTime? = LocalDateTime.now(),
    @ColumnInfo(name = "updated_at")
    val updatedAt: LocalDateTime? = LocalDateTime.now(),
    @ColumnInfo(name = "deleted_at")
    val deletedAt: LocalDateTime? = null,
    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean? = null,
    @ColumnInfo(name = "images_comment")
    val imagesComment: List<String>? = null
)
```

### `app/src/main/java/com/joker/kit/core/database/entity/BillUserEntity.kt`

```
package com.joker.kit.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["username", "is_active"])
    ]
)
data class BillUserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val username: String,
    val nickname: String,
    val avatar: String,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean
)
```

### `app/src/main/java/com/joker/kit/core/database/mapper/BillMapper.kt`

```
package com.joker.kit.core.database.mapper

import com.joker.kit.core.database.entity.BillEntity
import com.joker.kit.core.database.entity.BillUserEntity
import com.joker.kit.core.model.entity.Bill
import com.joker.kit.core.model.entity.BillUser

fun BillEntity.toModel(): Bill = Bill(
    localId = localId,
    cloudId = cloudId,
    thirdPartyId = thirdPartyId,
    username = username,
    amount = amount,
    comment = comment,
    datetime = datetime,
    date = date,
    category = category,
    transactionPartner = transactionPartner,
    name = name,
    type = type,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    isSynced = isSynced,
    imagesComment = imagesComment
)

fun Bill.toEntity(): BillEntity = BillEntity(
    localId = localId,
    cloudId = cloudId,
    thirdPartyId = thirdPartyId,
    username = username,
    amount = amount,
    comment = comment,
    datetime = datetime,
    date = date,
    category = category,
    transactionPartner = transactionPartner,
    name = name,
    type = type,
    createdAt = createdAt,
    updatedAt = updatedAt,
    deletedAt = deletedAt,
    isSynced = isSynced,
    imagesComment = imagesComment
)

fun BillUserEntity.toModel(): BillUser = BillUser(
    id = id,
    username = username,
    nickname = nickname,
    avatar = avatar,
    isActive = isActive
)

fun BillUser.toEntity(): BillUserEntity = BillUserEntity(
    id = id,
    username = username,
    nickname = nickname,
    avatar = avatar,
    isActive = isActive
)
```

### `app/src/main/java/com/joker/kit/core/model/entity/Bill.kt`

```
package com.joker.kit.core.model.entity

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 账单领域模型
 */
data class Bill(
    val localId: Int = 0,
    val cloudId: Long = 0,
    val thirdPartyId: String? = "",
    val username: String = "",
    val amount: BigDecimal = BigDecimal.ZERO,
    val comment: String = "",
    val datetime: LocalDateTime = LocalDateTime.now(),
    val date: LocalDate = LocalDate.now(),
    val category: String = "",
    val transactionPartner: String = "",
    val name: String = "",
    val type: String = "",
    val createdAt: LocalDateTime? = LocalDateTime.now(),
    val updatedAt: LocalDateTime? = LocalDateTime.now(),
    val deletedAt: LocalDateTime? = null,
    val isSynced: Boolean? = null,
    val imagesComment: List<String>? = null
) {
    companion object {
        const val TYPE_IN = "in"
        const val TYPE_OUT = "out"
    }
}
```

### `app/src/main/java/com/joker/kit/core/model/entity/BillUser.kt`

```
package com.joker.kit.core.model.entity

/**
 * 账单模块本地用户模型
 */
data class BillUser(
    val id: Int = 0,
    val username: String,
    val nickname: String,
    val avatar: String,
    val isActive: Boolean
)
```

## 6. 首页依赖的公共组件 / 工具类 / 主题配置

### `app/src/main/java/com/joker/kit/core/ui/component/scaffold/AppScaffold.kt`

```
package com.joker.kit.core.ui.component.scaffold

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.joker.kit.core.ui.component.appbar.CenterTopAppBar
import com.joker.kit.core.ui.component.appbar.LargeTopAppBar

/**
 * 应用通用Scaffold组件
 *
 * 该组件封装了Material3 Scaffold，使用CenterTopAppBar作为顶部应用栏，
 * 提供了一个统一的页面框架结构，简化常见页面布局的创建。
 * 默认情况下，它会自动处理因顶部和底部栏产生的安全区域padding。
 *
 * @param modifier 应用于Scaffold的修饰符
 * @param title 顶部应用栏标题的资源ID，如果为null则不显示标题
 * @param titleText 顶部应用栏标题的字符串，如果为null则不显示标题
 * @param topBarColors 顶部应用栏的颜色配置
 * @param topBarActions 顶部应用栏右侧的操作按钮区域
 * @param showBackIcon 是否显示返回按钮，默认为true
 * @param onBackClick 点击返回按钮时的回调函数
 * @param snackbarHostState Snackbar宿主状态
 * @param backgroundColor 页面背景颜色，默认为 MaterialTheme 的 surface 颜色
 * @param bottomBar 底部导航栏的内容，默认为null
 * @param floatingActionButton 浮动操作按钮的内容，默认为null
 * @param topBar 自定义顶部应用栏，如果提供则优先使用此应用栏
 * @param useLargeTopBar 是否使用大标题样式的顶部应用栏，如果为true则会自动启用滚动行为
 * @param largeTopBarExpandedBackgroundColor 大标题应用栏展开状态下的背景色，仅在useLargeTopBar为true时生效
 * @param largeTopBarCollapsedBackgroundColor 大标题应用栏收起状态下的背景色，仅在useLargeTopBar为true时生效
 * @param contentShouldConsumePadding 是否由内容区域(content)来消费padding。默认为false，即Scaffold的根Box会消费padding。
 *                                    如果设为true，根Box将不应用padding，而是由content自行处理。
 * @param content 页面主体内容，接收PaddingValues参数以适应顶部应用栏的空间
 * @author Joker.X
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    modifier: Modifier = Modifier,
    title: Int? = null,
    titleText: String? = null,
    topBarColors: TopAppBarColors = TopAppBarDefaults.topAppBarColors(),
    topBarActions: @Composable (RowScope.() -> Unit) = {},
    showBackIcon: Boolean = true,
    onBackClick: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    topBar: @Composable (() -> Unit)? = null,
    useLargeTopBar: Boolean = false,
    largeTopBarExpandedBackgroundColor: Color = MaterialTheme.colorScheme.background,
    largeTopBarCollapsedBackgroundColor: Color = MaterialTheme.colorScheme.background,
    contentShouldConsumePadding: Boolean = false, // New parameter
    content: @Composable (PaddingValues) -> Unit
) {
    val scrollBehavior = if (useLargeTopBar) {
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    } else null

    val finalModifier = if (scrollBehavior != null) {
        modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    } else modifier

    Scaffold(
        topBar = {
            if (topBar != null) {
                topBar()
            } else if (useLargeTopBar) {
                LargeTopAppBar(
                    title = title,
                    titleText = titleText,
                    actions = topBarActions,
                    onBackClick = onBackClick,
                    showBackIcon = showBackIcon,
                    scrollBehavior = scrollBehavior,
                    expandedBackgroundColor = largeTopBarExpandedBackgroundColor,
                    collapsedBackgroundColor = largeTopBarCollapsedBackgroundColor
                )
            } else {
                CenterTopAppBar(
                    title = title,
                    titleText = titleText,
                    colors = topBarColors,
                    actions = topBarActions,
                    onBackClick = onBackClick,
                    showBackIcon = showBackIcon
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        modifier = finalModifier,
        content = { paddingValues ->
            val boxModifier = if (contentShouldConsumePadding) {
                Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
            } else {
                Modifier
                    .fillMaxSize()
                    .background(backgroundColor)
                    .padding(paddingValues)
            }
            Box(
                modifier = boxModifier
            ) {
                content(paddingValues)
            }
        }
    )
}
```

### `app/src/main/java/com/joker/kit/core/designsystem/theme/Theme.kt`

```
package com.joker.kit.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * 深色主题配色方案
 * 定义MaterialTheme中深色模式下的各种颜色
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = TextWhite,
    primaryContainer = PrimaryDark,
    onPrimaryContainer = TextWhite,
    inversePrimary = PrimaryLight,
    secondary = ColorPurpleDark,
    onSecondary = TextWhite,
    secondaryContainer = ColorPurpleDark,
    onSecondaryContainer = TextWhite,
    tertiary = ColorSuccessDark,
    onTertiary = TextWhite,
    tertiaryContainer = ColorSuccessDark,
    onTertiaryContainer = TextWhite,
    background = BgGreyDark,
    onBackground = TextPrimaryDark,
    surface = BgWhiteDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = BgContentDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceTint = PrimaryDark,
    inverseSurface = BgGreyLight,
    inverseOnSurface = TextPrimaryLight,
    error = ColorDangerDark,
    onError = TextWhite,
    errorContainer = BgRedDark,
    onErrorContainer = ColorDangerDark,
    outline = BorderDark,
    outlineVariant = BorderDark,
    scrim = MaskDark,
    surfaceBright = BgWhiteDark,
    surfaceContainer = BgWhiteDark,
    surfaceContainerHigh = BgWhiteDark,
    surfaceContainerHighest = BgWhiteDark,
    surfaceContainerLow = BgContentDark,
    surfaceContainerLowest = BgGreyDark,
    surfaceDim = BgGreyDark,
    primaryFixed = PrimaryDark,
    primaryFixedDim = PrimaryDark,
    onPrimaryFixed = TextWhite,
    onPrimaryFixedVariant = TextWhite,
    secondaryFixed = ColorPurpleDark,
    secondaryFixedDim = ColorPurpleDark,
    onSecondaryFixed = TextWhite,
    onSecondaryFixedVariant = TextWhite,
    tertiaryFixed = ColorSuccessDark,
    tertiaryFixedDim = ColorSuccessDark,
    onTertiaryFixed = TextWhite,
    onTertiaryFixedVariant = TextWhite
)

/**
 * 浅色主题配色方案
 * 定义MaterialTheme中浅色模式下的各种颜色
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = TextWhite,
    primaryContainer = PrimaryLight,
    onPrimaryContainer = TextWhite,
    inversePrimary = PrimaryDark,
    secondary = ColorPurple,
    onSecondary = TextWhite,
    secondaryContainer = ColorPurple,
    onSecondaryContainer = TextWhite,
    tertiary = ColorSuccess,
    onTertiary = TextWhite,
    tertiaryContainer = ColorSuccess,
    onTertiaryContainer = TextWhite,
    background = BgGreyLight,
    onBackground = TextPrimaryLight,
    surface = BgWhiteLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = BgContentLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceTint = PrimaryLight,
    inverseSurface = BgGreyDark,
    inverseOnSurface = TextPrimaryDark,
    error = ColorDanger,
    onError = TextWhite,
    errorContainer = BgRedLight,
    onErrorContainer = ColorDanger,
    outline = BorderLight,
    outlineVariant = BorderLight,
    scrim = MaskLight,
    surfaceBright = BgWhiteLight,
    surfaceContainer = BgWhiteLight,
    surfaceContainerHigh = BgWhiteLight,
    surfaceContainerHighest = BgWhiteLight,
    surfaceContainerLow = BgContentLight,
    surfaceContainerLowest = BgGreyLight,
    surfaceDim = BgGreyLight,
    primaryFixed = PrimaryLight,
    primaryFixedDim = PrimaryLight,
    onPrimaryFixed = TextWhite,
    onPrimaryFixedVariant = TextWhite,
    secondaryFixed = ColorPurple,
    secondaryFixedDim = ColorPurple,
    onSecondaryFixed = TextWhite,
    onSecondaryFixedVariant = TextWhite,
    tertiaryFixed = ColorSuccess,
    tertiaryFixedDim = ColorSuccess,
    onTertiaryFixed = TextWhite,
    onTertiaryFixedVariant = TextWhite
)

/**
 * 应用主题 Composable 函数
 * 根据系统设置决定使用深色或浅色主题，并应用所有设计系统元素
 *
 * @param darkTheme 是否使用深色主题，默认跟随系统设置
 * @param dynamicColor 是否使用动态颜色（Android 12+特性），默认关闭
 * @param content 需要应用主题的内容
 * @author Joker.X
 */
@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
```

### `app/src/main/java/com/joker/kit/core/util/toast/ToastUtils.kt`

```
package com.joker.kit.core.util.toast

import android.app.Application
import android.content.Context
import androidx.annotation.StringRes
import com.hjq.toast.ToastParams
import com.hjq.toast.Toaster
import com.hjq.toast.style.BlackToastStyle
import com.hjq.toast.style.CustomToastStyle
import com.hjq.toast.style.WhiteToastStyle
import com.joker.kit.R

/**
 * Toast 工具类，基于 Toaster 框架封装
 * 提供基本的 Toast 显示和特定样式（成功、失败、警告）
 *
 * @author Joker.X
 */
object ToastUtils {

    /**
     * 是否为深色主题
     */
    private var isDarkMode = false

    /**
     * 初始化 Toast，应在 Application 中调用
     * 用法示例：ToastUtils.init(application, isDarkTheme)
     *
     * @param application Application 对象
     * @param isDarkTheme 是否为深色主题，用于选择默认样式
     * @author Joker.X
     */
    fun init(application: Application, isDarkTheme: Boolean = false) {
        // 保存当前主题模式
        isDarkMode = isDarkTheme

        // 根据主题选择默认样式
        val style = if (isDarkTheme) WhiteToastStyle() else BlackToastStyle()
        Toaster.init(application, style)
    }

    /**
     * 设置为黑色样式
     * 用法示例：ToastUtils.setBlackStyle()
     *
     * @author Joker.X
     */
    fun setBlackStyle() {
        isDarkMode = false
        Toaster.setStyle(BlackToastStyle())
    }

    /**
     * 设置为白色样式
     * 用法示例：ToastUtils.setWhiteStyle()
     *
     * @author Joker.X
     */
    fun setWhiteStyle() {
        isDarkMode = true
        Toaster.setStyle(WhiteToastStyle())
    }

    /**
     * 显示普通 Toast
     * 用法示例：ToastUtils.show("这是普通提示")
     *
     * @param text 文本内容
     * @author Joker.X
     */
    fun show(text: CharSequence) {
        Toaster.show(text)
    }

    /**
     * 显示普通 Toast（资源ID）
     * 用法示例：ToastUtils.show(R.string.message)
     *
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun show(@StringRes resId: Int) {
        Toaster.show(resId)
    }

    /**
     * 显示成功样式的 Toast
     * 用法示例：ToastUtils.showSuccess("操作成功")
     *
     * @param text 文本内容
     * @author Joker.X
     */
    fun showSuccess(text: CharSequence) {
        val params = ToastParams()
        params.text = text
        params.style = CustomToastStyle(R.layout.toast_success)
        Toaster.show(params)
    }

    /**
     * 显示成功样式的 Toast（资源ID）
     * 用法示例：ToastUtils.showSuccess(context, R.string.success_message)
     *
     * @param context 上下文
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showSuccess(context: Context, @StringRes resId: Int) {
        val text = context.getString(resId)
        showSuccess(text)
    }

    /**
     * 显示成功样式的 Toast（资源ID），不需要传递上下文
     * 注意：此方法仅适用于Toast已经初始化之后使用
     * 用法示例：ToastUtils.showSuccess(R.string.success_message)
     *
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showSuccess(@StringRes resId: Int) {
        // 保存当前样式
        val currentStyle = if (isDarkMode) WhiteToastStyle() else BlackToastStyle()

        // 设置成功样式
        Toaster.setStyle(CustomToastStyle(R.layout.toast_success))
        Toaster.show(resId)

        // 恢复默认样式
        Toaster.setStyle(currentStyle)
    }

    /**
     * 显示失败样式的 Toast
     * 用法示例：ToastUtils.showError("操作失败")
     *
     * @param text 文本内容
     * @author Joker.X
     */
    fun showError(text: CharSequence) {
        val params = ToastParams()
        params.text = text
        params.style = CustomToastStyle(R.layout.toast_error)
        Toaster.show(params)
    }

    /**
     * 显示失败样式的 Toast（资源ID）
     * 用法示例：ToastUtils.showError(context, R.string.error_message)
     *
     * @param context 上下文
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showError(context: Context, @StringRes resId: Int) {
        val text = context.getString(resId)
        showError(text)
    }

    /**
     * 显示失败样式的 Toast（资源ID），不需要传递上下文
     * 注意：此方法仅适用于Toast已经初始化之后使用
     * 用法示例：ToastUtils.showError(R.string.error_message)
     *
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showError(@StringRes resId: Int) {
        // 保存当前样式
        val currentStyle = if (isDarkMode) WhiteToastStyle() else BlackToastStyle()

        // 设置错误样式
        Toaster.setStyle(CustomToastStyle(R.layout.toast_error))
        Toaster.show(resId)

        // 恢复默认样式
        Toaster.setStyle(currentStyle)
    }

    /**
     * 显示警告样式的 Toast
     * 用法示例：ToastUtils.showWarning("请注意")
     *
     * @param text 文本内容
     * @author Joker.X
     */
    fun showWarning(text: CharSequence) {
        val params = ToastParams()
        params.text = text
        params.style = CustomToastStyle(R.layout.toast_warn)
        Toaster.show(params)
    }

    /**
     * 显示警告样式的 Toast（资源ID）
     * 用法示例：ToastUtils.showWarning(context, R.string.warning_message)
     *
     * @param context 上下文
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showWarning(context: Context, @StringRes resId: Int) {
        val text = context.getString(resId)
        showWarning(text)
    }

    /**
     * 显示警告样式的 Toast（资源ID），不需要传递上下文
     * 注意：此方法仅适用于Toast已经初始化之后使用
     * 用法示例：ToastUtils.showWarning(R.string.warning_message)
     *
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showWarning(@StringRes resId: Int) {
        // 保存当前样式
        val currentStyle = if (isDarkMode) WhiteToastStyle() else BlackToastStyle()

        // 设置警告样式
        Toaster.setStyle(CustomToastStyle(R.layout.toast_warn))
        Toaster.show(resId)

        // 恢复默认样式
        Toaster.setStyle(currentStyle)
    }

    /**
     * 显示短时间Toast
     * 用法示例：ToastUtils.showShort("这是短时间提示")
     *
     * @param text 文本内容
     * @author Joker.X
     */
    fun showShort(text: CharSequence) {
        Toaster.showShort(text)
    }

    /**
     * 显示短时间Toast（资源ID）
     * 用法示例：ToastUtils.showShort(R.string.short_message)
     *
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showShort(@StringRes resId: Int) {
        Toaster.showShort(resId)
    }

    /**
     * 显示长时间Toast
     * 用法示例：ToastUtils.showLong("这是长时间提示")
     *
     * @param text 文本内容
     * @author Joker.X
     */
    fun showLong(text: CharSequence) {
        Toaster.showLong(text)
    }

    /**
     * 显示长时间Toast（资源ID）
     * 用法示例：ToastUtils.showLong(R.string.long_message)
     *
     * @param resId 字符串资源ID
     * @author Joker.X
     */
    fun showLong(@StringRes resId: Int) {
        Toaster.showLong(resId)
    }

    /**
     * 延迟显示Toast
     * 用法示例：ToastUtils.delayedShow("这是延迟显示的提示", 2000)
     *
     * @param text 文本内容
     * @param delayMillis 延迟时间，单位毫秒
     * @author Joker.X
     */
    fun delayedShow(text: CharSequence, delayMillis: Long) {
        Toaster.delayedShow(text, delayMillis)
    }

    /**
     * 延迟显示Toast（资源ID）
     * 用法示例：ToastUtils.delayedShow(R.string.delayed_message, 2000)
     *
     * @param resId 字符串资源ID
     * @param delayMillis 延迟时间，单位毫秒
     * @author Joker.X
     */
    fun delayedShow(@StringRes resId: Int, delayMillis: Long) {
        Toaster.delayedShow(resId, delayMillis)
    }

    /**
     * 取消Toast显示
     * 用法示例：ToastUtils.cancel()
     *
     * @author Joker.X
     */
    fun cancel() {
        Toaster.cancel()
    }
}
```

### `app/src/main/java/com/joker/kit/core/database/AppDatabase.kt`

```
package com.joker.kit.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.joker.kit.core.database.converter.BigDecimalConverter
import com.joker.kit.core.database.converter.LocalDateConverter
import com.joker.kit.core.database.converter.LocalDateTimeConverter
import com.joker.kit.core.database.converter.StringListConverter
import com.joker.kit.core.database.dao.BillDao
import com.joker.kit.core.database.dao.BillUserDao
import com.joker.kit.core.database.dao.DemoDao
import com.joker.kit.core.database.entity.BillEntity
import com.joker.kit.core.database.entity.BillUserEntity
import com.joker.kit.core.database.entity.DemoEntity

/**
 * 应用数据库，仅保留一张 Demo 表用于演示 Room 的基本 CRUD
 *
 * @author Joker.X
 */
@Database(
    entities = [
        DemoEntity::class,
        BillEntity::class,
        BillUserEntity::class
    ],
    version = 3,
    exportSchema = true
)
@TypeConverters(
    LocalDateTimeConverter::class,
    LocalDateConverter::class,
    BigDecimalConverter::class,
    StringListConverter::class
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Demo DAO：用于演示最基础的数据库操作
     *
     * @return DemoDao
     * @author Joker.X
     */
    abstract fun demoDao(): DemoDao
    abstract fun billDao(): BillDao
    abstract fun billUserDao(): BillUserDao

    companion object {
        const val DATABASE_NAME = "app-database"

        /**
         * 从 V2 升级到 V3：
         * 1) 新增 users 表
         * 2) 新增 bills 表及索引
         *
         * 使用手写 Migration 可绕过 AutoMigration 对历史 schema(json) 的强依赖，
         * 适合当前项目没有保留 2.json 的场景。
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `users` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `username` TEXT NOT NULL,
                        `nickname` TEXT NOT NULL,
                        `avatar` TEXT NOT NULL,
                        `is_active` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `bills` (
                        `local_id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `cloud_id` INTEGER NOT NULL,
                        `third_party_id` TEXT,
                        `username` TEXT NOT NULL,
                        `amount` INTEGER NOT NULL,
                        `comment` TEXT NOT NULL,
                        `datetime` INTEGER NOT NULL,
                        `date` INTEGER NOT NULL,
                        `category` TEXT NOT NULL,
                        `transaction_partner` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `created_at` INTEGER,
                        `updated_at` INTEGER,
                        `deleted_at` INTEGER,
                        `is_synced` INTEGER,
                        `images_comment` TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_users_username_is_active` ON `users` (`username`, `is_active`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_bills_username_cloud_id` ON `bills` (`username`, `cloud_id`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_bills_third_party_id` ON `bills` (`third_party_id`)"
                )
            }
        }
    }
}
```

### `app/src/main/java/com/joker/kit/core/database/di/DatabaseModule.kt`

```
package com.joker.kit.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.joker.kit.BuildConfig
import com.joker.kit.core.database.AppDatabase
import com.joker.kit.core.database.dao.BillDao
import com.joker.kit.core.database.dao.BillUserDao
import com.joker.kit.core.database.dao.DemoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.Executors
import javax.inject.Singleton
import timber.log.Timber

/**
 * 数据库模块
 * 负责提供数据库实例及相关DAO的依赖注入
 *
 * @author Joker.X
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * 提供数据库实例
     *
     * @param context 应用上下文
     * @return 应用数据库实例
     * @author Joker.X
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(AppDatabase.MIGRATION_2_3)
            .setQueryCallback(
                object : RoomDatabase.QueryCallback {
                    override fun onQuery(sqlQuery: String, bindArgs: List<Any?>) {
                        if (BuildConfig.DEBUG) {
                            Timber.tag("RoomDatabase")
                                .d("SQL: %s, args=%s", sqlQuery, bindArgs)
                        }
                    }
                },
                Executors.newSingleThreadExecutor()
            )
            .build()
    }

    /**
     * 提供 Demo DAO
     *
     * @param database Room 数据库
     * @return Demo DAO
     * @author Joker.X
     */
    @Provides
    @Singleton
    fun provideDemoDao(database: AppDatabase): DemoDao {
        return database.demoDao()
    }

    @Provides
    @Singleton
    fun provideBillDao(database: AppDatabase): BillDao {
        return database.billDao()
    }

    @Provides
    @Singleton
    fun provideBillUserDao(database: AppDatabase): BillUserDao {
        return database.billUserDao()
    }
}
```

### `app/src/main/java/com/joker/kit/core/database/converter/LocalDateTimeConverter.kt`

```
package com.joker.kit.core.database.converter

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

object LocalDateTimeConverter {

    @JvmStatic
    @TypeConverter
    fun toTimestamp(localDateTime: LocalDateTime?): Long? {
        return localDateTime?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
    }

    @JvmStatic
    @TypeConverter
    fun toDateTime(timestamp: Long?): LocalDateTime? {
        return timestamp?.let {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.of("UTC"))
        }
    }
}
```

### `app/src/main/java/com/joker/kit/core/database/converter/LocalDateConverter.kt`

```
package com.joker.kit.core.database.converter

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

object LocalDateConverter {

    @JvmStatic
    @TypeConverter
    fun toTimestamp(localDate: LocalDate?): Long? {
        return localDate?.atStartOfDay()?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
    }

    @JvmStatic
    @TypeConverter
    fun toDate(timestamp: Long?): LocalDate? {
        return timestamp?.let {
            LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.of("UTC")).toLocalDate()
        }
    }
}
```

### `app/src/main/java/com/joker/kit/core/database/converter/BigDecimalConverter.kt`

```
package com.joker.kit.core.database.converter

import androidx.room.TypeConverter
import java.math.BigDecimal

object BigDecimalConverter {

    @JvmStatic
    @TypeConverter
    fun toLong(bigDecimal: BigDecimal?): Long? {
        return bigDecimal?.multiply(100.toBigDecimal())?.toLong()
    }

    @JvmStatic
    @TypeConverter
    fun toBigDecimal(long: Long?): BigDecimal? {
        return long?.toBigDecimal()?.divide(100.toBigDecimal())
    }
}
```

### `app/src/main/java/com/joker/kit/core/database/converter/StringListConverter.kt`

```
package com.joker.kit.core.database.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json

object StringListConverter {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    @JvmStatic
    @TypeConverter
    fun toString(stringList: List<String>?): String? {
        return stringList?.let { json.encodeToString(it) }
    }

    @JvmStatic
    @TypeConverter
    fun toStringList(jsonString: String?): List<String>? {
        return jsonString?.let {
            runCatching {
                json.decodeFromString<List<String>>(it)
            }.getOrNull()
        }
    }
}
```

### `app/build.gradle.kts`

```
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // Android 应用构建插件
    alias(libs.plugins.android.application)
    // Kotlin Android 支持
    alias(libs.plugins.kotlin.android)
    // Compose 编译插件
    alias(libs.plugins.kotlin.compose)
    // Kotlin 序列化插件
    alias(libs.plugins.kotlin.serialization)
    // Hilt 依赖注入插件
    alias(libs.plugins.hilt)
    // KSP 注解处理插件
    alias(libs.plugins.ksp)
}

android {
    // 应用包名（影响最终安装包的 namespace）
    // https://developer.android.com/jetpack/androidx/versions?hl=zh-cn
    namespace = "com.joker.kit"
    // 编译期使用的 SDK 版本
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        // 最终安装包 ID
        applicationId = "com.joker.kit"
        // 支持的最低 Android 版本
        minSdk = 23
        // Play 建议的目标 Android 版本
        targetSdk = 36
        // 递增的内部版本号
        versionCode = 1
        // 显示给用户的版本名称
        versionName = "1.0.0"

        // Instrumentation 测试入口
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 仅包括中文和英文必要的语言资源
        androidResources {
            // 仅保留常用语种以减小包体
            @Suppress("UnstableApiUsage")
            localeFilters += listOf("zh", "en")
        }
    }

    // ABI 分包配置 - 一次性打包多个架构版本
    splits {
        abi {
            // 启用 ABI 分包
            isEnable = true
            // 重置默认列表
            reset()
            // 包含的架构：32位和64位 ARM
            include("armeabi-v7a", "arm64-v8a")
            // 是否生成通用 APK（包含所有架构）
            // 设置为 true 会额外生成一个包含所有架构的 APK
            isUniversalApk = true
        }
    }

    // 签名配置
    signingConfigs {
        // 通用签名配置
        // 如果你的项目需要获取 MD5 或 SHA-1 签名值来做类似三方集成（如微信/支付宝）
        // 完善以下配置并在 buildTypes 中解除注释后项目中执行命令 ./gradlew signingReport 来获取签名信息
        create("common") {
            // 签名文件路径
            storeFile = file("你的签名文件路径")
            // 密钥别名
            keyAlias = "你的密钥别名"
            // 密钥密码
            keyPassword = "你的密钥密码"
            // 签名文件密码
            storePassword = "你的签名文件密码"

            // 启用所有签名方案以确保最大兼容性
            // JAR 签名 (Android 1.0+)
            enableV1Signing = true
            // APK 签名 v2 (Android 7.0+)
            enableV2Signing = true
            // APK 签名 v3 (Android 9.0+)
            enableV3Signing = true
            // APK 签名 v4 (Android 11.0+)
            enableV4Signing = true
        }
    }

    buildTypes {
        // debug 构建类型
        debug {
            // debug 模式下的签名配置（默认使用 debug 签名）
            // signingConfig = signingConfigs.getByName("common")
            // debug 模式下包名后缀
            applicationIdSuffix = ".debug"
            // debug 模式下的请求 url 地址
            buildConfigField("String", "BASE_URL", "\"https://mall.dusksnow.top/app/\"")
            // 根据当前构建类型是否为 debug 模式来判断是否开启 debug 模式
            buildConfigField("Boolean", "DEBUG", "true")
        }

        // release 构建类型
        release {
            // 是否启用代码压缩
            isMinifyEnabled = true
            // 是否启用资源压缩
            isShrinkResources = true
            // 正式发布模式下的签名配置（配置完 common 签名配置后，取消注释以下行）
            // signingConfig = signingConfigs.getByName("common")
            // 正式发布模式下的请求 url 地址
            buildConfigField("String", "BASE_URL", "\"https://mall.dusksnow.top/app/\"")
            // 根据当前构建类型是否为 debug 模式来判断是否开启 debug 模式
            buildConfigField("Boolean", "DEBUG", "false")
            // 混淆规则文件
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        // Java 源码/字节码兼容级别
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // Room 使用 java.time 需要对低版本系统做 API 脱糖
        isCoreLibraryDesugaringEnabled = true
    }

    buildFeatures {
        // 开启 Compose 支持
        compose = true
        // 开启 BuildConfig 支持
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        // Kotlin 编译生成的 JVM 字节码版本
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // AndroidX Core 基础
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)

    // Jetpack Compose UI
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.coil.compose)

    // 导航组件
    implementation(libs.navigation.compose)

    // 序列化
    implementation(libs.kotlinx.serialization.json)

    // 网络请求 (Retrofit + OkHttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit2.kotlinx.serialization.converter)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    debugImplementation(libs.chucker)
    releaseImplementation(libs.chucker.no.op)

    // 权限
    implementation(libs.xxpermissions)

    // toast
    implementation(libs.toaster)

    // 数据存储
    implementation(libs.mmkv)

    // 日志
    implementation(libs.timber)

    // 依赖注入 (Hilt + Navigation)
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.android.compiler)
    compileOnly(libs.ksp.gradlePlugin)

    // 数据库 (Room)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    ksp(libs.androidx.room.compiler)
    kspTest(libs.androidx.room.compiler)
    kspAndroidTest(libs.androidx.room.compiler)
    testImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.room.testing)
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // 调试工具
    debugImplementation(libs.leakcanary.android)

    // 单元 / UI 测试
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
    arg("room.incremental", "true")
}
```

### `gradle/libs.versions.toml`

```
[versions]
# 构建工具版本
# Android Gradle Plugin: https://developer.android.com/studio/releases/gradle-plugin
agp = "8.13.1"
# Kotlin 编译器: https://kotlinlang.org/docs/releases.html
kotlin = "2.2.21"

# Android 核心库版本
# AndroidX Core KTX: https://developer.android.com/jetpack/androidx/releases/core
coreKtx = "1.17.0"
# AndroidX Activity Compose: https://developer.android.com/jetpack/androidx/releases/activity
activityCompose = "1.12.0"
# AndroidX Lifecycle Runtime KTX: https://developer.android.com/jetpack/androidx/releases/lifecycle
lifecycleRuntimeKtx = "2.10.0"

# 测试框架版本
# JUnit 4 测试框架: https://junit.org/junit4/
junit = "4.13.2"
# AndroidX JUnit 扩展: https://developer.android.com/jetpack/androidx/releases/test#test-ext-junit
junitVersion = "1.3.0"
# AndroidX Espresso 测试框架: https://developer.android.com/training/testing/espresso
espressoCore = "3.7.0"

# Jetpack Compose 相关版本
# Compose BOM: https://developer.android.com/jetpack/compose/bom
# 说明: BOM 统一管理所有 Compose 库版本，确保兼容性
composeBom = "2025.11.01"

# 导航相关版本
# Navigation Compose: https://developer.android.com/jetpack/androidx/releases/navigation
navigationCompose = "2.9.6"

# 序列化相关版本
# Kotlinx Serialization JSON: https://github.com/Kotlin/kotlinx.serialization
kotlinxSerializationJson = "1.9.0"

# 网络请求相关版本
# OkHttp HTTP 客户端: https://square.github.io/okhttp/
okhttp = "5.3.2"
# Retrofit HTTP 客户端: https://square.github.io/retrofit/
retrofit = "3.0.0"
# Retrofit Kotlinx Serialization 转换器: https://github.com/JakeWharton/retrofit2-kotlinx-serialization-converter
retrofit2KotlinxSerializationConverter = "1.0.0"
# OkHttp 日志拦截器: https://github.com/square/okhttp/tree/master/okhttp-logging-interceptor
loggingInterceptor = "5.3.2"
# Chucker 网络调试工具: https://github.com/ChuckerTeam/chucker
# 说明: 通过 OkHttp 拦截器机制在应用通知栏显示网络请求功能
chucker = "4.2.0"

# 日志框架版本
# Timber 日志库: https://github.com/JakeWharton/timber
timber = "5.0.1"

# 依赖注入相关版本
# Hilt 依赖注入框架: https://developer.android.com/training/dependency-injection/hilt-android
# GitHub: https://github.com/google/dagger
# 说明: 基于 Dagger 的 Android 依赖注入库
hilt = "2.57.2"
# Hilt Navigation Compose: https://developer.android.com/jetpack/androidx/releases/hilt
hiltNavigationCompose = "1.3.0"
# KSP (Kotlin Symbol Processing): https://github.com/google/ksp
# 说明: Kotlin 注解处理器，用于代码生成
ksp = "2.3.2"

# 启动页相关版本
# AndroidX Core Splashscreen: https://developer.android.com/jetpack/androidx/releases/core
# 说明: 提供启动画面 API，兼容 Android 12+ 的启动画面
androidxCoreSplashscreen = "1.2.0"

# 图片加载相关版本
# Coil Compose 图片加载库: https://coil-kt.github.io/coil/compose/
coilCompose = "2.7.0"

# 调试工具相关版本
# LeakCanary 内存泄漏检测工具: https://github.com/square/leakcanary
# 说明: 仅在 debug 构建中使用，用于检测内存泄漏
leakcanaryAndroid = "2.14"

# 数据库相关版本
# Room 数据库框架: https://developer.android.com/training/data-storage/room
# 说明: SQLite 的抽象层，提供流畅的数据库访问
room = "2.8.4"
paging = "3.3.6"
desugarJdkLibs = "2.1.5"

# Toast 相关版本
# Toaster 吐司框架: https://github.com/getActivity/Toaster
toaster = "13.2"

# 权限
# XXPermissions 权限框架: https://github.com/getActivity/XXPermissions
xxpermissions = "28.0"

# 数据存储
# 腾讯 MMKV 高性能存储: https://github.com/Tencent/MMKV
mmkv = "2.2.4"

[libraries]
# AndroidX 基础组件
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }

# Jetpack Compose UI
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }

# 测试框架
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }

# 导航
navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

# 序列化
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "kotlinxSerializationJson" }

# 网络请求
okhttp = { module = "com.squareup.okhttp3:okhttp", version.ref = "okhttp" }
retrofit = { module = "com.squareup.retrofit2:retrofit", version.ref = "retrofit" }
logging-interceptor = { module = "com.squareup.okhttp3:logging-interceptor", version.ref = "loggingInterceptor" }
retrofit2-kotlinx-serialization-converter = { module = "com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter", version.ref = "retrofit2KotlinxSerializationConverter" }

# 日志
timber = { module = "com.jakewharton.timber:timber", version.ref = "timber" }

# 依赖注入
ksp-gradlePlugin = { group = "com.google.devtools.ksp", name = "com.google.devtools.ksp.gradle.plugin", version.ref = "ksp" }
hilt-android = { module = "com.google.dagger:hilt-android", version.ref = "hilt" }
hilt-android-compiler = { module = "com.google.dagger:hilt-android-compiler", version.ref = "hilt" }
hilt-android-testing = { module = "com.google.dagger:hilt-android-testing", version.ref = "hilt" }
hilt-navigation-compose = { module = "androidx.hilt:hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

# 图片加载
coil-compose = { module = "io.coil-kt:coil-compose", version.ref = "coilCompose" }

# 启动页
androidx-core-splashscreen = { group = "androidx.core", name = "core-splashscreen", version.ref = "androidxCoreSplashscreen" }

# 调试工具
leakcanary-android = { module = "com.squareup.leakcanary:leakcanary-android", version.ref = "leakcanaryAndroid" }
chucker = { module = "com.github.chuckerteam.chucker:library", version.ref = "chucker" }
chucker-no-op = { module = "com.github.chuckerteam.chucker:library-no-op", version.ref = "chucker" }

# 数据库
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-testing = { group = "androidx.room", name = "room-testing", version.ref = "room" }
androidx-room-paging = { group = "androidx.room", name = "room-paging", version.ref = "room" }
androidx-paging-runtime = { group = "androidx.paging", name = "paging-runtime-ktx", version.ref = "paging" }
androidx-paging-compose = { group = "androidx.paging", name = "paging-compose", version.ref = "paging" }
desugar-jdk-libs = { group = "com.android.tools", name = "desugar_jdk_libs", version.ref = "desugarJdkLibs" }

# Toast
toaster = { group = "com.github.getActivity", name = "Toaster", version.ref = "toaster" }

# 数据存储相关库
mmkv = { group = "com.tencent", name = "mmkv", version.ref = "mmkv" }

# 权限相关库
xxpermissions = { module = "com.github.getActivity:XXPermissions", version.ref = "xxpermissions" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }

# 序列化相关插件
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }

# 依赖注入相关插件
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

### `app/src/main/res/drawable/empty.xml`

```
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="306.1dp"
    android:height="200dp"
    android:viewportWidth="1567"
    android:viewportHeight="1024">
  <path
      android:pathData="M156.7,699.8h21.1A10.4,10.4 0,0 1,188 710.2c0,5.8 -4.5,10.4 -10.2,10.4L156.7,720.6v21.1A10.4,10.4 0,0 1,146.2 752a10.3,10.3 0,0 1,-10.4 -10.2L135.8,720.6L114.7,720.6A10.4,10.4 0,0 1,104.4 710.2c0,-5.8 4.5,-10.4 10.2,-10.4L135.8,699.8v-21.1A10.4,10.4 0,0 1,146.2 668.4c5.8,0 10.4,4.5 10.4,10.2v21.1zM1535.3,616.2v-21.1A10.3,10.3 0,0 0,1524.8 584.9a10.4,10.4 0,0 0,-10.4 10.2v21.1h-21.1a10.3,10.3 0,0 0,-10.2 10.4c0,5.6 4.6,10.4 10.2,10.4h21.1v21.1c0,5.7 4.7,10.2 10.4,10.2a10.4,10.4 0,0 0,10.4 -10.2L1535.3,637.1h21.1c5.7,0 10.2,-4.7 10.2,-10.4a10.4,10.4 0,0 0,-10.2 -10.4L1535.3,616.2zM776.5,960.9L250.6,960.9A20.8,20.8 0,0 1,229.8 940c0,-11.5 9.5,-20.9 20.8,-20.9h94.7A83,83 0,0 1,334.2 877.4v-606A83.5,83.5 0,0 1,417.8 188L480.4,188L480.4,167A83.5,83.5 0,0 1,564.1 83.6h501.2A83.4,83.4 0,0 1,1148.9 167v606c0,15.2 -4.1,29.4 -11.1,41.7h115.6c11.6,0 20.9,9.3 20.9,20.9 0,11.5 -9.3,20.9 -20.9,20.9L1002.6,856.4v21c0,15.2 -4.1,29.4 -11.1,41.7h11.2c11.5,0 20.8,9.3 20.8,20.9 0,11.5 -9.5,20.9 -20.8,20.9h-109.9c9.5,16 7.5,37 -6.4,50.9a41.7,41.7 0,0 1,-59.1 0L776.5,960.9zM852.8,919.1h66.4c23,0 41.6,-18.6 41.6,-41.9L960.9,270.5c0,-22.6 -18,-40.7 -40.3,-40.7L416.3,229.8c-22.3,0 -40.3,18.2 -40.3,40.7v606.7c0,23.1 18.8,41.9 41.6,41.9h317.1l-10.7,-10.8a41.7,41.7 0,0 1,-10.9 -40.4l-19.7,-19.7A146.3,146.3 0,0 1,502.4 627.7a146.2,146.2 0,0 1,220.5 191l19.7,19.7a41.6,41.6 0,0 1,40.4 10.8L852.8,919.1zM1002.6,814.6h62.9A41.8,41.8 0,0 0,1107.1 772.9L1107.1,167.1c0,-23.1 -18.6,-41.8 -41.6,-41.8L563.8,125.3A41.8,41.8 0,0 0,522.2 167.1v20.9h396.8A83.4,83.4 0,0 1,1002.6 271.4L1002.6,814.6zM266.3,47h31.1c8.8,0 15.9,7 15.9,15.7 0,8.6 -7.1,15.7 -15.9,15.7h-31.1v31.1c0,8.8 -7,15.9 -15.7,15.9a15.8,15.8 0,0 1,-15.7 -15.9L235,78.3L203.9,78.3A15.7,15.7 0,0 1,188 62.7c0,-8.6 7.1,-15.7 15.9,-15.7h31.1L235,15.9c0,-8.8 7,-15.9 15.7,-15.9 8.6,0 15.7,7.1 15.7,15.9v31.1zM20.9,940c0,-11.5 9.5,-20.9 20.8,-20.9h125.5c11.5,0 20.8,9.3 20.8,20.9 0,11.5 -9.5,20.9 -20.8,20.9L41.7,960.9A20.8,20.8 0,0 1,20.9 940zM679.6,805a104.4,104.4 0,1 0,-147.7 -147.7,104.4 104.4,0 0,0 147.7,147.7zM459.5,313.3a20.9,20.9 0,0 1,20.9 -20.9L710.2,292.4a20.9,20.9 0,1 1,0 41.8L480.4,334.2A20.8,20.8 0,0 1,459.5 313.3zM459.5,417.8c0,-11.5 9.3,-20.9 20.7,-20.9h334.5c11.4,0 20.7,9.3 20.7,20.9 0,11.5 -9.3,20.9 -20.7,20.9L480.3,438.7A20.8,20.8 0,0 1,459.5 417.8zM459.5,522.2c0,-11.5 9.3,-20.9 20.8,-20.9h146.3c11.5,0 20.8,9.3 20.8,20.9 0,11.5 -9.3,20.9 -20.8,20.9h-146.3A20.8,20.8 0,0 1,459.5 522.2zM62.7,396.9a62.7,62.7 0,1 1,0 -125.3,62.7 62.7,0 0,1 0,125.3zM62.7,365.5a31.3,31.3 0,1 0,0 -62.7,31.3 31.3,0 0,0 0,62.7zM1357.7,271.5a62.7,62.7 0,1 1,0 -125.3,62.7 62.7,0 0,1 0,125.3zM1357.7,240.2a31.3,31.3 0,1 0,0 -62.7,31.3 31.3,0 0,0 0,62.7z"
      android:fillColor="#8A96A3"/>
</vector>
```

### `app/src/main/res/values/strings.xml`

```
<resources>
    <string name="app_name">AndroidProject-Compose</string>

    <!-- Empty States -->
    <string name="empty_cart_btn">去逛逛</string>
    <string name="empty_data">暂无数据</string>
    <string name="empty_data_subtitle">暂时没有相关内容</string>
    <string name="empty_error">加载失败</string>
    <string name="empty_error_subtitle">页面加载出现了问题</string>
    <string name="empty_network">网络连接失败</string>
    <string name="empty_network_subtitle">请检查网络连接后重试</string>
    <string name="click_retry">重新加载</string>

    <!-- Loading States -->
    <string name="loading">加载中…</string>
    <string name="load_more_pull">上拉加载更多</string>
    <string name="load_more_loading">正在加载…</string>
    <string name="load_more_success">加载成功</string>
    <string name="load_more_error">加载失败</string>
    <string name="load_more_error_retry">加载失败，点击重试</string>
    <string name="load_more_no_more">没有更多了</string>
    <string name="refresh_pull_down">下拉刷新</string>
    <string name="refresh_release">松开刷新</string>
    <string name="refresh_refreshing">刷新中…</string>
    <string name="refresh_complete">刷新完成</string>
    <string name="text_import_invoices_automatically_desc">自动导入账单服务</string>
</resources>
```

### `app/src/main/res/values-en/strings.xml`

```
<resources>
    <string name="app_name">AndroidProject-Compose</string>
    
    <!-- Empty States -->
    <string name="empty_cart_btn">Go Shopping</string>
    <string name="empty_data">No Data</string>
    <string name="empty_data_subtitle">No content available</string>
    <string name="empty_error">Load Failed</string>
    <string name="empty_error_subtitle">Something went wrong</string>
    <string name="empty_network">Network Error</string>
    <string name="empty_network_subtitle">Please check your connection</string>
    <string name="click_retry">Retry</string>

    <!-- Loading States -->
    <string name="loading">Loading…</string>
    <string name="load_more_pull">Pull to Load More</string>
    <string name="load_more_loading">Loading…</string>
    <string name="load_more_success">Load Success</string>
    <string name="load_more_error">Load Failed</string>
    <string name="load_more_error_retry">Load Failed, Click to Retry</string>
    <string name="load_more_no_more">No More Data</string>
    <string name="refresh_pull_down">Pull to Refresh</string>
    <string name="refresh_release">Release to Refresh</string>
    <string name="refresh_refreshing">Refreshing…</string>
    <string name="refresh_complete">Refresh Complete</string>
    <string name="text_import_invoices_automatically_desc">Auto import invoice accessibility service</string>
</resources>

```

## 7. 调用链说明

```text
MainActivity -> AppNavHost -> MainRoutes.Main -> MainScreen(HorizontalPager)
   -> MainTab.HomePage -> HomePageRoute -> HomePageViewModel
      -> BillRepository/BillUserRepository
         -> LocalDataSource(RoomBillLocalDataSource/RoomBillUserLocalDataSource)
            -> Dao(BillDao/BillUserDao) -> AppDatabase(Room)
```

### 间接相关资源

- `app/src/main/res/drawable/bill_background.png`
- `app/src/main/res/drawable/bill_background1.png`
