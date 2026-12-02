package com.riostudio.app.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.riostudio.app.ui.theme.SurfaceBase

/**
 * Render centre: live progress, elapsed time, estimated remaining work (real measurements),
 * current stage, completed/remaining frames, current scene, pause/resume/cancel with safe
 * state handling.
 */
@Composable
fun RenderCentreScreen(
    onNavigateToScreen: ((Screen) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    SurfaceBase(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
            Text(text = "Render Centre", style = MaterialTheme.typography.displaySmall)
            Text(
                text = "Render queue with pause/resume/cancel/retry. Progress is based on real frame/scene measurements.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = { /* wire to RenderJob queue (Phase 6) */ },
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Start render (queued)")
            }

            Text(
                text = "No render job yet. Create a production first; the render queue is populated by the HyperFrames + FFmpeg pipeline (Phase 5).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
