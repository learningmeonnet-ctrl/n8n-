package com.riostudio.app.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.Modifier
import com.riostudio.app.presentation.navigation.RioNavGraph
import com.riostudio.app.ui.theme.RIOTheme

/** Main entry activity. Hosts the Compose navigation shell. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RIOTheme {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { androidx.compose.material3.Text(text = "RIO Studio") },
                            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                            )
                        )
                    }
                ) { innerPadding ->
                    RioNavGraph.RioNavHost(
                        modifier = Modifier.fillMaxSize().padding(innerPadding)
                    )
                }
            }
        }
    }
}
