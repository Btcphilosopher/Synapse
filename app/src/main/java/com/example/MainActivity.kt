package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.WorkspaceViewModel
import com.example.ui.components.SynapseAppShell
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val viewModel: WorkspaceViewModel = viewModel()
                    // Wrapper safely respecting edge-to-edge system drawing padding
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) { consolePadding ->
                        SynapseAppShell(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
