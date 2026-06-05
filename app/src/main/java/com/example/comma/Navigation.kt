package com.example.comma

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.comma.auth.LoginScreen
import com.example.comma.auth.RegisterScreen
import com.example.comma.bookmarks.BookmarksScreen
import com.example.comma.bookmarks.BookmarksViewModel
import com.example.comma.data.Article
import com.example.comma.feed.ArticleDetailScreen
import com.example.comma.feed.FeedScreen
import com.example.comma.profile.ProfileScreen
import com.example.comma.write.WriteScreen
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CommaApp(bookmarksViewModel: BookmarksViewModel = viewModel()) {
    val navController = rememberNavController()
    var selectedArticle by remember { mutableStateOf<Article?>(null) }
    var isLoggedIn by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        NavHost(navController = navController, startDestination = "login") {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = { isLoggedIn = true },
                    onNavigateToRegister = { navController.navigate("register") }
                )
            }
            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = { isLoggedIn = true },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }
        }
    } else {
        val bottomNavController = rememberNavController()

        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Feed") },
                        label = { Text("Feed") },
                        selected = false,
                        onClick = { bottomNavController.navigate("feed") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Create, contentDescription = "Write") },
                        label = { Text("Write") },
                        selected = false,
                        onClick = { bottomNavController.navigate("write") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = "Bookmarks") },
                        label = { Text("Bookmarks") },
                        selected = false,
                        onClick = { bottomNavController.navigate("bookmarks") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        selected = false,
                        onClick = { bottomNavController.navigate("profile") }
                    )
                }
            }
        ) { padding ->
            NavHost(
                navController = bottomNavController,
                startDestination = "feed",
                modifier = Modifier.padding(padding)
            ) {
                composable("feed") {
                    if (selectedArticle != null) {
                        ArticleDetailScreen(
                            article = selectedArticle!!,
                            onBack = { selectedArticle = null },
                            onBookmark = { bookmarksViewModel.addBookmark(it) }
                        )
                    } else {
                        FeedScreen(onArticleClick = { selectedArticle = it })
                    }
                }
                composable("write") {
                    WriteScreen(
                        onBack = { bottomNavController.popBackStack() },
                        onPublished = { bottomNavController.navigate("feed") }
                    )
                }
                composable("bookmarks") {
                    BookmarksScreen(onArticleClick = {})
                }
                composable("profile") {
                    ProfileScreen(
                        onArticleClick = { selectedArticle = it },
                        onLogout = { isLoggedIn = false }
                    )
                }
            }
        }
    }
}
