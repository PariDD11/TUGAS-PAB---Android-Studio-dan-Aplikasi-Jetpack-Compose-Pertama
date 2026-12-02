package com.example.shalatku.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shalatku.Prayer

@Composable
fun PrayerDetailScreen(
    prayer: Prayer?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        if (prayer == null) {
            Text("Prayer not found")
        } else {
            Text(prayer.name, style = MaterialTheme.typography.headlineMedium)
            Text(prayer.time, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack) { Text("Back") }
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerDetailScreenPreview() {
    PrayerDetailScreen(prayer = Prayer("Subuh", "04:35"), onBack = {})
}
