package com.example.shalatku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.PrayerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class SalatKuViewModel(
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()

    // --- M18: Coroutines ---
    // Reference to the in-flight load, so it can be cancelled
    private var loadJob: Job? = null

    fun loadPrayers(shouldFail: Boolean = false) {
        loadJob?.cancel() // a new load always replaces the previous one
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // Structured concurrency: all three calls run in parallel,
                // and if one fails, the others are cancelled and the error reaches catch
                coroutineScope {
                    val prayersDeferred = async {
                        if (shouldFail) repository.getPrayersWithFailure() else repository.getPrayers()
                    }
                    val reminderDeferred = async { repository.getReminder() }
                    val qiblaDeferred = async { repository.getQiblaDirection() }
                    val prayers = prayersDeferred.await()
                    val reminder = reminderDeferred.await()
                    val qibla = qiblaDeferred.await()
                    _uiState.update {
                        it.copy(
                            prayers = prayers,
                            reminder = reminder,
                            qiblaDirection = qibla,
                            isLoading = false
                        )
                    }
                }
            } catch (e: IOException) {
                // Only IOException: CancellationException must keep propagating
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = false) }
    }

    // Penghitung panggilan: bukan UI state, karena tidak ada screen yang membacanya
    private var loadCount = 0

    // --- Prayer times (HW13) ---
    fun loadPrayerTimes() {
        // Kalau sedang Loading, panggilan baru tidak melakukan apa-apa
        if (_uiState.value.prayerTimes is PrayerTimesUiState.Loading) return

        _uiState.update { it.copy(prayerTimes = PrayerTimesUiState.Loading) }

        loadCount++
        val shouldFail = loadCount % 2 == 0   // panggilan ke-2, 4, 6, ... gagal

        viewModelScope.launch {
            delay(1500)
            _uiState.update {
                it.copy(
                    prayerTimes = if (shouldFail) {
                        PrayerTimesUiState.Error("Gagal memuat jadwal shalat. Coba lagi.")
                    } else {
                        PrayerTimesUiState.Success(samplePrayers)
                    }
                )
            }
        }
    }

    // --- Tracker ---
    fun togglePrayer(name: String) {
        _uiState.update { state ->
            val done = if (name in state.donePrayers) {
                state.donePrayers - name
            } else {
                state.donePrayers + name
            }
            state.copy(donePrayers = done)
        }
    }

    fun clearPrayers() {
        _uiState.update { it.copy(donePrayers = emptyList()) }
    }

    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDay = index) }
    }

    // --- Tasbih ---
    fun incrementTasbih() {
        _uiState.update { state ->
            val next = state.tasbihCount + 1
            if (next >= state.roundSize) {
                state.copy(tasbihCount = 0, completedRounds = state.completedRounds + 1)
            } else {
                state.copy(tasbihCount = next)
            }
        }
    }

    fun resetTasbih() {
        _uiState.update { it.copy(tasbihCount = 0, completedRounds = 0) }
    }

    fun setRoundSize(size: Int) {
        _uiState.update { it.copy(roundSize = size, tasbihCount = 0) }
    }
}