package com.looklog.wardrobe.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.looklog.wardrobe.ui.theme.MintGreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.looklog.wardrobe.ui.screens.add.AddItemScreen
import com.looklog.wardrobe.ui.screens.add.AddItemViewModel
import com.looklog.wardrobe.ui.screens.add.CameraScreen
import com.looklog.wardrobe.ui.screens.detail.ItemDetailScreen
import com.looklog.wardrobe.ui.screens.detail.ItemDetailViewModel
import com.looklog.wardrobe.ui.screens.outfit.OutfitScreen
import com.looklog.wardrobe.ui.screens.outfit.OutfitViewModel
import com.looklog.wardrobe.ui.screens.settings.SettingsScreen
import com.looklog.wardrobe.ui.screens.settings.SettingsViewModel
import com.looklog.wardrobe.ui.screens.stats.StatsScreen
import com.looklog.wardrobe.ui.screens.stats.StatsViewModel
import com.looklog.wardrobe.ui.screens.wardrobe.WardrobeScreen
import com.looklog.wardrobe.ui.screens.wardrobe.WardrobeViewModel
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String) {
    object Outfit   : Screen("outfit",   "时间线")
    object Wardrobe : Screen("wardrobe", "衣橱")
    object Stats    : Screen("stats",    "统计")
    object Settings : Screen("settings", "设置")
    object Camera   : Screen("camera",   "拍照")
    object AddItem  : Screen("add_item/{imagePath}", "添加")
    object Detail   : Screen("detail/{itemId}", "详情")

    companion object {
        val bottomTabs get() = listOf(Outfit, Wardrobe, Stats, Settings)
    }
}

data class BottomTabItem(
    val screen: Screen,
    val icon: ImageVector
)

@Composable
fun WardrobeNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination

    val tabItems = listOf(
        BottomTabItem(Screen.Outfit,   Icons.Outlined.CalendarMonth),
        BottomTabItem(Screen.Wardrobe, Icons.Outlined.Checkroom),
        BottomTabItem(Screen.Stats,    Icons.Outlined.BarChart),
        BottomTabItem(Screen.Settings, Icons.Outlined.Settings),
    )

    val bottomTabRoutes = Screen.bottomTabs.map { it.route }.toSet()
    val showBottomBar = currentDest?.route in bottomTabRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    tonalElevation = 0.dp,
                    containerColor = MintGreen
                ) {
                    tabItems.forEach { item ->
                        val selected = currentDest?.hierarchy?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.screen.label) },
                            label = { Text(item.screen.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFF2E7D32),
                                selectedTextColor = Color(0xFF2E7D32),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MintGreen
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Outfit.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() }
        ) {
            composable(Screen.Outfit.route) {
                val vm: OutfitViewModel = viewModel(factory = OutfitViewModel.Factory)
                OutfitScreen(vm)
            }
            composable(Screen.Wardrobe.route) {
                val vm: WardrobeViewModel = viewModel(factory = WardrobeViewModel.Factory)
                WardrobeScreen(
                    viewModel = vm,
                    onCameraClick = { navController.navigate(Screen.Camera.route) },
                    onGalleryImages = { paths ->
                        paths.forEach { path ->
                            val encoded = java.net.URLEncoder.encode(path, "UTF-8")
                            navController.navigate("add_item/$encoded")
                        }
                    },
                    onItemClick = { id -> navController.navigate("detail/$id") }
                )
            }
            composable(Screen.Stats.route) {
                val vm: StatsViewModel = viewModel(factory = StatsViewModel.Factory)
                StatsScreen(vm)
            }
            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory)
                SettingsScreen(vm)
            }
            composable(Screen.Camera.route) {
                val vm: AddItemViewModel = viewModel(factory = AddItemViewModel.Factory)
                CameraScreen(
                    onPhotoCaptured = { path ->
                        val encoded = java.net.URLEncoder.encode(path, "UTF-8")
                        navController.navigate("add_item/$encoded")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "add_item/{imagePath}",
                arguments = listOf(navArgument("imagePath") { type = NavType.StringType })
            ) { backStackEntry ->
                val encoded = backStackEntry.arguments?.getString("imagePath") ?: ""
                val imagePath = java.net.URLDecoder.decode(encoded, "UTF-8")
                val vm: AddItemViewModel = viewModel(factory = AddItemViewModel.Factory)
                AddItemScreen(vm, rawImagePath = imagePath,
                    onSaved = {
                        val prevRoute = navController.previousBackStackEntry?.destination?.route
                        if (prevRoute != null && prevRoute.startsWith("add_item")) {
                            navController.popBackStack()
                        } else {
                            navController.popBackStack(Screen.Wardrobe.route, false)
                        }
                    },
                    onBack = { navController.popBackStack() })
            }
            composable(
                route = "detail/{itemId}",
                arguments = listOf(navArgument("itemId") { type = NavType.LongType })
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getLong("itemId") ?: 0L
                val vm: ItemDetailViewModel = viewModel(factory = ItemDetailViewModel.Factory)
                ItemDetailScreen(vm, itemId = itemId,
                    onBack = { navController.popBackStack() },
                    onWearToday = { navController.navigate(Screen.Outfit.route) { launchSingleTop = true } })
            }
        }
    }
}
