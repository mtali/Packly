package com.jaza.pack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jaza.pack.scanner.ContinuousScannerScreen
import com.jaza.pack.scanner.OneShotScannerScreen
import com.jaza.pack.scanner.RequireCameraPermission
import com.jaza.pack.ui.theme.PacklyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PacklyTheme {
                ScannerApp()
            }
        }
    }
}

private enum class Screen { Home, OneShot, Continuous }

@Composable
private fun ScannerApp() {
    var screen by remember { mutableStateOf(Screen.Home) }
    var lastResult by remember { mutableStateOf("") }

    when (screen) {
        Screen.Home -> {
            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("Packly Scanner", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = { screen = Screen.OneShot },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("One-Time Scan")
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = { screen = Screen.Continuous },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Continuous Scan")
                    }

                    if (lastResult.isNotEmpty()) {
                        Spacer(Modifier.height(32.dp))
                        Text("Last result:", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        Text(lastResult, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Screen.OneShot -> {
            RequireCameraPermission(onDenied = { screen = Screen.Home }) {
                OneShotScannerScreen(
                    onResult = { barcode ->
                        lastResult = barcode
                        screen = Screen.Home
                    },
                    onClose = { screen = Screen.Home },
                )
            }
        }

        Screen.Continuous -> {
            RequireCameraPermission(onDenied = { screen = Screen.Home }) {
                ContinuousScannerScreen(
                    onDone = { barcodes ->
                        lastResult = "${barcodes.size} barcodes:\n${barcodes.joinToString("\n")}"
                        screen = Screen.Home
                    },
                    onClose = { screen = Screen.Home },
                )
            }
        }
    }
}
