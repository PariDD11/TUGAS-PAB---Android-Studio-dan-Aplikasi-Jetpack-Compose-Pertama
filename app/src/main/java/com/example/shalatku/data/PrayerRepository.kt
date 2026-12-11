package com.example.shalatku.data

import com.example.shalatku.Prayer
import com.example.shalatku.samplePrayers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException

// M18: simulated network data source. Every function is a suspend function that
// switches to Dispatchers.IO and waits with delay() (never Thread.sleep()).
class PrayerRepository {

    suspend fun getPrayers(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(2000L) // simulated network latency
            samplePrayers
        }

    suspend fun getPrayersWithFailure(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(1000L)
            throw IOException("No connection")
        }

    suspend fun getReminder(): String =
        withContext(Dispatchers.IO) {
            delay(1000L) // a second, independent slow call
            "Reminder: don't forget to recite Al-Fatihah with presence of heart."
        }

    // Independent practice: a third independent slow call
    suspend fun getQiblaDirection(): Double =
        withContext(Dispatchers.IO) {
            delay(1500L)
            295.0 // degrees from true north (approximate value for Indonesia)
        }
}
