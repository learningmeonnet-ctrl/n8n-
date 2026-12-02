package com.riostudio.app.presentation

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import com.riostudio.app.app.RioApplication
import com.riostudio.app.knowledge.imports.ImportManager
import com.riostudio.app.presentation.navigation.RioNavGraph
import com.riostudio.app.ui.screen.KnowledgeSkillsScreen
import com.riostudio.app.ui.screen.Screen
import com.riostudio.app.ui.theme.RIOTheme

class MainActivity : ComponentActivity() {

    private lateinit var importManager: ImportManager

    // Storage Access Framework picker for user-selected files.
    private val openDocumentLauncher =
        registerForActivityResult(OpenDocument()) { uri ->
            uri?.let {
                importManager.receiveItem(
                    sourceUri = it.toString(),
                    displayName = it.lastPathSegment ?: "Selected file",
                    mimeType = null, // resolved by content inspection
                    sizeBytes = -1
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        importManager = ImportManager(applicationContext)

        // Handle being opened via a share intent (android.intent.action.SEND / VIEW).
        handleIntent(intent)

        setContent {
            RIOTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text(text = "RIO Studio") },
                            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                ) { innerPadding ->
                    RioNavGraph.RioNavHost(
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                        onNavigateToScreen = { screen ->
                            // Navigation handled by the destination screens' callbacks.
                        },
                        onImportFiles = {
                            openDocumentLauncher.launch(arrayOf("*/*"))
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val action = intent?.action
        val type = intent?.type
        when {
            Intent.ACTION_SEND == action -> {
                intent?.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.let { uri ->
                    importManager.receiveItem(uri.toString(), "Shared file", type, -1)
                }
                intent?.getStringExtra(Intent.EXTRA_TEXT)?.let { text ->
                    importManager.receiveItem(null, "Shared text", "text/plain", text.length.toLong())
                }
            }
            Intent.ACTION_SEND_MULTIPLE == action -> {
                val uris = intent.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM) ?: emptyList()
                uris.forEach { uri ->
                    importManager.receiveItem(uri.toString(), "Shared file", type, -1)
                }
            }
            Intent.ACTION_VIEW == action -> {
                intent?.data?.let { uri ->
                    importManager.receiveItem(uri.toString(), "Opened file", type, -1)
                }
            }
        }
    }
}
