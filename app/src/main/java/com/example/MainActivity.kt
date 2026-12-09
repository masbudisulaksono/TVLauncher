package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.adzan.AdzanAlarmScheduler
import com.example.ui.ActiveOverlay
import com.example.ui.LauncherViewModel
import com.example.ui.screens.AdzanOverlay
import com.example.ui.screens.AppDrawerModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsModal
import com.example.ui.screens.TvInfoModal
import com.example.ui.theme.NurBoxTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private val adzanTriggerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val prayerName = intent?.getStringExtra(AdzanAlarmScheduler.EXTRA_PRAYER_NAME) ?: return
            viewModel.triggerAdzanOverlay(prayerName)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleAdzanLaunchIntent(intent)

        setContent {
            NurBoxTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                // As a Home Launcher, pressing Back on the root screen should keep the user on Beranda
                BackHandler(enabled = state.activeOverlay == ActiveOverlay.NONE) {
                    // Consume back press on root Home screen so launcher doesn't exit
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        state = state,
                        onToggleBacksound = viewModel::toggleBacksound,
                        onTogglePrayerWidget = viewModel::togglePrayerWidget,
                        onOpenOverlay = viewModel::openOverlay,
                        onRefreshLocation = { viewModel.detectLocationAutomatically(silent = false) },
                        onPrevDoa = viewModel::prevDoa,
                        onNextDoa = viewModel::nextDoa,
                        onCleanRam = viewModel::cleanBackgroundApps,
                        onLaunchApp = viewModel::launchApp
                    )

                    AnimatedVisibility(
                        visible = state.activeOverlay == ActiveOverlay.APP_DRAWER,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AppDrawerModal(
                            apps = state.installedApps,
                            pinnedPackages = state.settings.pinnedPackages,
                            onLaunchApp = viewModel::launchApp,
                            onTogglePin = viewModel::togglePinApp,
                            onDismiss = viewModel::closeOverlay
                        )
                    }

                    AnimatedVisibility(
                        visible = state.activeOverlay == ActiveOverlay.TV_INFO,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        TvInfoModal(
                            tvInfo = state.tvSystemInfo,
                            isCleaning = state.isCleaningRam,
                            cleanMessage = state.cleanStatusMessage,
                            onRefresh = viewModel::refreshSystemInfo,
                            onCleanBackgroundApps = viewModel::cleanBackgroundApps,
                            onDismiss = viewModel::closeOverlay
                        )
                    }

                    AnimatedVisibility(
                        visible = state.activeOverlay == ActiveOverlay.SETTINGS,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        SettingsModal(
                            settings = state.settings,
                            isDetectingLocation = state.isDetectingLocation,
                            locationStatusMessage = state.locationStatusMessage,
                            onToggleBacksound = viewModel::toggleBacksound,
                            onSelectBacksoundPreset = viewModel::setBacksoundPreset,
                            onCustomBacksoundPicked = viewModel::onCustomBacksoundPicked,
                            onVolumeChange = viewModel::setBacksoundVolume,
                            onTogglePrayerWidget = viewModel::togglePrayerWidget,
                            onToggleAdzanEnabled = viewModel::setAdzanEnabled,
                            onSelectAdzanPreset = viewModel::setAdzanPreset,
                            onCustomAdzanPicked = viewModel::onCustomAdzanPicked,
                            onTogglePrayerAdzan = viewModel::togglePrayerAdzan,
                            onTestAdzan = viewModel::testAdzan,
                            onToggleAutoLocation = viewModel::setAutoLocationEnabled,
                            onRefreshLocation = { viewModel.detectLocationAutomatically(silent = false) },
                            onSelectCityPreset = viewModel::selectCityPreset,
                            onSelectMethod = viewModel::setCalculationMethod,
                            onChangeHijriAdjustment = viewModel::setHijriAdjustment,
                            onDismiss = viewModel::closeOverlay
                        )
                    }

                    AnimatedVisibility(
                        visible = state.activeOverlay == ActiveOverlay.ADZAN,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AdzanOverlay(
                            prayerName = state.activeAdzanPrayerName,
                            cityName = state.settings.cityName,
                            hijriDateText = state.prayerSchedule.hijriDate.formatted,
                            clockTimeText = state.clockTimeText,
                            onDismiss = viewModel::dismissAdzan
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleAdzanLaunchIntent(intent)
    }

    private fun handleAdzanLaunchIntent(intent: Intent?) {
        val prayerName = intent?.getStringExtra(AdzanAlarmScheduler.EXTRA_PRAYER_NAME)
        if (!prayerName.isNullOrBlank()) {
            viewModel.triggerAdzanOverlay(prayerName)
        }
    }

    override fun onResume() {
        super.onResume()
        val filter = IntentFilter(AdzanAlarmScheduler.ACTION_ADZAN_TRIGGER)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(adzanTriggerReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            ContextCompat.registerReceiver(
                this,
                adzanTriggerReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }
        viewModel.onHomeResumed()
    }

    override fun onPause() {
        super.onPause()
        runCatching { unregisterReceiver(adzanTriggerReceiver) }
        viewModel.onHomePaused()
    }
}
