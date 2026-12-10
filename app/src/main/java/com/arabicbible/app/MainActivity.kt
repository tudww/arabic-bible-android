package com.arabicbible.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arabicbible.app.ui.BibleViewModel
import com.arabicbible.app.ui.screens.BookmarksScreen
import com.arabicbible.app.ui.screens.BooksScreen
import com.arabicbible.app.ui.screens.DailyVerseScreen
import com.arabicbible.app.ui.screens.NotesScreen
import com.arabicbible.app.ui.screens.ReaderScreen
import com.arabicbible.app.ui.screens.ReadingPlanScreen
import com.arabicbible.app.ui.screens.SearchScreen
import com.arabicbible.app.ui.screens.SettingsScreen
import com.arabicbible.app.ui.theme.ArabicBibleTheme

/**
 * Single-activity app. The whole UI is Arabic-first and RTL:
 * [LocalLayoutDirection] is forced to Rtl for the composition,
 * and the manifest sets supportsRtl=true.
 *
 * Routes:
 *  books            — list of 66 books (OT / NT)
 *  reader/{book}/{chapter} — chapter reader
 *  search           — full-text search
 *  daily            — verse of the day
 *  saved            — bookmarks / highlights / notes (tabs)
 *  plan             — reading plans + progress
 *  settings         — font size, dark mode, text source, import/export
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: BibleViewModel by viewModels()
            val darkMode by vm.settings.darkMode.collectAsState(initial = "system")
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                ArabicBibleTheme(darkMode = darkMode) {
                    BibleApp(vm)
                }
            }
        }
    }
}

private data class BottomTab(val route: String, val labelAr: String, val icon: @Composable () -> Unit)

@Composable
fun BibleApp(vm: BibleViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val tabs = listOf(
        Triple("books", "الكتب", Icons.Filled.Book),
        Triple("search", "بحث", Icons.Filled.Search),
        Triple("daily", "آية اليوم", Icons.Filled.WbSunny),
        Triple("saved", "المحفوظات", Icons.Filled.Bookmark),
        Triple("settings", "الإعدادات", Icons.Filled.Settings),
    )
    // The reader is a full-screen destination — hide the bottom bar there.
    val showBottomBar = currentRoute?.startsWith("reader") != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { (route, label, icon) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo("books") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "books",
            modifier = Modifier.padding(padding)
        ) {
            composable("books") {
                BooksScreen(vm = vm, onOpenChapter = { bookId, chapter ->
                    navController.navigate("reader/$bookId/$chapter")
                })
            }
            composable(
                route = "reader/{bookId}/{chapter}",
                arguments = listOf(
                    navArgument("bookId") { type = NavType.IntType },
                    navArgument("chapter") { type = NavType.IntType }
                )
            ) { entry ->
                ReaderScreen(
                    vm = vm,
                    bookId = entry.arguments?.getInt("bookId") ?: 1,
                    chapter = entry.arguments?.getInt("chapter") ?: 1,
                    onBack = { navController.popBackStack() },
                    onOpenChapter = { bookId, chapter ->
                        navController.navigate("reader/$bookId/$chapter") {
                            popUpTo("reader/{bookId}/{chapter}") { inclusive = true }
                        }
                    },
                    onOpenPlan = { navController.navigate("plan") }
                )
            }
            composable("search") {
                SearchScreen(vm = vm, onOpenVerse = { bookId, chapter ->
                    navController.navigate("reader/$bookId/$chapter")
                })
            }
            composable("daily") { DailyVerseScreen(vm = vm) }
            composable("saved") {
                BookmarksScreen(
                    vm = vm,
                    onOpenVerse = { bookId, chapter ->
                        navController.navigate("reader/$bookId/$chapter")
                    },
                    onOpenNotes = { navController.navigate("notes") }
                )
            }
            composable("notes") {
                NotesScreen(vm = vm, onOpenVerse = { bookId, chapter ->
                    navController.navigate("reader/$bookId/$chapter")
                })
            }
            composable("plan") { ReadingPlanScreen(vm = vm) }
            composable("settings") {
                SettingsScreen(vm = vm, onOpenPlan = { navController.navigate("plan") })
            }
        }
    }
}
