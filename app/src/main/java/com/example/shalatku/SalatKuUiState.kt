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
    // Stage 5: qibla bearing in degrees from true North
    val qiblaDirection: Double? = null,
    // Stage 4: AlAdhan calculation method (2 = ISNA, 4 = Umm Al-Qura)
    val calculationMethod: Int = 2,
    // Stage 4: where the coordinates came from (device location or the fallback city)
    val locationLabel: String? = null,
    // Independent practice: which reminder id (1..5) is shown
    val reminderId: Int = 1,
) {
    val doneCount: Int
        get() = donePrayers.size
}
