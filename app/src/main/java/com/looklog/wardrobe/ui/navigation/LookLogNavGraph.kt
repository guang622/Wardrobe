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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.looklog.wardrobe.ui.screens.stats.StatsScreen
import com.looklog.wardrobe.ui.screens.stats.StatsViewModel
import com.looklog.wardrobe.ui.screens.wardrobe.WardrobeScreen
import com.looklog.wardrobe.ui.screens.wardrobe.WardrobeViewModel

sealed class Screen(val route: String, val label: String) {
    object Wardrobe : Screen("wardrobe", "衣橱")
    object Outfit   : Screen("outfit",   "穿搭")
    object Stats    : Screen("stats",    "统计")
    object Camera   : Screen("camera",   "拍照")
    object AddItem  : Screen("add_item/{imagePath}", "添加")
    object Detail   : Screen("detail/{itemId}", "详情")

    companion object {
        val bottomTabs get() = listOf(Wardrobe, Outfit, Stats)
    }
}

@Composable
fun LookLogNavGraph() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination

    val showBottomBar = currentDest?.route in listOf(
        Screen.Wardrobe.route, Screen.Outfit.route, Screen.Stats.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(tonalElevation = 0.dp) {
                    Screen.bottomTabs.forEach { tab ->
                        val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                when (tab) {
                                    Screen.Wardrobe -> Icon(Icons.Outlined.Checkroom, contentDescription = tab.label)
                                    Screen.Outfit   -> Icon(Icons.Outlined.CalendarMonth, contentDescription = tab.label)
                                    Screen.Stats    -> Icon(Icons.Outlined.BarChart, contentDescription = tab.label)
                                    else -> {}
                                }
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Wardrobe.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition  = { slideInHorizontally { it } + fadeIn() },
            exitTransition   = { slideOutHorizontally { -it } + fadeOut() },
            popEnterTransition  = { slideInHorizontally { -it } + fadeIn() },
            popExitTransition   = { slideOutHorizontally { it } + fadeOut() }
        ) {
            composable(Screen.Wardrobe.route) {
                val vm: WardrobeViewModel = viewModel(factory = WardrobeViewModel.Factory)
                WardrobeScreen(vm, onAddClick = { navController.navigate(Screen.Camera.route) },
                    onItemClick = { id -> navController.navigate("detail/$id") })
            }
            composable(Screen.Outfit.route) {
                val vm: OutfitViewModel = viewModel(factory = OutfitViewModel.Factory)
                OutfitScreen(vm)
            }
            composable(Screen.Stats.route) {
                val vm: StatsViewModel = viewModel(factory = StatsViewModel.Factory)
                StatsScreen(vm)
            }
            composable(Screen.Camera.route) {
                CameraScreen(
                    onPhotoCaptured = { path ->
                        val encoded = java.net.URLEncoder.encode(path, "UTF-8")
                        navController.navigate("add_item/$encoded") {
                            popUpTo(Screen.Camera.route) { inclusive = true }
                        }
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
                    onSaved = { navController.popBackStack(Screen.Wardrobe.route, false) },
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
