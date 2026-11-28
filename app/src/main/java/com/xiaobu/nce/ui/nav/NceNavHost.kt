package com.xiaobu.nce.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.xiaobu.nce.ui.collect.FavoritesScreen
import com.xiaobu.nce.ui.collect.NotesScreen
import com.xiaobu.nce.ui.home.HomeScreen
import com.xiaobu.nce.ui.lesson.LessonScreen
import com.xiaobu.nce.ui.library.BookListScreen
import com.xiaobu.nce.ui.library.LessonListScreen
import com.xiaobu.nce.ui.practice.PracticeScreen
import com.xiaobu.nce.ui.profile.ProfileScreen
import com.xiaobu.nce.ui.theme.CardWhite
import com.xiaobu.nce.ui.theme.PageBg

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val NOTES = "notes"

    const val LESSON_LIST = "lessonList/{bookId}"
    const val LESSON = "lesson/{lessonId}"
    const val PRACTICE = "practice/{lessonId}"

    fun lessonList(bookId: String) = "lessonList/$bookId"
    fun lesson(lessonId: String) = "lesson/$lessonId"
    fun practice(lessonId: String) = "practice/$lessonId"
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    TabItem(Routes.HOME, "首页", Icons.Rounded.Home),
    TabItem(Routes.LIBRARY, "书架", Icons.Rounded.MenuBook),
    TabItem(Routes.FAVORITES, "收藏", Icons.Rounded.BookmarkBorder),
    TabItem(Routes.PROFILE, "我的", Icons.Rounded.Person)
)

@Composable
fun NceNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    val openLesson: (String) -> Unit = { navController.navigate(Routes.lesson(it)) }
    val openBook: (String) -> Unit = { navController.navigate(Routes.lessonList(it)) }

    Scaffold(
        containerColor = PageBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = CardWhite, tonalElevation = 0.dp) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                                selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenBook = openBook,
                    onOpenLesson = openLesson,
                    onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                    onOpenNotes = { navController.navigate(Routes.NOTES) },
                    onOpenLibrary = { navController.navigate(Routes.LIBRARY) },
                    onOpenProfile = { navController.navigate(Routes.PROFILE) }
                )
            }
            composable(Routes.LIBRARY) {
                BookListScreen(onOpenBook = openBook)
            }
            composable(Routes.FAVORITES) {
                FavoritesScreen(onOpenLesson = openLesson)
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onOpenNotes = { navController.navigate(Routes.NOTES) },
                    onOpenFavorites = { navController.navigate(Routes.FAVORITES) }
                )
            }
            composable(Routes.NOTES) {
                NotesScreen(
                    onBack = { navController.popBackStack() },
                    onOpenLesson = openLesson
                )
            }
            composable(
                route = Routes.LESSON_LIST,
                arguments = listOf(navArgument("bookId") { type = NavType.StringType })
            ) { entry ->
                val bookId = entry.arguments?.getString("bookId").orEmpty()
                LessonListScreen(
                    bookId = bookId,
                    onBack = { navController.popBackStack() },
                    onOpenLesson = openLesson
                )
            }
            composable(
                route = Routes.LESSON,
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { entry ->
                val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                LessonScreen(
                    lessonId = lessonId,
                    onBack = { navController.popBackStack() },
                    onOpenPractice = { navController.navigate(Routes.practice(lessonId)) }
                )
            }
            composable(
                route = Routes.PRACTICE,
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { entry ->
                val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                PracticeScreen(
                    lessonId = lessonId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
