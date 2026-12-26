package com.example.myapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapp.ui.screens.SavedListScreen
import com.example.myapp.ui.screens.WordDetailScreen
import com.example.myapp.ui.screens.WordFormScreen
import com.example.myapp.ui.screens.WordListScreen
import com.example.myapp.ui.theme.MyAppTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyAppTheme {
                MyApp()
            }
        }
    }
}

/** The screens listed in the navigation drawer. */
private enum class Destination(val route: String, val title: String, val icon: ImageVector) {
    WORDS("words", "All words", Icons.AutoMirrored.Filled.List),
    ADD("add", "Add word", Icons.Filled.Add),
    FAVORITES("favorites", "Favorites", Icons.Filled.Favorite),
    RECENT("recent", "Recently used", Icons.Filled.DateRange)
}

private const val DETAIL_ROUTE = "detail/{id}"
private const val EDIT_ROUTE = "edit/{id}"
private const val DURATION = 300

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MyApp(viewModel: WordViewModel = viewModel()) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val focusManager = LocalFocusManager.current

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Destination.WORDS.route
    val topLevel = Destination.entries.firstOrNull { it.route == currentRoute }

    fun openDrawerDestination(destination: Destination) {
        scope.launch { drawerState.close() }
        navController.navigate(destination.route) {
            popUpTo(Destination.WORDS.route)
            launchSingleTop = true
        }
    }

    fun openWord(id: Int) {
        focusManager.clearFocus()
        navController.navigate("detail/$id") { launchSingleTop = true }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    "Mini Dictionary",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp)
                )
                Destination.entries.forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.title) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        selected = currentRoute == destination.route,
                        onClick = { openDrawerDestination(destination) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            topLevel?.title
                                ?: if (currentRoute == EDIT_ROUTE) "Edit word" else "Word"
                        )
                    },
                    navigationIcon = {
                        if (topLevel != null) {
                            IconButton(onClick = {
                                focusManager.clearFocus()
                                scope.launch { drawerState.open() }
                            }) {
                                Icon(Icons.Filled.Menu, contentDescription = "Open menu")
                            }
                        } else {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    }
                )
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = currentRoute == Destination.WORDS.route,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    FloatingActionButton(onClick = { openDrawerDestination(Destination.ADD) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add word")
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Destination.WORDS.route,
                modifier = Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
                // Forward: the new screen slides in from the end. Back: the reverse.
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start, tween(DURATION)
                    ) + fadeIn(tween(DURATION))
                },
                exitTransition = { fadeOut(tween(DURATION)) },
                popEnterTransition = { fadeIn(tween(DURATION)) },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.End, tween(DURATION)
                    ) + fadeOut(tween(DURATION))
                }
            ) {
                composable(Destination.WORDS.route) {
                    WordListScreen(viewModel, onOpenWord = ::openWord)
                }
                composable(Destination.ADD.route) {
                    WordFormScreen(
                        wordId = null,
                        viewModel = viewModel,
                        onSaved = { navController.popBackStack(Destination.WORDS.route, false) }
                    )
                }
                composable(Destination.FAVORITES.route) {
                    val favorites by viewModel.favorites.collectAsState()
                    SavedListScreen(
                        words = favorites,
                        emptyMessage = "No favorites yet.\nTap the heart next to a word.",
                        viewModel = viewModel,
                        onOpenWord = ::openWord
                    )
                }
                composable(Destination.RECENT.route) {
                    val recent by viewModel.recent.collectAsState()
                    SavedListScreen(
                        words = recent,
                        emptyMessage = "Nothing here yet.\nWords you open will appear here.",
                        viewModel = viewModel,
                        onOpenWord = ::openWord
                    )
                }
                composable(
                    DETAIL_ROUTE,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entry ->
                    WordDetailScreen(
                        wordId = entry.arguments?.getInt("id") ?: 0,
                        viewModel = viewModel,
                        onEdit = { id -> navController.navigate("edit/$id") },
                        onDeleted = { navController.popBackStack() }
                    )
                }
                composable(
                    EDIT_ROUTE,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { entry ->
                    WordFormScreen(
                        wordId = entry.arguments?.getInt("id") ?: 0,
                        viewModel = viewModel,
                        onSaved = { navController.popBackStack() }
                    )
                }
            }

            // Composed after the NavHost, so Back closes an open drawer first.
            BackHandler(enabled = drawerState.isOpen) {
                scope.launch { drawerState.close() }
            }
        }
    }
}
