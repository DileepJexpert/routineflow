package com.dosemate.app.ui.today

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dosemate.app.R
import com.dosemate.app.data.DoseLog
import com.dosemate.app.domain.DoseInstance
import com.dosemate.app.ui.AppViewModelProvider
import com.dosemate.app.ui.formatMinuteOfDay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onAddMedicine: () -> Unit,
    viewModel: TodayViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text(stringResource(R.string.today_title)) })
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

            !current.hasMeds -> EmptyState(
                onAddMedicine = onAddMedicine,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )

            else -> TodayContent(
                state = current,
                onTaken = { viewModel.markDose(it, DoseLog.STATUS_TAKEN) },
                onSkipped = { viewModel.markDose(it, DoseLog.STATUS_SKIPPED) },
                onUndo = viewModel::undoDose,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@Composable
private fun TodayContent(
    state: TodayUiState,
    onTaken: (DoseInstance) -> Unit,
    onSkipped: (DoseInstance) -> Unit,
    onUndo: (DoseInstance) -> Unit,
    modifier: Modifier = Modifier
) {
    val nowMinute = LocalTime.now().let { it.hour * 60 + it.minute }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                state.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { PermissionCards() }
        if (state.adherence.expected > 0) {
            item {
                Card {
                    Text(
                        stringResource(
                            R.string.adherence_week,
                            state.adherence.taken,
                            state.adherence.expected
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
        items(
            state.doses,
            key = { "${it.medication.id}-${it.minuteOfDay}" }
        ) { dose ->
            DoseCard(
                dose = dose,
                isDue = dose.isPending && dose.minuteOfDay <= nowMinute,
                onTaken = { onTaken(dose) },
                onSkipped = { onSkipped(dose) },
                onUndo = { onUndo(dose) }
            )
        }
        item { ShareTodayButton(state) }
    }
}

@Composable
private fun DoseCard(
    dose: DoseInstance,
    isDue: Boolean,
    onTaken: () -> Unit,
    onSkipped: () -> Unit,
    onUndo: () -> Unit
) {
    val containerColor = when (dose.status) {
        DoseLog.STATUS_TAKEN -> MaterialTheme.colorScheme.secondaryContainer
        DoseLog.STATUS_SKIPPED -> MaterialTheme.colorScheme.surfaceVariant
        else -> if (isDue) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        }
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        formatMinuteOfDay(dose.minuteOfDay),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(dose.medication.name, style = MaterialTheme.typography.titleMedium)
                    if (dose.medication.dosage.isNotBlank()) {
                        Text(
                            dose.medication.dosage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isDue) {
                    Text(
                        stringResource(R.string.due_now),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            if (dose.isPending) {
                Row {
                    Button(
                        onClick = onTaken,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.mark_taken))
                    }
                    Spacer(Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = onSkipped,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                    ) {
                        Text(stringResource(R.string.mark_skipped))
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onUndo)
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(
                            if (dose.status == DoseLog.STATUS_TAKEN) R.string.status_taken
                            else R.string.status_skipped
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (dose.status == DoseLog.STATUS_TAKEN) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        stringResource(R.string.tap_to_undo),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareTodayButton(state: TodayUiState) {
    val context = LocalContext.current
    val subject = stringResource(R.string.share_subject)
    val header = stringResource(
        R.string.share_header,
        stringResource(R.string.app_name),
        state.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    )
    val lines = state.doses.map { dose ->
        val time = formatMinuteOfDay(dose.minuteOfDay)
        when (dose.status) {
            DoseLog.STATUS_TAKEN ->
                stringResource(R.string.share_line_taken, dose.medication.name, time)
            DoseLog.STATUS_SKIPPED ->
                stringResource(R.string.share_line_skipped, dose.medication.name, time)
            else -> stringResource(R.string.share_line_pending, dose.medication.name, time)
        }
    }
    FilledTonalButton(
        onClick = {
            val text = (listOf(header) + lines).joinToString("\n")
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(sendIntent, null))
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        Icon(Icons.Default.Share, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.share_today))
    }
}

@Composable
private fun PermissionCards() {
    val context = LocalContext.current
    var notificationsAllowed by remember {
        mutableStateOf(NotificationManagerCompat.from(context).areNotificationsEnabled())
    }
    var exactAllowed by remember { mutableStateOf(canScheduleExact(context)) }
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()
        exactAllowed = canScheduleExact(context)
        onPauseOrDispose { }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notificationsAllowed = granted }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!notificationsAllowed) {
            PermissionCard(
                title = stringResource(R.string.enable_notifications_title),
                body = stringResource(R.string.enable_notifications_body),
                action = stringResource(R.string.enable_notifications_action),
                onClick = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        )
                    }
                }
            )
        }
        if (!exactAllowed) {
            PermissionCard(
                title = stringResource(R.string.enable_exact_alarm_title),
                body = stringResource(R.string.enable_exact_alarm_body),
                action = stringResource(R.string.enable_exact_alarm_action),
                onClick = {
                    if (Build.VERSION.SDK_INT >= 31) {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun PermissionCard(title: String, body: String, action: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(action)
            }
        }
    }
}

@Composable
private fun EmptyState(onAddMedicine: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("💊", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.empty_today_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.empty_today_body),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onAddMedicine,
            modifier = Modifier.heightIn(min = 56.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.add_medicine))
        }
    }
}

private fun canScheduleExact(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 31) return true
    val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return true
    return alarmManager.canScheduleExactAlarms()
}
