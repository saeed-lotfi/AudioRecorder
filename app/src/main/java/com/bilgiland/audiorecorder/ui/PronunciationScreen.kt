package com.bilgiland.audiorecorder.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bilgiland.audiorecorder.domain.PronunciationState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PronunciationScreen(
    paddingValues: PaddingValues,
    viewModel: PronunciationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            viewModel.process(PronunciationIntent.StartRecording)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.sideEffects.collectLatest { effect ->
            when (effect) {
                is PronunciationSideEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (val state = uiState) {
            is PronunciationState.Idle -> {
                Text("Ready to record")
                Button(onClick = {
                    if (hasPermission) {
                        viewModel.process(PronunciationIntent.StartRecording)
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }) {
                    Text("Start Recording")
                }
            }
            is PronunciationState.Recording -> {
                Text("Listening...")
                Button(onClick = { viewModel.process(PronunciationIntent.StopRecording) }) {
                    Text("Stop Recording")
                }
            }
            is PronunciationState.Processing -> {
                CircularProgressIndicator()
                Text("Processing...")
            }
            is PronunciationState.Result -> {
                Text("Score: ${state.score}", style = MaterialTheme.typography.headlineLarge)
                Button(onClick = {
                    if (hasPermission) {
                        viewModel.process(PronunciationIntent.StartRecording)
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }) {
                    Text("Try Again")
                }
            }
            is PronunciationState.Error -> {
                Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error)
                Button(onClick = { viewModel.process(PronunciationIntent.DismissErrorDialog) }) {
                    Text("Dismiss")
                }
            }
        }
    }
}
