package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.LessonCatalog
import com.example.firebase.configureAppCheck
import com.example.ui.ChatScreen
import com.example.ui.HomeScreen
import com.example.ui.LessonDetailScreen
import com.example.ui.MiaViewModel
import com.example.ui.theme.MiaEnglishTheme

private const val ROUTE_HOME = "home"
private const val ROUTE_CHAT = "chat"
private const val ROUTE_LESSON = "lesson/{lessonId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or ViewModel creation
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MiaEnglishTheme {
                MiaEnglishApp()
            }
        }
    }
}

@Composable
fun MiaEnglishApp(
    viewModel: MiaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val completedLessonIds by viewModel.completedLessonIds.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()

    val showBottomBar = currentRoute == ROUTE_HOME || currentRoute == ROUTE_CHAT

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    windowInsets = NavigationBarDefaults.windowInsets
                ) {
                    val homeSelected = currentRoute == ROUTE_HOME
                    NavigationBarItem(
                        selected = homeSelected,
                        onClick = {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (homeSelected) Icons.Rounded.School else Icons.Outlined.School,
                                contentDescription = stringResource(R.string.nav_lessons)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_lessons)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_lessons")
                    )

                    val chatSelected = currentRoute == ROUTE_CHAT
                    NavigationBarItem(
                        selected = chatSelected,
                        onClick = {
                            navController.navigate(ROUTE_CHAT) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (chatSelected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                contentDescription = stringResource(R.string.nav_chat)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_chat)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.secondary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary,
                            indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_chat")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(
                    lessons = viewModel.lessons,
                    completedLessonIds = completedLessonIds,
                    onLessonClick = { lessonId ->
                        navController.navigate("lesson/$lessonId")
                    },
                    onOpenChatClick = {
                        navController.navigate(ROUTE_CHAT) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(ROUTE_CHAT) {
                ChatScreen(
                    chatState = chatState,
                    onSendMessage = viewModel::sendMessage,
                    onRetry = viewModel::retryLastMessage,
                    onResetChat = viewModel::resetChat,
                    onSpeakEnglish = { text -> viewModel.speakEnglish(text, slow = false) }
                )
            }

            composable(
                route = ROUTE_LESSON,
                arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
            ) { entry ->
                val lessonId = entry.arguments?.getInt("lessonId") ?: 1
                val lesson = LessonCatalog.getLesson(lessonId)
                LessonDetailScreen(
                    lesson = lesson,
                    isCompleted = lesson.id in completedLessonIds,
                    onBack = { navController.popBackStack() },
                    onSpeakEnglish = viewModel::speakEnglish,
                    onToggleCompleted = { viewModel.toggleLessonCompleted(lesson.id) },
                    onQuizSolved = { viewModel.markLessonCompleted(lesson.id) },
                    onPracticeWithMia = {
                        viewModel.startLessonPracticeInChat(lesson)
                        navController.navigate(ROUTE_CHAT) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
