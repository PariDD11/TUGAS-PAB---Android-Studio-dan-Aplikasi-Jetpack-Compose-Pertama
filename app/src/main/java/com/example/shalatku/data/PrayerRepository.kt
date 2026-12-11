package com.example.shalatku.data

import com.example.shalatku.Prayer
import com.example.shalatku.samplePrayers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Every function is a suspend function that switches to Dispatchers.IO.
// M18 functions simulate the network with delay(); Stages 1, 4 and 5 call real APIs.
class PrayerRepository {

    // M18: simulated schedule (kept for reference; loadPrayers() now uses getPrayersFromApi)
    suspend fun getPrayers(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(2000L) // simulated network latency
            samplePrayers
        }

    // M18: simulated failure, still used by the "Load (fail)" button
    suspend fun getPrayersWithFailure(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(1000L)
            throw IOException("No connection")
        }

    // Stage 1: real reminder from jsonplaceholder.typicode.com (replaces the delay() version)
    suspend fun getReminder(id: Int = 1): String =
        withContext(Dispatchers.IO) {
            try {
                val reminder = RetrofitClient.api.getReminder(id)
                reminder.title
            } catch (e: IOException) {
                throw e // the ViewModel's catch (IOException) handles it
            }
        }

    // Stage 4: real prayer schedule for today from AlAdhan
    suspend fun getPrayersFromApi(latitude: Double, longitude: Double, method: Int = 2): List<Prayer> =
        withContext(Dispatchers.IO) {
            val today = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
            val response = AladhanClient.api.getTimings(today, latitude, longitude, method)
            val t = response.data.timings
            listOf(
                Prayer(name = "Subuh", time = t["Fajr"] ?: "--:--"),
                Prayer(name = "Dzuhur", time = t["Dhuhr"] ?: "--:--"),
                Prayer(name = "Ashar", time = t["Asr"] ?: "--:--"),
                Prayer(name = "Maghrib", time = t["Maghrib"] ?: "--:--"),
                Prayer(name = "Isya", time = t["Isha"] ?: "--:--"),
            )
        }

    // Stage 5: real qibla bearing (degrees from true North) from AlAdhan
    suspend fun getQiblaDirection(latitude: Double, longitude: Double): Double =
        withContext(Dispatchers.IO) {
            AladhanClient.api.getQibla(latitude, longitude).data.direction
        }
}
