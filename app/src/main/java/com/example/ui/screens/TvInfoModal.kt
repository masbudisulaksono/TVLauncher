package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.system.TvSystemInfo
import com.example.ui.components.TvFocusCard
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.DeepEmeraldSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.SkyTeal
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmGold

@Composable
fun TvInfoModal(
    tvInfo: TvSystemInfo?,
    isCleaning: Boolean,
    cleanMessage: String?,
    onRefresh: () -> Unit,
    onCleanBackgroundApps: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepObsidian.copy(alpha = 0.95f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Info TV & Pembersih Latar Belakang",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Pantau RAM, Memori Internal, Suhu Perangkat, Jaringan & Hapus Apk Latar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TvFocusCard(
                        onClick = onRefresh,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("refresh_tv_info_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Perbarui Info TV",
                                tint = SkyTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Segarkan", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }

                    TvFocusCard(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("close_tv_info_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("Tutup", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }

            if (!cleanMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MintEmerald.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = cleanMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MintEmerald,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (tvInfo == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = WarmGold)
                }
            } else {
                // Primary Hardware Metrics (RAM, Internal, Suhu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HardwareGaugeCard(
                        icon = Icons.Default.Memory,
                        title = "Memori RAM",
                        headline = "${tvInfo.usedRamMb} / ${tvInfo.totalRamMb} MB",
                        subtext = "Tersedia ${tvInfo.availableRamMb} MB (${100 - (tvInfo.ramUsagePercent * 100).toInt()}% bebas)",
                        progress = tvInfo.ramUsagePercent,
                        accent = MintEmerald,
                        modifier = Modifier.weight(1f)
                    )

                    HardwareGaugeCard(
                        icon = Icons.Default.Storage,
                        title = "Penyimpanan Internal",
                        headline = String.format("%.1f / %.1f GB", tvInfo.usedStorageGb, tvInfo.totalStorageGb),
                        subtext = String.format("Kosong %.1f GB", tvInfo.availableStorageGb),
                        progress = tvInfo.storageUsagePercent,
                        accent = SkyTeal,
                        modifier = Modifier.weight(1f)
                    )

                    val tempAccent = when {
                        tvInfo.temperatureCelsius == null -> TextMuted
                        tvInfo.temperatureCelsius >= 65f -> AlertCoral
                        tvInfo.temperatureCelsius >= 48f -> WarmAmber
                        else -> MintEmerald
                    }
                    HardwareGaugeCard(
                        icon = Icons.Default.Thermostat,
                        title = "Suhu Perangkat",
                        headline = tvInfo.temperatureCelsius?.let { String.format("%.1f °C", it) } ?: "Sensor Terkunci",
                        subtext = "Status: ${tvInfo.temperatureStatus}",
                        progress = ((tvInfo.temperatureCelsius ?: 35f) / 90f).coerceIn(0f, 1f),
                        accent = tempAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Device & Network Specs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DeepEmeraldSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Devices, contentDescription = null, tint = WarmGold)
                                Text("Spesifikasi Set Top Box", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            SpecRow("Model Perangkat", tvInfo.deviceModel)
                            SpecRow("Sistem Operasi", tvInfo.androidVersion)
                            SpecRow("Prosesor", "${tvInfo.cpuCores} Core (${tvInfo.cpuAbi})")
                            SpecRow("Resolusi Layar", tvInfo.resolutionText)
                            SpecRow("Waktu Nyala (Uptime)", tvInfo.uptimeText)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = DeepEmeraldSurface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Wifi, contentDescription = null, tint = SkyTeal)
                                Text("Jaringan & Pembersih Latar", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            SpecRow("Koneksi", tvInfo.networkType)
                            SpecRow("Alamat IP Lokal", tvInfo.ipAddress)
                            SpecRow("Apk Latar Terdeteksi", "${tvInfo.backgroundApps.size} aplikasi")

                            Spacer(modifier = Modifier.height(4.dp))

                            TvFocusCard(
                                onClick = onCleanBackgroundApps,
                                containerColor = EmeraldContainer,
                                focusedContainerColor = MintEmerald.copy(alpha = 0.25f),
                                borderColor = MintEmerald,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("modal_clean_ram_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isCleaning) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = MintEmerald,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.CleaningServices,
                                            contentDescription = "Hapus Apk Latar Belakang",
                                            tint = MintEmerald
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isCleaning) "Membersihkan Proses..." else "Hapus Semua Apk Latar Belakang",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MintEmerald
                                    )
                                }
                            }

                            TvFocusCard(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(Settings.ACTION_APPLICATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_system_apps_settings_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SettingsApplications,
                                        contentDescription = "Pengaturan Aplikasi Sistem",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Kelola Paksa Berhenti di Setelan Android",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                // Background apps list
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = DeepEmeraldSurface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Daftar Aplikasi Latar / Terpasang (${tvInfo.backgroundApps.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmGold
                        )
                        if (tvInfo.backgroundApps.isEmpty()) {
                            Text(
                                text = "Tidak ada aplikasi latar belakang pengguna yang aktif saat ini.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        } else {
                            tvInfo.backgroundApps.chunked(3).forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowApps.forEach { app ->
                                        Surface(
                                            color = Color(0x22FFFFFF),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text(
                                                    text = app.appName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = TextPrimary,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = app.packageName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    repeat(3 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HardwareGaugeCard(
    icon: ImageVector,
    title: String,
    headline: String,
    subtext: String,
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = DeepEmeraldSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accent)
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextSecondary)
            }
            Text(
                text = headline,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accent,
                trackColor = Color(0x33FFFFFF)
            )
            Text(text = subtext, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
