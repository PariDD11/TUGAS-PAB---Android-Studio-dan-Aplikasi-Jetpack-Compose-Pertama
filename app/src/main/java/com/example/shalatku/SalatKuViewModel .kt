package com.example.shalatku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.LocationProvider
import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SalatKuSettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SalatKuViewModel(
    private val dao: PrayerLogDao,
    private val settingsRepository: SalatKuSettingsRepository,
    private val locationProvider: LocationProvider,
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()

    // ISO yyyy-MM-dd. SimpleDateFormat instead of LocalDate because minSdk is 24
    // (LocalDate needs API 26 or core library desugaring).
    private val today: String
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    init {
        // Stage 2: Room is the single source of truth for donePrayers
        viewModelScope.launch {
            dao.observeByDate(today).collect { entries ->
                val done = entries.filter { it.isDone }.map { it.prayerName }
                _uiState.update { it.copy(donePrayers = done) }
            }
        }
        // Stage 3: DataStore is the source of truth for roundSize
        viewModelScope.launch {
            settingsRepository.roundSize.collect { size ->
                _uiState.update { it.copy(roundSize = size) }
            }
        }
    }

    // --- Stage 4: location ---
    // Fallback when there is no permission or no location: Yogyakarta
    private suspend fun resolveLocation(): Pair<Double, Double> {
        val device = locationProvider.getLastLocation()
        val (coords, label) = if (device != null) {
            device to "Device location (%.4f, %.4f)".format(Locale.US, device.first, device.second)
        } else {
            YOGYAKARTA to "Fallback: Yogyakarta (-7.7956, 110.3695)"
        }
        _uiState.update { it.copy(locationLabel = label) }
        return coords
    }

    // --- M18 + Stage 1/4/5: loading ---
    // Reference to the in-flight load, so it can be cancelled
    private var loadJob: Job? = null
    private var hasLoadedOnStart = false

    // Called once by the UI after the location permission dialog is answered
    fun loadOnStart() {
        if (hasLoadedOnStart) return // rotation must not reload
        hasLoadedOnStart = true
        loadPrayers()
    }

    fun loadPrayers(shouldFail: Boolean = false) {
        loadJob?.cancel() // a new load always replaces the previous one
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val (lat, lon) = resolveLocation()
                val method = _uiState.value.calculationMethod
                val reminderId = _uiState.value.reminderId
                // Structured concurrency: all three calls run in parallel,
                // and if one fails, the others are cancelled and the error reaches catch
                coroutineScope {
                    val prayersDeferred = async {
                        if (shouldFail) repository.getPrayersWithFailure()
                        else repository.getPrayersFromApi(lat, lon, method)
                    }
                    val reminderDeferred = async { repository.getReminder(reminderId) }
                    val qiblaDeferred = async { repository.getQiblaDirection(lat, lon) }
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
                // Only the expected errors: CancellationException must keep propagating
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            } catch (e: HttpException) {
                // The server answered with an HTTP error code (4xx/5xx)
                _uiState.update { it.copy(isLoading = false, errorMessage = "HTTP ${e.code()}") }
            }
        }
    }

    fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = false) }
    }

    // Stage 4: switch the AlAdhan calculation method, then reload
    fun setCalculationMethod(method: Int) {
        _uiState.update { it.copy(calculationMethod = method) }
        loadPrayers()
    }

    // --- Stage 5: qibla on its own ---
    private var qiblaJob: Job? = null

    fun loadQibla() {
        qiblaJob?.cancel()
        qiblaJob = viewModelScope.launch {
            try {
                val (lat, lon) = resolveLocation()
                val direction = repository.getQiblaDirection(lat, lon)
                _uiState.update { it.copy(qiblaDirection = direction, errorMessage = null) }
            } catch (e: IOException) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } catch (e: HttpException) {
                _uiState.update { it.copy(errorMessage = "HTTP ${e.code()}") }
            }
        }
    }

    // --- Independent practice: "Next Reminder" cycles id 1..5 ---
    private var reminderJob: Job? = null

    fun nextReminder() {
        val nextId = _uiState.value.reminderId % 5 + 1
        reminderJob?.cancel()
        reminderJob = viewModelScope.launch {
            try {
                val text = repository.getReminder(nextId)
                _uiState.update { it.copy(reminderId = nextId, reminder = text, errorMessage = null) }
            } catch (e: IOException) {
                _uiState.update { it.copy(errorMessage = e.message) }
            } catch (e: HttpException) {
                _uiState.update { it.copy(errorMessage = "HTTP ${e.code()}") }
            }
        }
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

    // --- Tracker (Stage 2: write-through to Room) ---
    fun togglePrayer(name: String) {
        val isCurrentlyDone = _uiState.value.donePrayers.contains(name)
        viewModelScope.launch {
            dao.upsert(PrayerLogEntry(prayerName = name, date = today, isDone = !isCurrentlyDone))
        }
        // No _uiState.update here: the Room collector in init{} is the only place
        // donePrayers is set, otherwise the two would race
    }

    fun clearPrayers() {
        // Same rule: clear the rows, and the Room collector updates the UI
        viewModelScope.launch { dao.clearDate(today) }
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

    // Stage 3: instant UI feedback + write-through to DataStore
    fun setRoundSize(size: Int) {
        _uiState.update { it.copy(roundSize = size, tasbihCount = 0) }
        viewModelScope.launch { settingsRepository.setRoundSize(size) }
    }

    private companion object {
        val YOGYAKARTA = -7.7956 to 110.3695
    }
}
