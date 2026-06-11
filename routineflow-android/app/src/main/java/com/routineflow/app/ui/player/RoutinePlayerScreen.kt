package com.routineflow.app.ui.player

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.routineflow.app.R
import com.routineflow.app.timer.PlayerUiState
import com.routineflow.app.timer.RoutineTimerService
import com.routineflow.app.timer.formatSeconds
import com.routineflow.app.ui.AppViewModelProvider

private val WarningAmber = Color(0xFFF59E0B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutinePlayerScreen(
    onExit: () -> Unit,
    viewModel: RoutinePlayerViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = LocalHapticFeedback.current

    // The visual timer is the whole point — never let the screen sleep on it.
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val isRunning = state != null && state?.isFinished == false
    LaunchedEffect(isRunning) {
        if (isRunning) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, RoutineTimerService::class.java)
            )
        }
    }

    val stepIndex = state?.currentStepIndex
    LaunchedEffect(stepIndex) {
        if (stepIndex != null && stepIndex > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }
    val isFinished = state?.isFinished == true
    LaunchedEffect(isFinished) {
        if (isFinished) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(state?.routineName ?: "") },
                navigationIcon = {
                    IconButton(onClick = onExit) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (isRunning) {
                        IconButton(onClick = {
                            viewModel.endSession()
                            onExit()
                        }) {
                            Icon(
                                Icons.Default.Stop,
                                contentDescription = stringResource(R.string.end_routine)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        val current = state
        when {
            current == null -> Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            current.isFinished -> FinishedContent(
                onDone = {
                    viewModel.endSession()
                    onExit()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )

            else -> PlayerContent(
                state = current,
                onTogglePause = viewModel::togglePause,
                onSkip = viewModel::skipStep,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@Composable
private fun PlayerContent(
    state: PlayerUiState,
    onTogglePause: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            stringResource(R.string.step_progress, state.currentStepIndex + 1, state.steps.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val timerDescription = stringResource(
                R.string.timer_content_desc,
                state.currentStep?.name.orEmpty(),
                formatSeconds(state.remainingSeconds)
            )
            ShrinkingTimer(
                fraction = state.remainingFraction,
                remainingSeconds = state.remainingSeconds,
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = timerDescription
                }
            )
            // Fixed-height slot so the layout doesn't jump when a cue appears.
            Box(Modifier.height(28.dp), contentAlignment = Alignment.Center) {
                when {
                    state.isPaused -> Text(
                        stringResource(R.string.paused_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Text cue alongside the amber arc: "almost done" must not
                    // rely on color alone.
                    state.remainingFraction < 0.2f -> Text(
                        stringResource(R.string.almost_done),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarningAmber
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                state.currentStep?.name.orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            state.nextStep?.let {
                Text(
                    stringResource(R.string.next_step, it.name),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row {
            FilledTonalButton(onClick = onTogglePause) {
                Icon(
                    if (state.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = null
                )
                Spacer(Modifier.width(4.dp))
                Text(stringResource(if (state.isPaused) R.string.resume else R.string.pause))
            }
            Spacer(Modifier.width(16.dp))
            FilledTonalButton(onClick = onSkip) {
                Icon(Icons.Default.SkipNext, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.skip_step))
            }
        }
    }
}

/**
 * The core time-blindness aid: time remaining is shown as a shrinking arc,
 * not just digits — "how much is left" is visible at a glance from across a
 * room. Turns amber when under 20% remains.
 */
@Composable
private fun ShrinkingTimer(
    fraction: Float,
    remainingSeconds: Int,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    val arcColor = if (fraction < 0.2f) WarningAmber else primary

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(260.dp)) {
            val stroke = Stroke(width = 28f, cap = StrokeCap.Round)
            val inset = 28f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = arcColor,
                startAngle = -90f,
                sweepAngle = 360f * fraction.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        }
        Text(
            formatSeconds(remainingSeconds),
            style = MaterialTheme.typography.displayLarge
        )
    }
}

@Composable
private fun FinishedContent(onDone: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.routine_done_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.routine_done_body),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onDone) {
            Text(stringResource(R.string.back_to_routines))
        }
    }
}
