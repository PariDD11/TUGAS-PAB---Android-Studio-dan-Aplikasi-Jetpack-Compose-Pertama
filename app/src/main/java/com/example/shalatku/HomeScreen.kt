package com.example.shalatku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    uiState: SalatKuUiState,
    onRefreshPrayerTimes: () -> Unit,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Shalatku", style = MaterialTheme.typography.headlineMedium)
        Text("Today's prayer times", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))

        // M18: async loading from PrayerRepository (coroutines)
        PrayerLoadSection(
            uiState = uiState,
            onLoad = onLoad,
            onLoadWithError = onLoadWithError,
            onCancel = onCancel
        )

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        // HW13 section (unchanged)
        PrayerTimesSection(
            state = uiState.prayerTimes,
            onRefresh = onRefreshPrayerTimes
        )
    }
}

@Composable
fun PrayerLoadSection(
    uiState: SalatKuUiState,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth()) {
        Text("Load from network", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLoad) { Text("Load") }
            OutlinedButton(onClick = onLoadWithError) { Text("Load (fail)") }
            OutlinedButton(onClick = onCancel) { Text("Cancel") }
        }
        Spacer(Modifier.height(8.dp))

        if (uiState.isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                CircularProgressIndicator(Modifier.size(32.dp))
                Text("Loading...")
            }
        }
        uiState.errorMessage?.let { msg ->
            Text("Error: $msg", color = MaterialTheme.colorScheme.error)
        }
        uiState.reminder?.let { r ->
            Text(r, style = MaterialTheme.typography.bodySmall)
        }
        uiState.qiblaDirection?.let { q ->
            Text("Qibla direction: $q°", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(8.dp))

        // The list that loadPrayers() refreshes (also used by the Tracker tab)
        uiState.prayers.forEach { prayer -> PrayerCard(prayer) }
    }
}

@Composable
fun PrayerCard(prayer: Prayer) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            Text(prayer.time, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        uiState = SalatKuUiState(),
        onRefreshPrayerTimes = {},
        onLoad = {},
        onLoadWithError = {},
        onCancel = {}
    )
}

@Preview(showBackground = true, name = "Loading")
@Composable
fun HomeScreenLoadingPreview() {
    HomeScreen(
        uiState = SalatKuUiState(isLoading = true),
        onRefreshPrayerTimes = {},
        onLoad = {},
        onLoadWithError = {},
        onCancel = {}
    )
}

@Preview(showBackground = true, name = "Error")
@Composable
fun HomeScreenErrorPreview() {
    HomeScreen(
        uiState = SalatKuUiState(errorMessage = "No connection"),
        onRefreshPrayerTimes = {},
        onLoad = {},
        onLoadWithError = {},
        onCancel = {}
    )
}
