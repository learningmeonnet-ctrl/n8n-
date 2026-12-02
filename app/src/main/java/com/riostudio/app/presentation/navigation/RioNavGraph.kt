package com.riostudio.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.riostudio.app.ui.screen.Screen
import com.riostudio.app.ui.screen.StudioHomeScreen
import com.riostudio.app.ui.screen.NewProductionScreen
import com.riostudio.app.ui.screen.DirectorWorkspaceScreen
import com.riostudio.app.ui.screen.PreviewEditScreen
import com.riostudio.app.ui.screen.RenderCentreScreen
import com.riostudio.app.ui.screen.LibraryScreen
import com.riostudio.app.ui.screen.PerformanceScreen
import com.riostudio.app.ui.screen.SettingsScreen
import com.riostudio.app.ui.screen.KnowledgeSkillsScreen
import com.riostudio.app.ui.screen.ProjectHistoryScreen

/**
 * Single navigation graph for RIO Studio. Each route maps to a Compose screen.
 * Screens are kept intentionally lightweight; heavy logic lives in ViewModels.
 */
object RioNavGraph {
    const val StudioHome = "studio_home"
    const val NewProduction = "new_production"
    const val DirectorWorkspace = "director_workspace"
    const val PreviewEdit = "preview_edit"
    const val RenderCentre = "render_centre"
    const val Library = "library"
    const val Performance = "performance"
    const val Settings = "settings"
    const val KnowledgeSkills = "knowledge_skills"
    const val ProjectHistory = "project_history"

    @Composable
    fun RioNavHost(
        modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier,
        onNavigateToScreen: ((Screen) -> Unit)? = null,
        onImportFiles: (() -> Unit)? = null
    ) {
        val navController = rememberNavController()

        NavHost(
            modifier = modifier,
            navController = navController,
            startDestination = StudioHome
        ) {
            composable(StudioHome) { StudioHomeScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(NewProduction) { NewProductionScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(DirectorWorkspace) { DirectorWorkspaceScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(PreviewEdit) { PreviewEditScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(RenderCentre) { RenderCentreScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(Library) { LibraryScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(Performance) { PerformanceScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(Settings) { SettingsScreen(onNavigateToScreen = onNavigateToScreen) }
            composable(KnowledgeSkills) {
                KnowledgeSkillsScreen(onImportFiles = onImportFiles, onNavigateToScreen = onNavigateToScreen)
            }
            composable(ProjectHistory) { ProjectHistoryScreen(onNavigateToScreen = onNavigateToScreen) }
        }
    }
}
