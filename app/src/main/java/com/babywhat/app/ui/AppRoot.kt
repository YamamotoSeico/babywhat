package com.babywhat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Chat
import com.babywhat.app.ui.chat.ChatScreen
import com.babywhat.app.ui.navigation.ChatRoute
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.babywhat.app.appViewModelFactory
import com.babywhat.app.data.ProfileRepository
import com.babywhat.app.model.BabyProfile
import com.babywhat.app.ui.cry.CryHistoryScreen
import com.babywhat.app.ui.cry.CryScreen
import com.babywhat.app.ui.guide.ArticleScreen
import com.babywhat.app.ui.guide.GuideScreen
import com.babywhat.app.ui.guide.MilestoneScreen
import com.babywhat.app.ui.guide.VaccineScreen
import com.babywhat.app.ui.home.HomeScreen
import com.babywhat.app.ui.log.LogScreen
import com.babywhat.app.ui.navigation.ArticleRoute
import com.babywhat.app.ui.navigation.CryHistoryRoute
import com.babywhat.app.ui.navigation.CryRoute
import com.babywhat.app.ui.navigation.GuideRoute
import com.babywhat.app.ui.navigation.HomeRoute
import com.babywhat.app.ui.navigation.LogRoute
import com.babywhat.app.ui.mind.BreathingScreen
import com.babywhat.app.ui.mind.MindCareScreen
import com.babywhat.app.ui.mind.SelfCheckScreen
import com.babywhat.app.ui.navigation.BreathingRoute
import com.babywhat.app.ui.navigation.MilestoneRoute
import com.babywhat.app.ui.navigation.MindCareRoute
import com.babywhat.app.ui.navigation.SelfCheckRoute
import com.babywhat.app.ui.navigation.SettingsRoute
import com.babywhat.app.ui.navigation.VaccineRoute
import com.babywhat.app.ui.profile.OnboardingScreen
import com.babywhat.app.ui.profile.SettingsScreen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ProfileState {
    data object Loading : ProfileState
    data object Missing : ProfileState
    data class Ready(val profile: BabyProfile) : ProfileState
}

class RootViewModel(private val profiles: ProfileRepository) : ViewModel() {
    val state: StateFlow<ProfileState> = profiles.profile
        .map { if (it == null) ProfileState.Missing else ProfileState.Ready(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfileState.Loading)

    fun save(profile: BabyProfile) {
        viewModelScope.launch { profiles.save(profile) }
    }
}

@Composable
fun AppRoot() {
    val vm: RootViewModel = viewModel(factory = appViewModelFactory { RootViewModel(it.profileRepository) })
    val state by vm.state.collectAsStateWithLifecycle()
    when (val s = state) {
        ProfileState.Loading -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        ProfileState.Missing -> OnboardingScreen(onDone = vm::save)
        is ProfileState.Ready -> MainScaffold(s.profile)
    }
}

private enum class Tab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector, val route: Any) {
    HOME("홈", Icons.Outlined.Home, Icons.Filled.Home, HomeRoute),
    CRY("울음 분석", Icons.Outlined.Mic, Icons.Filled.Mic, CryRoute()),
    LOG("기록", Icons.Outlined.EditNote, Icons.Filled.EditNote, LogRoute),
    GUIDE("육아 정보", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Filled.MenuBook, GuideRoute),
    CHAT("AI 상담", Icons.AutoMirrored.Outlined.Chat, Icons.AutoMirrored.Filled.Chat, ChatRoute),
}

@Composable
private fun MainScaffold(profile: BabyProfile) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val currentTab = Tab.entries.firstOrNull { tab -> destination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true }
    // 마음 돌보기 화면이 이미 열려 있으면 그리로 돌아가고, 아니면 새로 연다.
    val openMindCare: () -> Unit = {
        if (!navController.popBackStack(MindCareRoute, inclusive = false)) navController.navigate(MindCareRoute)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (currentTab != null) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        val selected = tab == currentTab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    profile = profile,
                    onStartCry = { navController.navigate(CryRoute(autoStart = true)) { launchSingleTop = true } },
                    onOpenArticle = { navController.navigate(ArticleRoute(it)) },
                    onOpenVaccines = { navController.navigate(VaccineRoute) },
                    onOpenCryHistory = { navController.navigate(CryHistoryRoute) },
                    onOpenLog = { navController.navigateToTab(LogRoute) },
                    onOpenSettings = { navController.navigate(SettingsRoute) },
                    onOpenMindCare = openMindCare,
                )
            }
            composable<CryRoute> { entry ->
                CryScreen(
                    autoStart = entry.toRoute<CryRoute>().autoStart,
                    onOpenArticle = { navController.navigate(ArticleRoute(it)) },
                    onOpenHistory = { navController.navigate(CryHistoryRoute) },
                    onOpenMindCare = openMindCare,
                )
            }
            composable<LogRoute> {
                LogScreen()
            }
            composable<GuideRoute> {
                GuideScreen(
                    profile = profile,
                    onOpenArticle = { navController.navigate(ArticleRoute(it)) },
                    onOpenVaccines = { navController.navigate(VaccineRoute) },
                    onOpenMilestones = { navController.navigate(MilestoneRoute) },
                    onOpenMindCare = openMindCare,
                )
            }
            composable<ArticleRoute> { entry ->
                ArticleScreen(
                    articleId = entry.toRoute<ArticleRoute>().id,
                    onBack = { navController.popBackStack() },
                    onOpenArticle = { navController.navigate(ArticleRoute(it)) },
                )
            }
            composable<VaccineRoute> {
                VaccineScreen(profile = profile, onBack = { navController.popBackStack() })
            }
            composable<MilestoneRoute> {
                MilestoneScreen(profile = profile, onBack = { navController.popBackStack() })
            }
            composable<CryHistoryRoute> {
                CryHistoryScreen(onBack = { navController.popBackStack() })
            }
            composable<SettingsRoute> {
                SettingsScreen(profile = profile, onBack = { navController.popBackStack() })
            }
            composable<ChatRoute> {
                ChatScreen(
                    onOpenArticle = { navController.navigate(ArticleRoute(it)) },
                    onOpenSettings = { navController.navigate(SettingsRoute) },
                )
            }
            composable<MindCareRoute> {
                MindCareScreen(
                    onBack = { navController.popBackStack() },
                    onOpenSelfCheck = { navController.navigate(SelfCheckRoute) },
                    onOpenBreathing = { navController.navigate(BreathingRoute) },
                    onOpenArticle = { navController.navigate(ArticleRoute(it)) },
                )
            }
            composable<SelfCheckRoute> {
                SelfCheckScreen(onBack = { navController.popBackStack() }, onOpenMindCare = openMindCare)
            }
            composable<BreathingRoute> {
                BreathingScreen(onBack = { navController.popBackStack() }, onOpenMindCare = openMindCare)
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
