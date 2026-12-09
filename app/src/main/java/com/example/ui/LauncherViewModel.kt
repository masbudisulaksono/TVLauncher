package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.adzan.AdzanAlarmScheduler
import com.example.apps.InstalledApp
import com.example.apps.InstalledAppsRepository
import com.example.audio.LauncherAudioManager
import com.example.data.AdzanPreset
import com.example.data.BacksoundPreset
import com.example.data.LauncherPreferencesRepository
import com.example.data.LauncherSettings
import com.example.data.PrayerMethod
import com.example.doa.DailyDoaRepository
import com.example.doa.DoaRotationState
import com.example.location.CityPreset
import com.example.location.LocationResolver
import com.example.prayer.PrayerScheduleState
import com.example.prayer.PrayerTimeCalculator
import com.example.system.TvSystemInfo
import com.example.system.TvSystemMonitor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ActiveOverlay {
    NONE,
    APP_DRAWER,
    TV_INFO,
    SETTINGS,
    ADZAN
}

data class LauncherUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val clockTimeText: String = "00:00",
    val clockSecondsText: String = "00",
    val prayerSchedule: PrayerScheduleState = PrayerTimeCalculator.calculateSchedule(
        System.currentTimeMillis(),
        LauncherSettings()
    ),
    val doaState: DoaRotationState = DailyDoaRepository.getRotationState(
        System.currentTimeMillis(),
        0
    ),
    val installedApps: List<InstalledApp> = emptyList(),
    val pinnedApps: List<InstalledApp> = emptyList(),
    val tvSystemInfo: TvSystemInfo? = null,
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val activeAdzanPrayerName: String = "",
    val isCleaningRam: Boolean = false,
    val cleanStatusMessage: String? = null,
    val isDetectingLocation: Boolean = false,
    val locationStatusMessage: String? = null,
    val launchFeedbackMessage: String? = null
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val prefsRepo = LauncherPreferencesRepository(appContext)
    val audioManager = LauncherAudioManager(appContext)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private var doaManualOffset = 0
    private var isHomeInForeground = false
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val secFormat = SimpleDateFormat("ss", Locale.getDefault())
    private val dayKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    init {
        AdzanAlarmScheduler.ensureNotificationChannel(appContext)

        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { settings ->
                _uiState.update { state ->
                    val pinned = resolvePinnedApps(state.installedApps, settings.pinnedPackages)
                    state.copy(
                        settings = settings,
                        pinnedApps = pinned
                    )
                }
                audioManager.updateSettings(settings)
                AdzanAlarmScheduler.scheduleNextAdzan(appContext, settings)
            }
        }

        // Load installed apps & system info
        refreshInstalledApps()
        refreshSystemInfo()

        // 1-second live clock, prayer countdown, 30-minute Do'a rotation, and automatic Adzan check
        viewModelScope.launch {
            var tickCounter = 0
            while (isActive) {
                val now = System.currentTimeMillis()
                val currentSettings = _uiState.value.settings
                val schedule = PrayerTimeCalculator.calculateSchedule(now, currentSettings)
                val doa = DailyDoaRepository.getRotationState(now, doaManualOffset)

                _uiState.update {
                    it.copy(
                        clockTimeText = timeFormat.format(Date(now)),
                        clockSecondsText = secFormat.format(Date(now)),
                        prayerSchedule = schedule,
                        doaState = doa
                    )
                }

                checkAutoAdzanTrigger(now, schedule, currentSettings)

                tickCounter++
                if (tickCounter % 5 == 0) {
                    refreshSystemInfo()
                }
                delay(1000L)
            }
        }

        // Auto-detect location on startup if enabled
        viewModelScope.launch {
            delay(600L)
            if (_uiState.value.settings.autoLocationEnabled) {
                detectLocationAutomatically(silent = true)
            }
        }
    }

    fun onHomeResumed() {
        isHomeInForeground = true
        audioManager.onHomeResumed(_uiState.value.settings)
        refreshInstalledApps()
        refreshSystemInfo()
    }

    fun onHomePaused() {
        isHomeInForeground = false
        audioManager.onHomePaused()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = InstalledAppsRepository.loadInstalledApps(appContext)
            _uiState.update { state ->
                state.copy(
                    installedApps = apps,
                    pinnedApps = resolvePinnedApps(apps, state.settings.pinnedPackages)
                )
            }
        }
    }

    fun refreshSystemInfo() {
        viewModelScope.launch {
            val info = TvSystemMonitor.collectSystemInfo(appContext)
            _uiState.update { it.copy(tvSystemInfo = info) }
        }
    }

    private fun resolvePinnedApps(
        allApps: List<InstalledApp>,
        pinnedPackages: Set<String>
    ): List<InstalledApp> {
        if (allApps.isEmpty()) return emptyList()
        if (pinnedPackages.isEmpty()) {
            return allApps.take(8)
        }
        val matched = allApps.filter { pinnedPackages.contains(it.packageName) }
        return if (matched.isNotEmpty()) matched else allApps.take(8)
    }

    private fun checkAutoAdzanTrigger(
        nowMillis: Long,
        schedule: PrayerScheduleState,
        settings: LauncherSettings
    ) {
        if (!settings.adzanEnabled || !isHomeInForeground) return
        if (_uiState.value.activeOverlay == ActiveOverlay.ADZAN) return

        val currentDayKey = dayKeyFormat.format(Date(nowMillis))
        val currentHm = timeFormat.format(Date(nowMillis))

        val matchingPrayer = schedule.items.firstOrNull { item ->
            item.isAdzanCapable && item.isAdzanEnabled && item.formattedTime == currentHm
        } ?: return

        val triggerKey = "${currentDayKey}_${matchingPrayer.id}"
        if (settings.lastTriggeredAdzanKey == triggerKey) return

        viewModelScope.launch {
            prefsRepo.setLastTriggeredAdzanKey(triggerKey)
        }
        triggerAdzanOverlay(matchingPrayer.name)
    }

    fun triggerAdzanOverlay(prayerName: String) {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.ADZAN,
                activeAdzanPrayerName = prayerName
            )
        }
        audioManager.playAdzan(_uiState.value.settings) {
            // Auto-keep overlay visible until user dismisses or let user dismiss cleanly
        }
    }

    fun testAdzan() {
        triggerAdzanOverlay("Uji Coba Adzan")
    }

    fun dismissAdzan() {
        audioManager.stopAdzan()
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.NONE) }
    }

    fun openOverlay(overlay: ActiveOverlay) {
        if (overlay == ActiveOverlay.TV_INFO) {
            refreshSystemInfo()
        }
        _uiState.update { it.copy(activeOverlay = overlay, cleanStatusMessage = null) }
    }

    fun closeOverlay() {
        if (_uiState.value.activeOverlay == ActiveOverlay.ADZAN) {
            dismissAdzan()
        } else {
            _uiState.update { it.copy(activeOverlay = ActiveOverlay.NONE) }
        }
    }

    fun toggleBacksound() {
        val current = _uiState.value.settings.backsoundEnabled
        viewModelScope.launch {
            prefsRepo.setBacksoundEnabled(!current)
        }
    }

    fun setBacksoundPreset(preset: BacksoundPreset) {
        viewModelScope.launch {
            prefsRepo.setBacksoundPreset(preset)
        }
    }

    fun setBacksoundVolume(volume: Float) {
        viewModelScope.launch {
            prefsRepo.setBacksoundVolume(volume)
        }
    }

    fun onCustomBacksoundPicked(uri: Uri) {
        persistUriPermission(uri)
        val name = queryFileName(uri) ?: "Musik Pilihan"
        viewModelScope.launch {
            prefsRepo.setBacksoundCustom(uri.toString(), name)
            prefsRepo.setBacksoundEnabled(true)
        }
    }

    fun togglePrayerWidget() {
        val visible = _uiState.value.settings.prayerWidgetVisible
        viewModelScope.launch {
            prefsRepo.setPrayerWidgetVisible(!visible)
        }
    }

    fun setAdzanEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAdzanEnabled(enabled)
        }
    }

    fun setAdzanPreset(preset: AdzanPreset) {
        viewModelScope.launch {
            prefsRepo.setAdzanPreset(preset)
        }
    }

    fun onCustomAdzanPicked(uri: Uri) {
        persistUriPermission(uri)
        val name = queryFileName(uri) ?: "Audio Adzan Pilihan"
        viewModelScope.launch {
            prefsRepo.setAdzanCustom(uri.toString(), name)
            prefsRepo.setAdzanEnabled(true)
        }
    }

    fun togglePrayerAdzan(prayerId: String, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerAdzanToggle(prayerId, enabled)
        }
    }

    fun setCalculationMethod(method: PrayerMethod) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(method)
        }
    }

    fun setHijriAdjustment(days: Int) {
        viewModelScope.launch {
            prefsRepo.setHijriAdjustment(days)
        }
    }

    fun setAutoLocationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAutoLocationEnabled(enabled)
            if (enabled) {
                detectLocationAutomatically(silent = false)
            }
        }
    }

    fun detectLocationAutomatically(silent: Boolean = false) {
        if (_uiState.value.isDetectingLocation) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetectingLocation = true,
                    locationStatusMessage = if (silent) null else "Mendeteksi lokasi TV..."
                )
            }
            val resolved = LocationResolver.detectAutomatically(appContext)
            if (resolved != null) {
                prefsRepo.updateLocation(resolved.latitude, resolved.longitude, resolved.cityName)
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationStatusMessage = if (silent) null else "Lokasi diperbarui: ${resolved.cityName} (${resolved.sourceLabel})"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isDetectingLocation = false,
                        locationStatusMessage = if (silent) null else "Gagal deteksi otomatis. Pilih kota secara manual di bawah."
                    )
                }
            }
        }
    }

    fun selectCityPreset(city: CityPreset) {
        viewModelScope.launch {
            prefsRepo.setAutoLocationEnabled(false)
            prefsRepo.updateLocation(city.latitude, city.longitude, city.name)
            _uiState.update {
                it.copy(locationStatusMessage = "Lokasi disetel ke ${city.name}")
            }
        }
    }

    fun prevDoa() {
        doaManualOffset--
        val now = System.currentTimeMillis()
        _uiState.update {
            it.copy(doaState = DailyDoaRepository.getRotationState(now, doaManualOffset))
        }
    }

    fun nextDoa() {
        doaManualOffset++
        val now = System.currentTimeMillis()
        _uiState.update {
            it.copy(doaState = DailyDoaRepository.getRotationState(now, doaManualOffset))
        }
    }

    fun cleanBackgroundApps() {
        if (_uiState.value.isCleaningRam) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isCleaningRam = true, cleanStatusMessage = "Membersihkan aplikasi latar belakang...")
            }
            val result = TvSystemMonitor.clearBackgroundApps(appContext)
            val refreshed = TvSystemMonitor.collectSystemInfo(appContext)
            val msg = if (result.freedRamMb > 0) {
                "Selesai! ${result.clearedAppsCount} proses latar dihentikan • RAM lega +${result.freedRamMb} MB"
            } else {
                "Selesai! ${result.clearedAppsCount} aplikasi latar dibersihkan"
            }
            _uiState.update {
                it.copy(
                    isCleaningRam = false,
                    tvSystemInfo = refreshed,
                    cleanStatusMessage = msg
                )
            }
        }
    }

    fun togglePinApp(packageName: String) {
        viewModelScope.launch {
            prefsRepo.togglePinnedPackage(packageName)
        }
    }

    fun launchApp(app: InstalledApp) {
        val success = InstalledAppsRepository.launchApp(appContext, app.packageName)
        if (!success) {
            _uiState.update { it.copy(launchFeedbackMessage = "Tidak dapat membuka ${app.label}") }
        }
    }

    fun clearFeedbackMessages() {
        _uiState.update {
            it.copy(launchFeedbackMessage = null, cleanStatusMessage = null, locationStatusMessage = null)
        }
    }

    private fun persistUriPermission(uri: Uri) {
        runCatching {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    private fun queryFileName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull()
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.releaseAll()
    }
}
