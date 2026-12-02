package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * Library: reference lessons, domain packs, local assets, voice models, fonts, music.
 * Offline-first after model/assets are installed.
 */
@Composable
fun LibraryScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Library", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Domain packs, local assets, voice models, fonts, music and reference lessons.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Versioned domain pack registry and Kokoro model manager are wired in Phases 2 and 4.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
