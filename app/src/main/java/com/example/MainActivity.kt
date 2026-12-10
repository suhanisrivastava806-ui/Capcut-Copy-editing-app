package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.StudioViewModel
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.CutStudioTheme

const val ROUTE_HOME = "home"
const val ROUTE_EDITOR = "editor"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before rendering UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: StudioViewModel = viewModel()
            val settings by viewModel.studioSettings.collectAsStateWithLifecycle()
            val projects by viewModel.savedProjects.collectAsStateWithLifecycle()

            CutStudioTheme(
                darkTheme = settings.darkTheme,
                dynamicColor = settings.useDynamicColor
            ) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = ROUTE_HOME) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            projects = projects,
                            settings = settings,
                            onCreateFromMedia = { uris, isImages, initialTab ->
                                viewModel.createProjectWithInitialMedia(uris, isImages)
                                initialTab?.let { viewModel.selectTab(it) }
                                navController.navigate(ROUTE_EDITOR)
                            },
                            onCreateBlank = { initialTab ->
                                viewModel.createNewProject()
                                initialTab?.let { viewModel.selectTab(it) }
                                navController.navigate(ROUTE_EDITOR)
                            },
                            onOpenProject = { id, initialTab ->
                                viewModel.openProject(id)
                                initialTab?.let { viewModel.selectTab(it) }
                                navController.navigate(ROUTE_EDITOR)
                            },
                            onDeleteProject = { viewModel.deleteProject(it) },
                            onSetDynamicColor = { viewModel.setDynamicColor(it) },
                            onSetDarkTheme = { viewModel.setDarkTheme(it) },
                            onSetDefaultResolution = { viewModel.setDefaultResolution(it) },
                            onSetSnapToGrid = { viewModel.setSnapToGrid(it) }
                        )
                    }
                    composable(ROUTE_EDITOR) {
                        EditorScreen(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
