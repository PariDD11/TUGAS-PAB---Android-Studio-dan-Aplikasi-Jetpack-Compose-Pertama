package com.example.shalatku

data class SalatKuUiState(
    val prayers: List<Prayer> = samplePrayers,
    val donePrayers: List<String> = emptyList(),
    val selectedDay: Int = 0,
    val tasbihCount: Int = 0,
    val completedRounds: Int = 0,
    val roundSize: Int = 33,
    val roundSizeOptions: List<Int> = listOf(33, 99, 100),
    val prayerTimes: PrayerTimesUiState = PrayerTimesUiState.Success(samplePrayers),
    // M18: coroutine loading from PrayerRepository
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val reminder: String? = null,
    val qiblaDirection: Double? = null,
) {
    val doneCount: Int
        get() = donePrayers.size
}