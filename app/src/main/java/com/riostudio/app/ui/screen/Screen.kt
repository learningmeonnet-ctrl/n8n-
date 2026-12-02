package com.riostudio.app.ui.screen

/**
 * Navigation destinations for RIO Studio. Kept as a sealed class so each route carries
 * its own type-safe parameters rather than loose strings.
 */
sealed class Screen {
    object StudioHome : Screen()
    object NewProduction : Screen()
    object DirectorWorkspace : Screen()
    data class PreviewEdit(val projectId: String) : Screen()
    object RenderCentre : Screen()
    object Library : Screen()
    object Performance : Screen()
    object Settings : Screen()
    object KnowledgeSkills : Screen()
    object ProjectHistory : Screen()
}
