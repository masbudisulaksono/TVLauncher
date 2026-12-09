package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AdzanPreset
import com.example.data.BacksoundPreset
import com.example.data.LauncherSettings
import com.example.data.PrayerMethod
import com.example.location.CityPreset
import com.example.location.LocationResolver
import com.example.ui.components.TvFocusCard
import com.example.ui.theme.DeepEmeraldSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyTeal
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmGold

@Composable
fun SettingsModal(
    settings: LauncherSettings,
    isDetectingLocation: Boolean,
    locationStatusMessage: String?,
    onToggleBacksound: () -> Unit,
    onSelectBacksoundPreset: (BacksoundPreset) -> Unit,
    onCustomBacksoundPicked: (Uri) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTogglePrayerWidget: () -> Unit,
    onToggleAdzanEnabled: (Boolean) -> Unit,
    onSelectAdzanPreset: (AdzanPreset) -> Unit,
    onCustomAdzanPicked: (Uri) -> Unit,
    onTogglePrayerAdzan: (String, Boolean) -> Unit,
    onTestAdzan: () -> Unit,
    onToggleAutoLocation: (Boolean) -> Unit,
    onRefreshLocation: () -> Unit,
    onSelectCityPreset: (CityPreset) -> Unit,
    onSelectMethod: (PrayerMethod) -> Unit,
    onChangeHijriAdjustment: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val pickBacksoundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onCustomBacksoundPicked(uri)
    }

    val pickAdzanLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onCustomAdzanPicked(uri)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onRefreshLocation()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val tabs = listOf("Backsound", "Adzan Otomatis", "Lokasi & Sholat", "Launcher TV")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian.copy(alpha = 0.95f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pengaturan NurBox TV",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Atur musik beranda, suara adzan, lokasi sholat, dan launcher utama",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                TvFocusCard(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("close_settings_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextPrimary)
                        Text("Tutup", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    val isSelected = selectedTab == idx
                    TvFocusCard(
                        onClick = { selectedTab = idx },
                        containerColor = if (isSelected) GoldContainer else DeepEmeraldSurface,
                        borderColor = if (isSelected) WarmGold else SubtleBorder,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_tab_$idx")
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) SoftGold else TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> BacksoundSettingsSection(
                        settings = settings,
                        onToggleBacksound = onToggleBacksound,
                        onSelectPreset = onSelectBacksoundPreset,
                        onPickCustomAudio = { pickBacksoundLauncher.launch(arrayOf("audio/*")) },
                        onVolumeChange = onVolumeChange
                    )

                    1 -> AdzanSettingsSection(
                        settings = settings,
                        onToggleAdzanEnabled = onToggleAdzanEnabled,
                        onSelectAdzanPreset = onSelectAdzanPreset,
                        onPickCustomAdzan = { pickAdzanLauncher.launch(arrayOf("audio/*")) },
                        onTogglePrayerAdzan = onTogglePrayerAdzan,
                        onTestAdzan = onTestAdzan,
                        onRequestNotifPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    )

                    2 -> LocationPrayerSettingsSection(
                        settings = settings,
                        isDetectingLocation = isDetectingLocation,
                        locationStatusMessage = locationStatusMessage,
                        onToggleWidget = onTogglePrayerWidget,
                        onToggleAutoLocation = onToggleAutoLocation,
                        onRefreshLocation = {
                            if (!LocationResolver.hasLocationPermission(context)) {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            } else {
                                onRefreshLocation()
                            }
                        },
                        onSelectCity = onSelectCityPreset,
                        onSelectMethod = onSelectMethod,
                        onChangeHijriAdjustment = onChangeHijriAdjustment
                    )

                    3 -> LauncherSystemSettingsSection(
                        onOpenHomeSettings = {
                            val homeIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                                Intent(Settings.ACTION_HOME_SETTINGS)
                            } else {
                                Intent(Settings.ACTION_SETTINGS)
                            }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { context.startActivity(homeIntent) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BacksoundSettingsSection(
    settings: LauncherSettings,
    onToggleBacksound: () -> Unit,
    onSelectPreset: (BacksoundPreset) -> Unit,
    onPickCustomAudio: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    SettingsCard(title = "Backsound Otomatis di Beranda") {
        SettingsToggleRow(
            title = "Aktifkan Backsound Beranda",
            subtitle = "Berputar otomatis saat di beranda, berhenti saat membuka aplikasi lain atau saat Adzan",
            checked = settings.backsoundEnabled,
            onToggle = onToggleBacksound
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text("Volume Backsound: ${(settings.backsoundVolume * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        Slider(
            value = settings.backsoundVolume,
            onValueChange = onVolumeChange,
            valueRange = 0.05f..1.0f,
            colors = SliderDefaults.colors(
                thumbColor = WarmGold,
                activeTrackColor = MintEmerald
            )
        )

        Text("Pilih Lagu / Nada Backsound", style = MaterialTheme.typography.titleMedium, color = WarmGold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BacksoundPreset.entries.filter { it != BacksoundPreset.CUSTOM }.forEach { preset ->
                val selected = settings.backsoundPreset == preset
                TvFocusCard(
                    onClick = { onSelectPreset(preset) },
                    containerColor = if (selected) EmeraldContainer else DeepObsidian,
                    borderColor = if (selected) MintEmerald else SubtleBorder,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = if (selected) MintEmerald else TextMuted)
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MintEmerald else TextPrimary
                        )
                    }
                }
            }
        }

        TvFocusCard(
            onClick = onPickCustomAudio,
            containerColor = if (settings.backsoundPreset == BacksoundPreset.CUSTOM) GoldContainer else DeepObsidian,
            borderColor = if (settings.backsoundPreset == BacksoundPreset.CUSTOM) WarmGold else SubtleBorder,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pick_custom_backsound_button")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.AudioFile, contentDescription = null, tint = WarmGold)
                Column {
                    Text(
                        text = "Pilih Lagu Sendiri (MP3/WAV/OGG dari TV/USB)",
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmGold
                    )
                    Text(
                        text = settings.backsoundCustomName?.let { "Dipilih: $it" } ?: "Belum ada file lagu dipilih",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AdzanSettingsSection(
    settings: LauncherSettings,
    onToggleAdzanEnabled: (Boolean) -> Unit,
    onSelectAdzanPreset: (AdzanPreset) -> Unit,
    onPickCustomAdzan: () -> Unit,
    onTogglePrayerAdzan: (String, Boolean) -> Unit,
    onTestAdzan: () -> Unit,
    onRequestNotifPermission: () -> Unit
) {
    SettingsCard(title = "Adzan Otomatis Saat Masuk Waktu") {
        SettingsToggleRow(
            title = "Aktifkan Adzan Otomatis",
            subtitle = "Menjeda musik beranda dan memutar suara adzan saat masuk waktu sholat",
            checked = settings.adzanEnabled,
            onToggle = { onToggleAdzanEnabled(!settings.adzanEnabled) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TvFocusCard(
                onClick = { onSelectAdzanPreset(AdzanPreset.DEFAULT_CHIME) },
                containerColor = if (settings.adzanPreset == AdzanPreset.DEFAULT_CHIME) EmeraldContainer else DeepObsidian,
                borderColor = if (settings.adzanPreset == AdzanPreset.DEFAULT_CHIME) MintEmerald else SubtleBorder,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MintEmerald)
                    Text("Nada Adzan Bawaan", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }
            }

            TvFocusCard(
                onClick = onPickCustomAdzan,
                containerColor = if (settings.adzanPreset == AdzanPreset.CUSTOM) GoldContainer else DeepObsidian,
                borderColor = if (settings.adzanPreset == AdzanPreset.CUSTOM) WarmGold else SubtleBorder,
                modifier = Modifier
                    .weight(1f)
                    .testTag("pick_custom_adzan_button")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, tint = WarmGold)
                    Column {
                        Text("Pilih Suara Adzan Sendiri", style = MaterialTheme.typography.labelLarge, color = WarmGold)
                        Text(
                            text = settings.adzanCustomName ?: "Pilih MP3/Audio Adzan",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TvFocusCard(
                onClick = onTestAdzan,
                containerColor = GoldContainer,
                borderColor = WarmGold,
                modifier = Modifier
                    .weight(1f)
                    .testTag("test_adzan_button")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = WarmGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Uji Suara & Tampilan Adzan", style = MaterialTheme.typography.labelLarge, color = WarmGold)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                TvFocusCard(
                    onClick = onRequestNotifPermission,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Izinkan Notifikasi Adzan", style = MaterialTheme.typography.labelLarge, color = SkyTeal)
                    }
                }
            }
        }

        Text("Waktu Sholat yang Memutar Adzan", style = MaterialTheme.typography.titleMedium, color = WarmGold)
        val prayers = listOf(
            Triple("subuh", "Subuh", settings.adzanSubuhEnabled),
            Triple("dzuhur", "Dzuhur", settings.adzanDzuhurEnabled),
            Triple("ashar", "Ashar", settings.adzanAsharEnabled),
            Triple("maghrib", "Maghrib", settings.adzanMaghribEnabled),
            Triple("isya", "Isya", settings.adzanIsyaEnabled)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            prayers.forEach { (id, label, enabled) ->
                TvFocusCard(
                    onClick = { onTogglePrayerAdzan(id, !enabled) },
                    containerColor = if (enabled) EmeraldContainer else DeepObsidian,
                    borderColor = if (enabled) MintEmerald else SubtleBorder,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Text(
                            if (enabled) "ON" else "OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (enabled) MintEmerald else TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationPrayerSettingsSection(
    settings: LauncherSettings,
    isDetectingLocation: Boolean,
    locationStatusMessage: String?,
    onToggleWidget: () -> Unit,
    onToggleAutoLocation: (Boolean) -> Unit,
    onRefreshLocation: () -> Unit,
    onSelectCity: (CityPreset) -> Unit,
    onSelectMethod: (PrayerMethod) -> Unit,
    onChangeHijriAdjustment: (Int) -> Unit
) {
    SettingsCard(title = "Lokasi, Jadwal Sholat & Kalender Hijriyah") {
        SettingsToggleRow(
            title = "Tampilkan Widget Sholat & Hijriyah di Beranda",
            subtitle = "Matikan jika beranda terasa penuh",
            checked = settings.prayerWidgetVisible,
            onToggle = onToggleWidget
        )

        SettingsToggleRow(
            title = "Deteksi Lokasi Otomatis Dimanapun",
            subtitle = "Menyesuaikan koordinat GPS, jaringan, atau IP internet TV secara otomatis",
            checked = settings.autoLocationEnabled,
            onToggle = { onToggleAutoLocation(!settings.autoLocationEnabled) }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lokasi Aktif: ${settings.cityName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold
                )
                Text(
                    text = String.format("Koordinat: %.4f, %.4f", settings.latitude, settings.longitude),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            TvFocusCard(
                onClick = onRefreshLocation,
                containerColor = EmeraldContainer,
                borderColor = MintEmerald,
                modifier = Modifier.testTag("detect_location_now_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isDetectingLocation) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MintEmerald, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MintEmerald, modifier = Modifier.size(18.dp))
                    }
                    Text("Deteksi Lokasi Sekarang", style = MaterialTheme.typography.labelLarge, color = MintEmerald)
                }
            }
        }

        if (!locationStatusMessage.isNullOrBlank()) {
            Text(locationStatusMessage, style = MaterialTheme.typography.bodyMedium, color = SkyTeal)
        }

        Text("Pilih Kota Manual (Jika TV Offline / Tanpa GPS)", style = MaterialTheme.typography.titleMedium, color = WarmGold)
        LocationResolver.presetCities.chunked(4).forEach { rowCities ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowCities.forEach { city ->
                    val isCurrent = settings.cityName.equals(city.name, ignoreCase = true)
                    TvFocusCard(
                        onClick = { onSelectCity(city) },
                        containerColor = if (isCurrent) GoldContainer else DeepObsidian,
                        borderColor = if (isCurrent) WarmGold else SubtleBorder,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = city.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCurrent) SoftGold else TextPrimary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                repeat(4 - rowCities.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        Text("Metode Hisab Jadwal Sholat", style = MaterialTheme.typography.titleMedium, color = WarmGold)
        PrayerMethod.entries.forEach { method ->
            val selected = settings.calculationMethod == method
            TvFocusCard(
                onClick = { onSelectMethod(method) },
                containerColor = if (selected) EmeraldContainer else DeepObsidian,
                borderColor = if (selected) MintEmerald else SubtleBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(method.displayName, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    if (selected) {
                        Text("Aktif", style = MaterialTheme.typography.labelSmall, color = MintEmerald, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Text("Koreksi Kalender Hijriyah: ${settings.hijriAdjustmentDays} hari", style = MaterialTheme.typography.titleMedium, color = WarmGold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (-2..2).forEach { delta ->
                val selected = settings.hijriAdjustmentDays == delta
                TvFocusCard(
                    onClick = { onChangeHijriAdjustment(delta) },
                    containerColor = if (selected) GoldContainer else DeepObsidian,
                    borderColor = if (selected) WarmGold else SubtleBorder,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = if (delta > 0) "+$delta hari" else "$delta hari",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) SoftGold else TextPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LauncherSystemSettingsSection(
    onOpenHomeSettings: () -> Unit
) {
    SettingsCard(title = "Pengaturan Launcher Set Top Box") {
        Text(
            text = "Agar NurBox TV otomatis terbuka saat Set Top Box dinyalakan atau saat menekan tombol HOME di remote, jadikan NurBox TV sebagai Aplikasi Layar Utama (Home App) default.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary
        )
        TvFocusCard(
            onClick = onOpenHomeSettings,
            containerColor = EmeraldContainer,
            borderColor = MintEmerald,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("set_default_launcher_button")
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = MintEmerald)
                Text(
                    text = "Pilih NurBox TV sebagai Launcher Utama (Home Settings)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MintEmerald
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DeepEmeraldSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium, color = WarmGold)
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    TvFocusCard(
        onClick = onToggle,
        containerColor = DeepObsidian.copy(alpha = 0.6f),
        borderColor = SubtleBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepObsidian,
                    checkedTrackColor = MintEmerald
                )
            )
        }
    }
}
