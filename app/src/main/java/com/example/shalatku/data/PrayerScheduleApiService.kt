package com.example.shalatku.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Stage 4: AlAdhan prayer timings
data class TimingsResponse(val data: TimingsData)
data class TimingsData(val timings: Map<String, String>) // keys: Fajr, Dhuhr, Asr, Maghrib, Isha, ...

// Stage 5: AlAdhan qibla direction
data class QiblaResponse(val data: QiblaData)
data class QiblaData(val latitude: Double, val longitude: Double, val direction: Double)

interface PrayerScheduleApiService {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") date: String, // DD-MM-YYYY
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 2 // 2 = ISNA, 4 = Umm Al-Qura (Makkah)
    ): TimingsResponse

    @GET("v1/qibla/{latitude}/{longitude}")
    suspend fun getQibla(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double
    ): QiblaResponse
}
