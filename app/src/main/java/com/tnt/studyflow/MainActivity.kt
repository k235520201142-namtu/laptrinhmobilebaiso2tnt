package com.tnt.studyflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tnt.studyflow.model.StudyTab
import com.tnt.studyflow.ui.screens.FocusScreen
import com.tnt.studyflow.ui.screens.StatsScreen
import com.tnt.studyflow.ui.screens.TasksScreen
import com.tnt.studyflow.ui.theme.StudyFlowTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyFlowApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyFlowApp(
    viewModel: StudyFlowViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    StudyFlowTheme(darkTheme = uiState.isDarkMode) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background
                    )
                }
            },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = uiState.currentTab.title,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    },
                    actions = {
                        IconButton(onClick = { viewModel.toggleDarkMode() }) {
                            Icon(
                                imageVector = if (uiState.isDarkMode) {
                                    Icons.Rounded.LightMode
                                } else {
                                    Icons.Rounded.DarkMode
                                },
                                contentDescription = if (uiState.isDarkMode) {
                                    "Chuyển sang giao diện sáng"
                                } else {
                                    "Chuyển sang giao diện tối"
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    StudyTab.entries.forEach { tab ->
                        val selected = uiState.currentTab == tab
                        val icon = when (tab) {
                            StudyTab.FOCUS -> Icons.Rounded.Timer
                            StudyTab.TASKS -> Icons.Rounded.TaskAlt
                            StudyTab.STATS -> Icons.Rounded.BarChart
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.title
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            when (uiState.currentTab) {
                StudyTab.FOCUS -> FocusScreen(
                    uiState = uiState,
                    onSelectMode = viewModel::selectPomodoroMode,
                    onToggleTimer = viewModel::toggleTimer,
                    onResetTimer = viewModel::resetTimer,
                    onSkipNext = viewModel::skipToNextSession,
                    onSelectTask = { taskId -> viewModel.selectTaskForFocus(taskId, switchToFocusTab = false) },
                    onUpdateSettings = viewModel::updateTimerSettings,
                    modifier = Modifier.padding(innerPadding)
                )

                StudyTab.TASKS -> TasksScreen(
                    uiState = uiState,
                    onSelectFilter = viewModel::setTaskFilter,
                    onToggleCompleted = viewModel::toggleTaskCompleted,
                    onAddTask = viewModel::addTask,
                    onUpdateTask = viewModel::updateTask,
                    onDeleteTask = viewModel::deleteTask,
                    onChooseTaskToStudy = { taskId -> viewModel.selectTaskForFocus(taskId, switchToFocusTab = true) },
                    modifier = Modifier.padding(innerPadding)
                )

                StudyTab.STATS -> StatsScreen(
                    uiState = uiState,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
