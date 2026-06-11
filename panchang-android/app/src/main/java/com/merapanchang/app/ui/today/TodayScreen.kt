package com.merapanchang.app.ui.today

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.merapanchang.app.R
import com.merapanchang.app.data.CITIES
import com.merapanchang.app.panchang.PanchangDay
import com.merapanchang.app.ui.AppViewModelProvider
import com.merapanchang.app.ui.moonEmoji
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(viewModel: TodayViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showCityPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.today_title)) },
                actions = {
                    TextButton(onClick = { showCityPicker = true }) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = stringResource(R.string.change_city)
                        )
                        Text(state?.city?.name.orEmpty())
                    }
                }
            )
        }
    ) { padding ->
        val current = state
        if (current == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            PanchangContent(
                panchang = current.panchang,
                cityName = current.city.name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            )
        }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            confirmButton = {},
            title = { Text(stringResource(R.string.change_city)) },
            text = {
                LazyColumn {
                    items(CITIES, key = { it.id }) { city ->
                        TextButton(
                            onClick = {
                                viewModel.setCity(city)
                                showCityPicker = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(city.name, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun PanchangContent(
    panchang: PanchangDay,
    cityName: String,
    modifier: Modifier = Modifier
) {
    val tithiNames = stringArrayResource(R.array.tithi_names)
    val nakshatraNames = stringArrayResource(R.array.nakshatra_names)
    val yogaNames = stringArrayResource(R.array.yoga_names)
    val karanaNames = stringArrayResource(R.array.karana_names)

    val tithiName = tithiNames[panchang.tithiIndex]
    val nakshatraName = nakshatraNames[panchang.nakshatraIndex]
    val yogaName = yogaNames[panchang.yogaIndex]
    val karanaName = karanaNames[panchang.karanaIndex]
    val paksha = stringResource(
        if (panchang.isShuklaPaksha) R.string.shukla_paksha else R.string.krishna_paksha
    )
    val moon = moonEmoji(panchang.moonIlluminatedFraction, panchang.isWaxing)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            panchang.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    paksha,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    tithiName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                panchang.tithiEndsAt?.let {
                    Text(
                        stringResource(R.string.till_format, formatEnd(it, panchang)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(
                label = stringResource(R.string.nakshatra_label),
                value = nakshatraName,
                detail = panchang.nakshatraEndsAt?.let {
                    stringResource(R.string.till_format, formatEnd(it, panchang))
                },
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = stringResource(R.string.yoga_label),
                value = yogaName,
                detail = null,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(
                label = stringResource(R.string.karana_label),
                value = karanaName,
                detail = null,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = stringResource(R.string.moon_label),
                value = "$moon ${(panchang.moonIlluminatedFraction * 100).toInt()}%",
                detail = null,
                modifier = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            InfoCard(
                label = stringResource(R.string.sunrise_label),
                value = panchang.sunrise?.let { formatTime(it) } ?: "—",
                detail = null,
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                label = stringResource(R.string.sunset_label),
                value = panchang.sunset?.let { formatTime(it) } ?: "—",
                detail = null,
                modifier = Modifier.weight(1f)
            )
        }

        ShareButton(
            panchang = panchang,
            cityName = cityName,
            tithiName = tithiName,
            paksha = paksha,
            nakshatraName = nakshatraName,
            yogaName = yogaName,
            karanaName = karanaName
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun InfoCard(label: String, value: String, detail: String?, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(value, style = MaterialTheme.typography.titleMedium)
            detail?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ShareButton(
    panchang: PanchangDay,
    cityName: String,
    tithiName: String,
    paksha: String,
    nakshatraName: String,
    yogaName: String,
    karanaName: String
) {
    val context = LocalContext.current
    val appName = stringResource(R.string.app_name)
    val dateLine = panchang.date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    val sunrise = panchang.sunrise?.let { formatTime(it) } ?: "—"
    val sunset = panchang.sunset?.let { formatTime(it) } ?: "—"
    val text = """
        🪔 $appName · $dateLine · $cityName
        ${stringResource(R.string.tithi_label)}: $tithiName ($paksha)
        ${stringResource(R.string.nakshatra_label)}: $nakshatraName
        ${stringResource(R.string.yoga_label)}: $yogaName · ${stringResource(R.string.karana_label)}: $karanaName
        ${stringResource(R.string.sunrise_label)}: $sunrise · ${stringResource(R.string.sunset_label)}: $sunset
    """.trimIndent()

    FilledTonalButton(
        onClick = {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            context.startActivity(Intent.createChooser(sendIntent, null))
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.Share, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.share_today))
    }
}

private fun formatTime(time: ZonedDateTime): String =
    time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

private fun formatEnd(endsAt: ZonedDateTime, panchang: PanchangDay): String =
    if (endsAt.toLocalDate() == panchang.date) {
        formatTime(endsAt)
    } else {
        endsAt.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
    }
